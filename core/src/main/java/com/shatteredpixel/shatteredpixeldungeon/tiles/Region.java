// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

/** Art direction is independent of the five-floor loot and quest bands. */
public enum Region {
    NONE(0,-1), SEWERS(1,0), PRISON(2,-1), CAVES(3,1), CITY(4,2), HALLS(5,3);
    public final int splash;
    final int quadrant;

    Region(int splash, int quadrant) {
        this.splash = splash;
        this.quadrant = quadrant;
    }

    public static Region at(int depth, int branch) {
        if (branch != 0 || depth < 1 || depth > 25) return NONE;
        if (depth <= 5) return SEWERS;
        if (depth == 6) return PRISON;
        if (depth <= 15) return CAVES;
        return depth <= 20 ? CITY : HALLS;
    }

    /** True at the first floor of each visual region, excluding annexes. */
    public static boolean isEntrance(int depth, int branch) {
        Region current = at(depth, branch);
        return current != NONE && at(depth - 1, branch) != current;
    }

    /** Introduce a region only on first descent, never on a revisit. */
    public static boolean shouldIntroduce(int depth, int branch, int deepestFloor) {
        return depth > deepestFloor && isEntrance(depth, branch);
    }

    int floorFrame(int i,int width,int terrain,boolean visible,boolean visited){
        int frame=patch(i,width,terrain);
        return frame<0?-1:frame+(!visible&&visited?256:0);
    }

    int patch(int i, int width, int terrain) {
        if (quadrant < 0 || !PrisonLayout.floor(terrain)) return -1;
        return 8*(quadrant%2) + (i%width)%8 + 16*(8*(quadrant/2) + (i/width)%8);
    }
}
