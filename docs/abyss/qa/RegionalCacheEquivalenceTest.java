// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

/** Geometry-only changes must not invalidate both render layers. */
public final class RegionalCacheEquivalenceTest {
    private static int checks;
    private static void require(boolean value,String msg){
        if(!value)throw new AssertionError(msg);
        checks++;
    }
    public static void main(String[] args){
        int[][] groups={{EMPTY,EMPTY_DECO,SECRET_TRAP,TRAP,INACTIVE_TRAP},
                        {WALL,WALL_DECO,SECRET_DOOR},{GRASS,HIGH_GRASS,FURROWED_GRASS}};
        int[] context={EMPTY,WALL,CHASM,WATER,EMPTY_SP,SECRET_DOOR,DOOR,BOOKSHELF};
        for(Region r:new Region[]{Region.SEWERS,Region.PRISON,Region.CAVES,Region.CITY,Region.HALLS})
            for(int[] group:groups)for(int a:group)for(int b:group)for(int mask=0;mask<64;mask++){
                int w=7;int[] map=new int[w*w];
                for(int i=0;i<map.length;i++)map[i]=context[(i*13+mask*(i+3))&7];
                int cell=24;map[cell]=a;
                RegionalRenderCache cache=new RegionalRenderCache(r);
                require(cache.ensureFresh(map,w)==1,"first build missing");
                int revision=cache.revision();map[cell]=b;cache.invalidate();
                require(cache.ensureFresh(map,w)==0,"equivalent tile rebuilt geometry: "+r+" "+a+"->"+b);
                require(cache.revision()==revision,"equivalent tile advanced revision");
                RegionalRenderCache fresh=new RegionalRenderCache(r);fresh.refresh(map,w);
                require(Arrays.equals(cache.frames(),fresh.frames()),"stale geometry after equivalent tile");
                if(r!=Region.PRISON)for(int i=0;i<map.length;i++)
                    require(cache.overlay(i)==fresh.overlay(i),"stale overlay after equivalent tile");
                map[cell]=DOOR;cache.invalidate();
                require(cache.ensureFresh(map,w)==1,"non-equivalent tile failed to rebuild");
                fresh.refresh(map,w);require(Arrays.equals(cache.frames(),fresh.frames()),"changed door left stale geometry");
            }
        System.out.println("OK "+checks+" visual cache equivalence assertions");
    }
}
