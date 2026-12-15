// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
/** Reusable render-thread accumulator; Tilemap unions the two opposite cells. */
final class DirtyTileBounds {
    private int width,left,right,top,bottom;
    void begin(int columns){width=columns;left=columns;right=-1;top=Integer.MAX_VALUE;bottom=-1;}
    void add(int cell){
        int x=cell%width,y=cell/width;
        left=Math.min(left,x);right=Math.max(right,x);top=Math.min(top,y);bottom=Math.max(bottom,y);
    }
    int first(){return right<0?-1:top*width+left;}
    int last(){return right<0?-1:bottom*width+right;}
}
