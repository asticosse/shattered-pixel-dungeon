// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.Arrays;
import java.util.HashSet;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

public final class RegionalCompactRimTest {
    private static int checks;
    private static void require(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
        checks++;
    }
    public static void main(String[] args){
        int[] ring={7,13,17,11,8,18,16,6};
        for(Region region:new Region[]{Region.CITY,Region.HALLS}){
            HashSet<Integer> ids=new HashSet<>();
            for(int bits=0;bits<256;bits++){
                int[] map=new int[25];Arrays.fill(map,EMPTY);
                for(int k=0;k<8;k++)if((bits&(1<<k))!=0)map[ring[k]]=WALL;
                int[] original=map.clone(),full=new int[25];
                PrisonLayout.regionalRelief(map,5,full);
                int f=full[12],expected=f<0?-1:f<48?f+7:f-25;
                RegionalRenderCache c=new RegionalRenderCache(region);c.refresh(map,5);
                require(c.ground(12)==expected,"missing compact dry rim "+region+"/"+bits);
                require(Arrays.equals(original,map),"changed playable map");ids.add(expected);
                for(int k:ring)if(map[k]==WALL)map[k]=SECRET_DOOR;
                map[12]=SECRET_TRAP;c.refresh(map,5);
                require(c.ground(12)==expected,"rim reveals hidden content");
                for(int t:new int[]{DOOR,OPEN_DOOR,LOCKED_DOOR,CRYSTAL_DOOR,HERO_LKD_DR,ENTRANCE,EXIT,PEDESTAL,ALCHEMY,BOOKSHELF,STATUE,CUSTOM_DECO_EMPTY,EMPTY_SP,WATER}){
                    map[12]=t;c.refresh(map,5);
                    require(c.ground(12)==-1,"rim obscures native landmark "+t);
                }
            }
            require(ids.size()==47,"incomplete contour topology");
        }
        System.out.println("OK "+checks+" compact dry rim assertions");
    }
}
