/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
public final class RegionDefenseRules {
    private RegionDefenseRules(){}
    public static int region(int depth){return Math.max(0,Math.min(4,(depth-1)/5));}
    public static int health(int depth,int base){return base+4*region(depth);}
    public static int damage(int depth,int base){return base+region(depth);}
    public static int accuracy(int depth,int base){return base+2*region(depth);}
}
