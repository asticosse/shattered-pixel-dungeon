/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
/** All coefficients bounded; no trap power depends on the arena. */
public final class ArtificerRules {
    private ArtificerRules(){}
    private static int rank(int n,int max){return Math.max(0,Math.min(max,n));}
    public static int damage(int base,int power,int sapper,boolean specialized){return base+rank(power,2)/2+rank(sapper,3)/2+(specialized?1:0);}
    public static int range(int base,int sight,int sweep){return base+rank(sight,2)/2+rank(sweep,3)/2;}
    public static int frost(int base,int frost,int snare){return base+rank(frost,2)+rank(snare,3);}
    public static int targets(int base,int arc){return base==2?base+rank(arc,2)/2:base;}
    public static int capacity(int points){return TrapRules.MAX_PLACED+rank(points,3)/2;}
    public static int cooldown(int speed,int mech){return Math.max(1,TrapRules.cooldown()-rank(speed,3)/2-rank(mech,3)/2);}
    public static int incoming(int damage,int plating,int mech){return damage<=0?damage:Math.max(1,damage-rank(plating,2)/2-rank(mech,3)/2-((mech>=3)?1:0));}
    public static float actionTime(int speed,int reclaim){return Math.max(.5f,1f-.15f*rank(speed,2)-.1f*rank(reclaim,3));}
    // Forced pulses may fire during cooldown, but postpone the next automatic shot.
    public static float afterPulse(float remaining,int interval){return Math.max(Math.max(0,remaining),Math.max(1,interval));}
    public static int shieldGrant(int current,int desired){return Math.max(0,Math.max(0,desired)-Math.max(0,current));}
    public static int repair(int max,int hp,int amount){return hp<=0?0:(int)Math.min(max,(long)hp+Math.max(0,amount));}
}
