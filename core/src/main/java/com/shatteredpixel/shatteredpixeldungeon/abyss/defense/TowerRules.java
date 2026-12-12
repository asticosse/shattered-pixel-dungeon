/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
public final class TowerRules {
    private TowerRules(){}
    public static final int MOVE_RADIUS=2, MOVE_TURNS=2;
    public static int teslaDamage(int rank){return rank==2?3:2;}
    public static int teslaRadius(int rank){return rank==2?3:2;}
    public static final int TESLA_TARGETS=3;
    public static int damage(int base,int rank){return base+(rank==2?2:0);}
    public static int range(int base,int rank){return base+(rank==2?1:0);}
    public static int frostDuration(int base,int rank){return base+(rank==2?1:0);}
    public static int frostRadius(int base,int rank){return base+(rank==2?1:0);}
}
