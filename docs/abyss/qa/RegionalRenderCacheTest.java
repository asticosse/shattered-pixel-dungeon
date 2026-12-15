// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.util.Arrays;

public final class RegionalRenderCacheTest {
    static int checks;
    static void require(boolean v,String m){if(!v)throw new AssertionError(m);checks++;}
    public static void main(String[] args) {
        for(Region r:new Region[]{Region.SEWERS,Region.CAVES,Region.PRISON}){
            int w=33;int[] map=new int[w*25];Arrays.fill(map,Terrain.EMPTY);
            for(int i=0;i<w;i++)map[i]=Terrain.WALL;
            RegionalRenderCache cache=new RegionalRenderCache(r);
            require(cache.refresh(map,w),"initial layout not rebuilt");
            int[] frames=cache.frames().clone();
            for(int i=0;i<200;i++){
                require(!cache.refresh(map,w),"visibility-only update rebuilt geometry");
                require(Arrays.equals(cache.frames(),frames),"geometry changed without terrain change");
            }
            int cell=w*3+9;
            map[cell]=Terrain.WALL;
            require(cache.refresh(map,w),"terrain mutation missed");
            int[] expected=new int[map.length];
            if(r==Region.PRISON)PrisonLayout.decorate(map,w,expected);
            else PrisonLayout.regionalRelief(map,w,expected,r==Region.CAVES);
            require(Arrays.equals(cache.frames(),expected),"cached layout differs from fresh layout");
            require(!cache.refresh(map,w),"duplicate invalidation rebuilt geometry");
            int[] replacement=map.clone();
            require(cache.refresh(replacement,w),"replacement map not detected");
            require(cache.refresh(replacement,25),"map width change not detected");
        }
        // Floor atlas keeps lit and remembered materials in one tilemap.
        int[] map={Terrain.EMPTY,Terrain.SECRET_TRAP,Terrain.WALL};
        for(Region r:new Region[]{Region.SEWERS,Region.CAVES,Region.CITY,Region.HALLS})
            for(int i=0;i<map.length;i++)for(boolean visible:new boolean[]{false,true})for(boolean visited:new boolean[]{false,true}){
                int id=r.patch(i,3,map[i]);
                int expected=id<0?-1:id+(!visible&&visited?256:0);
                require(r.floorFrame(i,3,map[i],visible,visited)==expected,"floor atlas index mismatch");
            }
        System.out.println("OK "+checks+" regional render cache and combined-floor assertions");
    }
}
