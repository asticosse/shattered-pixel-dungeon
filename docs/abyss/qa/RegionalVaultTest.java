// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

public final class RegionalVaultTest {
    private static int checks;
    private static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args){
        int w=9,h=7,cell=3*w+4;
        int[] ids={16,32,79,111};
        for(Region r:new Region[]{Region.SEWERS,Region.CAVES,Region.CITY,Region.HALLS}){
            boolean compact=r==Region.CITY||r==Region.HALLS;
            int[] expected=compact?new int[]{120,121,122,123}:ids;
            for(int mask=0;mask<4;mask++){
                int[] map=new int[w*h];Arrays.fill(map,WALL);
                map[cell+2*w]=EMPTY;
                if((mask&1)!=0)map[cell+2*w-1]=EMPTY;
                if((mask&2)!=0)map[cell+2*w+1]=EMPTY;
                int[] before=map.clone();RegionalRenderCache c=new RegionalRenderCache(r);c.refresh(map,w);
                require(c.overlay(cell)==expected[mask],"missing upper vault "+r+" mask="+mask);
                require(c.ground(cell)==-1,"vault overwrites ground");
                require(Arrays.equals(before,map),"vault changed terrain");
                map[cell]=SECRET_DOOR;c.refresh(map,w);
                require(c.overlay(cell)==expected[mask],"revealed secret");
                map[cell]=DOOR;c.refresh(map,w);require(c.overlay(cell)==-1,"covered door");
                map[cell]=WALL;map[cell+w]=BOOKSHELF;c.refresh(map,w);require(c.overlay(cell)==-1,"covered native bookshelf");
                map[cell+w]=WALL;map[cell+2*w]=BOOKSHELF;c.refresh(map,w);require(c.overlay(cell)==-1,"covered native facade");
                map[cell+2*w]=EMPTY;map[cell-1]=EMPTY;c.refresh(map,w);require(compact?c.overlay(cell)>=12&&c.overlay(cell)<=18:c.overlay(cell)>=129,"vault overwrote side relief");
            }
        }
        System.out.println("OK "+checks+" upper vault assertions");
    }
}
