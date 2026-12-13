/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.progression;

/** Permanent unlocks; the run receives a snapshot. Bit identifiers are stable. */
public final class GuardianTalents {
    public enum Node {
        RESOLVE(1,2,0,0,"Résolution","+2 PV maximum"),
        ARMOR(2,3,1,0,"Armure","+1 réduction des dégâts d'attaque"),
        REPAIR(4,3,2,0,"Robustesse","+2 PV maximum au départ"),
        GUARD(8,4,4,0,"Sentinelle","+1 au score de base d’esquive"),
        BULWARK(16,6,8,128,"Rempart","+2 supplémentaires au score de base d’esquive"),
        VITALITY(32,3,2,0,"Vitalité","+3 PV maximum"),
        RESILIENCE(64,4,32,0,"Résilience","Sous la moitié des PV : -1 dégât d'attaque supplémentaire"),
        SURVIVOR(128,6,64,16,"Survivant","Sous la moitié des PV : -2 dégâts d'attaque supplémentaires");
        public final int bit,cost,requires,excludes;
        public final String label,effect;
        Node(int bit,int cost,int requires,int excludes,String label,String effect){
            this.bit=bit;this.cost=cost;this.requires=requires;this.excludes=excludes;this.label=label;this.effect=effect;
        }
    }
    private GuardianTalents(){}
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
        if(!valid(mask))throw new IllegalArgumentException("invalid guardian mask");
        int total=0;for(Node n:Node.values())if(has(mask,n))total+=n.cost;return total;
    }
    public static int combatHealth(int mask){return health(mask)+(has(mask,Node.REPAIR)?2:0);}
    public static int combatEvasion(int mask){return (has(mask,Node.GUARD)?1:0)+(has(mask,Node.BULWARK)?2:0);}
    public static int health(int mask){return (has(mask,Node.RESOLVE)?2:0)+(has(mask,Node.VITALITY)?3:0);}
    public static int repair(int mask,int base){return base+(has(mask,Node.REPAIR)?2:0);}
    public static int relayDamage(int mask,int damage,boolean near){
        if(damage<=0||!near)return damage;
        return Math.max(1,damage-(has(mask,Node.GUARD)?1:0)-(has(mask,Node.BULWARK)?1:0));
    }
    public static int defense(int mask,int damage,boolean low){
        return Math.max(0,damage-(has(mask,Node.ARMOR)?1:0)-(low&&has(mask,Node.RESILIENCE)?1:0)-(low&&has(mask,Node.SURVIVOR)?2:0));
    }
}
