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
        for(Region r:Region.values())if(r!=Region.NONE)for(int n=1;n<=3;n++){
            int[] map=new int[25]; Arrays.fill(map,WALL);
            for(int j=0;j<n;j++)map[11+j]=EMPTY;
            boolean[] lit=new boolean[25];Arrays.fill(lit,true);
            RegionalRenderCache c=new RegionalRenderCache(r);c.refresh(map,5);
            java.util.Set<Integer> skip=new java.util.HashSet<>();
            for(int j=0;j<n;j++){
                int f=(r.splash-1)*12+(n==3?0:n==2?3:5)+j;
                require(c.arcade(6+j,lit,skip)==f && c.arcade(11+j,lit,skip)==f+6,"unaligned arcade");
                lit[6+j]=false;
                require(c.arcade(11+j,lit,skip)<0,"hidden wall");
                lit[6+j]=true;lit[11+j]=false;
                require(c.arcade(6+j,lit,skip)<0,"hidden floor");
                lit[11+j]=true;skip.add(6+j);
                require(c.arcade(11+j,lit,skip)<0,"custom landmark");
                skip.clear();
            }
            for(int t:new int[]{DOOR,EXIT,ENTRANCE,WATER,EMPTY_SP}){
                map[11]=t;c.refresh(map,5);
                require(c.arcade(11,lit,skip)<0 && c.arcade(6,lit,skip)<0,"protected terrain");
            }
        }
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
