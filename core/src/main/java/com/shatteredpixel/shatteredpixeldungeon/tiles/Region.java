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

    // Two cells sharing a vertex use the same four samples. Unknown terrain
    // contributes nothing and a secret door has exactly the weight of a wall.
    private static int vertex(int[] map,int w,int x,int y,boolean[] lit){
        int count=0;
        for(int v=y-1;v<=y;v++)for(int u=x-1;u<=x;u++){
            int i=v*w+u;
            if(u>=0 && u<w && i>=0 && i<map.length && lit[i] && PrisonLayout.wall(map[i]))count++;
        }
        return Math.min(2,count);
    }

    int shade(int[] map,int w,int i,boolean[] lit){
        if(this==NONE || !lit[i] || !PrisonLayout.floor(map[i]))return -1;
        int x=i%w,y=i/w;
        int a=vertex(map,w,x,y,lit),b=vertex(map,w,x+1,y,lit);
        int c=vertex(map,w,x,y+1,lit),d=vertex(map,w,x+1,y+1,lit);
        return (splash-1)*81+a+3*b+9*c+27*d;
    }

    // Corner illumination uses only visible samples. Walls are identical to
    // undiscovered doors. Shared vertices keep the wash continuous at seams.
    private static int pool(int[] map,int w,int x,int y,boolean[] lit){
        int shade=0,wet=0;
        for(int v=y-1;v<=y;v++)for(int u=x-1;u<=x;u++){
            int i=v*w+u;
            if(u<0 || u>=w || i<0 || i>=map.length || !lit[i])continue;
            int t=map[i];
            if(PrisonLayout.wall(t) || t==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM)shade++;
            if(t==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WATER)wet++;
        }
        return shade>0?0:wet>0?2:1;
    }
    int bounce(int[] map,int w,int i,boolean[] lit){
        if(this==NONE || !lit[i] || !PrisonLayout.floor(map[i]))return -1;
        int x=i%w,y=i/w;
        int a=pool(map,w,x,y,lit),b=pool(map,w,x+1,y,lit);
        int c=pool(map,w,x,y+1,lit),d=pool(map,w,x+1,y+1,lit);
        return (splash-1)*81+a+3*b+9*c+27*d;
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
