/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
/** Class talent effects are deliberately additive and bounded. */
public final class ClassDefenseRules {
    private ClassDefenseRules(){}
    private static int rank(int points){return Math.max(0,Math.min(2,points));}
    public static int guardedDamage(int damage,int points,boolean nearby){
        if(damage<=0)return 0;
        return nearby?Math.max(1,damage-(rank(points)==2?1:0)):damage;
    }
    public static int repair(int base,int points){return base+2*rank(points);}
    public static int frostDuration(int base,int points){return base+rank(points);}
    public static int frostRadius(int base,int points){return base+(rank(points)==2?1:0);}
    public static int ballistaDamage(int base,int points){return base+rank(points);}
    public static int ballistaRange(int base,int points){return base+(rank(points)==2?1:0);}
    public static int attackBonus(int points,boolean condition){return condition?rank(points):0;}
    public static float movement(float speed,int points){return speed*(1f+0.05f*rank(points));}
    public static int mitigation(int damage,int points){return Math.max(0,damage-(rank(points)==2?1:0));}
}
