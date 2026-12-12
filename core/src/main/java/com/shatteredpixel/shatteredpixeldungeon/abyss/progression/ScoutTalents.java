/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.progression;

/** Permanent unlocks; the run receives a snapshot. Bit identifiers are stable. */
public final class ScoutTalents {
    public enum Node {
        ACCURACY(1,2,0,0,"Précision","+2 au score de base de précision"),
        EVASION(2,3,1,0,"Vigilance","+1 au score de base d'esquive"),
        SEARCH(4,3,2,0,"Fouilleur","Recherche volontaire : +1 case de rayon"),
        TRAPS(8,4,4,0,"Pisteur","+10 points de probabilité de détection passive des pièges"),
        EXPLORER(16,6,8,128,"Explorateur","Recherche passive : +1 case de rayon"),
        STRIDE(32,3,2,0,"Pas léger","+5 % de vitesse de déplacement"),
        REFLEX(64,4,32,0,"Réflexes","+2 supplémentaires au score de base d'esquive"),
        RUNNER(128,6,64,16,"Voltigeur","+15 points de bonus de vitesse de déplacement");
        public final int bit,cost,requires,excludes;
        public final String label,effect;
        Node(int bit,int cost,int requires,int excludes,String label,String effect){
            this.bit=bit;this.cost=cost;this.requires=requires;this.excludes=excludes;this.label=label;this.effect=effect;
        }
    }
    private ScoutTalents(){}
    public static boolean has(int mask,Node n){return (mask&n.bit)!=0;}
    public static boolean valid(int mask){
        if(mask<0||(mask&~255)!=0)return false;
        for(Node n:Node.values())if(has(mask,n)&&((mask&n.requires)!=n.requires||(mask&n.excludes)!=0))return false;
        return true;
    }
    public static boolean canBuy(int mask,Node n,int balance){
        return n!=null&&valid(mask)&&!has(mask,n)&&(mask&n.requires)==n.requires&&(mask&n.excludes)==0&&balance>=n.cost;
    }
    public static int cost(int mask){
        if(!valid(mask))throw new IllegalArgumentException("invalid scout mask");
        int total=0;for(Node n:Node.values())if(has(mask,n))total+=n.cost;return total;
    }
    public static int accuracy(int mask){return has(mask,Node.ACCURACY)?2:0;}
    public static int evasion(int mask){return (has(mask,Node.EVASION)?1:0)+(has(mask,Node.REFLEX)?2:0);}
    public static int searchRadius(int mask,boolean intentional){return has(mask,intentional?Node.SEARCH:Node.EXPLORER)?1:0;}
    public static float trapChance(int mask,float base){return has(mask,Node.TRAPS)?Math.min(1f,base+0.1f):base;}
    public static float movement(int mask,float speed){return speed*(1f+(has(mask,Node.STRIDE)?0.05f:0f)+(has(mask,Node.RUNNER)?0.15f:0f));}
}
