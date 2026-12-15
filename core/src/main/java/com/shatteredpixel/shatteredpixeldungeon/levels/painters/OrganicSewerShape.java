// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.painters;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/** A clipped corner has five wall neighbors and a complete inward 2x2 floor.
 * The three remaining floor cells stay mutually connected without this cell. */
public final class OrganicSewerShape {
    private OrganicSewerShape(){}
    private static boolean plain(int t){return t==Terrain.EMPTY||t==Terrain.EMPTY_DECO;}
    public static boolean canChamfer(int[] map,int w,int i,int dx,int dy){
        if(w<3||i<0||i>=map.length||Math.abs(dx)!=1||Math.abs(dy)!=1)return false;
        int x=i%w,y=i/w;
        if(x==0||x==w-1||y==0||i+w+1>=map.length||!plain(map[i]))return false;
        int v=dy*w;
        return map[i+dx]==Terrain.WALL&&map[i+v]==Terrain.WALL
            &&map[i+dx+v]==Terrain.WALL&&map[i-dx+v]==Terrain.WALL&&map[i+dx-v]==Terrain.WALL
            &&plain(map[i-dx])&&plain(map[i-v])&&plain(map[i-dx-v]);
    }
}
