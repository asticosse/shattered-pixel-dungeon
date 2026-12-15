// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;
public final class RegionalCompactCliffTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args){
        int[] near={7,13,17,11};
        for(Region r:new Region[]{Region.CITY,Region.HALLS})
        for(int mask=0;mask<16;mask++)
        for(int floor:new int[]{EMPTY,EMPTY_DECO,EMPTY_SP,SECRET_TRAP,TRAP,INACTIVE_TRAP,GRASS,HIGH_GRASS,FURROWED_GRASS}){
            int[] map=new int[25];Arrays.fill(map,CHASM);
            for(int j=0;j<4;j++)if((mask&(1<<j))!=0)map[near[j]]=floor;
            int[] before=map.clone();
            RegionalRenderCache c=new RegionalRenderCache(r);c.refresh(map,5);
            require(c.ground(12)==(mask==0?-1:103+mask),"cliff topology "+r+"/"+mask+"/"+floor);
            require(Arrays.equals(before,map),"changed terrain");
            for(int t:new int[]{DOOR,OPEN_DOOR,LOCKED_DOOR,CRYSTAL_DOOR,HERO_LKD_DR,ENTRANCE,EXIT,PEDESTAL,ALCHEMY,BOOKSHELF,STATUE,CUSTOM_DECO_EMPTY,EMPTY_SP,WATER,SECRET_DOOR}){
                map[12]=t;c.refresh(map,5);
                require(c.ground(12)<104,"painted cliff on landmark");
            }
        }
        System.out.println("OK "+checks+" compact cliff topology assertions");
    }
}
