/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
/** Stable terrain identifiers and atlas frame indices, independent of graphics. */
public final class TowerArt {
    public static final int FIRST=40,LAST=45,FRAME=48;
    public static final String ATLAS="sprites/abyss_towers.png";
    private TowerArt(){}
    public static int terrain(int kind,int rank){
        if(kind<0||kind>2||rank<1||rank>2)throw new IllegalArgumentException("invalid tower kind/rank");
        return FIRST+2*kind+rank-1;
    }
    public static boolean isTower(int terrain){return terrain>=FIRST&&terrain<=LAST;}
    public static int frame(int terrain){return isTower(terrain)?terrain-FIRST:-1;}
    public static int kind(int terrain){return isTower(terrain)?frame(terrain)/2:-1;}
    public static int rank(int terrain){return isTower(terrain)?frame(terrain)%2+1:0;}
    public static boolean blocks(int terrain){return isTower(terrain)&&kind(terrain)!=1;}
}
