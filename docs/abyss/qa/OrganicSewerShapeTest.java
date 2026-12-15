// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.painters;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.util.Arrays;

public final class OrganicSewerShapeTest {
    public static void main(String[] args){
        int count=0;
        for(int dx:new int[]{-1,1})for(int dy:new int[]{-1,1}){
            int[] ring={dx,dy*5,dx+dy*5,-dx+dy*5,dx-dy*5,-dx,-dy*5,-dx-dy*5};
            for(int mask=0;mask<256;mask++){
                int[] map=new int[25];Arrays.fill(map,Terrain.WALL);map[12]=Terrain.EMPTY;
                for(int k=0;k<8;k++)map[12+ring[k]]=(mask&(1<<k))!=0?Terrain.EMPTY:Terrain.WALL;
                int[] before=map.clone();
                boolean safe=OrganicSewerShape.canChamfer(map,5,12,dx,dy);
                if(safe!=(mask==224))throw new AssertionError("incorrect corner topology "+mask);
                if(!Arrays.equals(map,before))throw new AssertionError("candidate check mutates map");
                count++;
            }
            int[] map=new int[25];Arrays.fill(map,Terrain.WALL);map[12]=Terrain.EMPTY_DECO;
            for(int k=5;k<8;k++)map[12+ring[k]]=Terrain.EMPTY;
            if(!OrganicSewerShape.canChamfer(map,5,12,dx,dy))throw new AssertionError("decorated floor rejected");
            for(int t:new int[]{Terrain.ENTRANCE,Terrain.EXIT,Terrain.SECRET_TRAP,Terrain.TRAP,Terrain.WATER,Terrain.EMPTY_SP,Terrain.GRASS}){
                map[12]=t;if(OrganicSewerShape.canChamfer(map,5,12,dx,dy))throw new AssertionError("special cell altered");
            }
            map[12]=Terrain.EMPTY;
            for(int k=0;k<5;k++){
                map[12+ring[k]]=Terrain.SECRET_DOOR;
                if(OrganicSewerShape.canChamfer(map,5,12,dx,dy))throw new AssertionError("hidden door isolated");
                map[12+ring[k]]=Terrain.WALL;
            }
            for(int i:new int[]{0,4,5,9,20,24})if(OrganicSewerShape.canChamfer(map,5,i,dx,dy))throw new AssertionError("map boundary");
        }
        System.out.println("OK "+count+" exhaustive organic corner configurations and landmark guards");
    }
}
