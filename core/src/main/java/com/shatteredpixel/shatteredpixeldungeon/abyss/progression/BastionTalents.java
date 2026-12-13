/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.progression;

/** Permanent unlocks; the run receives a snapshot. Bit identifiers are stable. */
public final class BastionTalents {
    public enum Node {
        TRAINING(1,2,0,0,"Entraînement","+1 dégât de base des attaques du héros"),
        ENDURANCE(2,3,1,0,"Endurance","+2 PV maximum au départ"),
        SIGHT(4,3,2,0,"Visée","+2 au score de base de précision"),
        FORCE(8,4,4,0,"Puissance","+1 dégât de base des attaques"),
        ARTILLERY(16,6,8,128,"Artillerie","+2 dégâts de base supplémentaires"),
        FROST(32,3,2,0,"Vigilance","+1 au score de base d’esquive"),
        REPAIR(64,4,32,0,"Constitution","+2 PV maximum au départ"),
        NETWORK(128,6,64,16,"Ombre","+2 supplémentaires au score de base d’esquive");
        public final int bit,cost,requires,excludes;
        public final String label,effect;
        Node(int bit,int cost,int requires,int excludes,String label,String effect){
            this.bit=bit;this.cost=cost;this.requires=requires;this.excludes=excludes;this.label=label;this.effect=effect;
        }
    }
    private BastionTalents(){}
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
        if(!valid(mask))throw new IllegalArgumentException("invalid bastion mask");
        int total=0;for(Node n:Node.values())if(has(mask,n))total+=n.cost;return total;
    }
    // New permanent benefits, independent of arena state. Legacy APIs below remain for old saves.
    public static int combatAccuracy(int mask){return has(mask,Node.SIGHT)?2:0;}
    public static int combatDamage(int mask){return heroDamage(mask)+(has(mask,Node.FORCE)?1:0)+(has(mask,Node.ARTILLERY)?2:0);}
    public static int combatHealth(int mask){return health(mask)+(has(mask,Node.REPAIR)?2:0);}
    public static int combatEvasion(int mask){return (has(mask,Node.FROST)?1:0)+(has(mask,Node.NETWORK)?2:0);}
    public static int heroDamage(int mask){return has(mask,Node.TRAINING)?1:0;}
    public static int health(int mask){return has(mask,Node.ENDURANCE)?2:0;}
    public static int ballistaRange(int mask){return 4+(has(mask,Node.SIGHT)?1:0);}
    public static int ballistaDamage(int mask){return 4+(has(mask,Node.FORCE)?1:0)+(has(mask,Node.ARTILLERY)?2:0);}
    public static int frostDuration(int mask){return has(mask,Node.FROST)?3:2;}
    public static int frostRadius(int mask){return has(mask,Node.NETWORK)?2:1;}
    public static int repair(int mask){return has(mask,Node.REPAIR)?10:8;}
}
