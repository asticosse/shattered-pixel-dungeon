// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.painters;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.util.Arrays;

public final class OrganicSewerShapeTest {
    public static void main(String[] args){
        // A projecting wall must leave an intact two-cell-deep bypass.
        for(int step:new int[]{1,-1,11,-11}){
            int along=Math.abs(step)==1?11:1;
            int[] patch=new int[121];
            Arrays.fill(patch,Terrain.WALL);
            for(int y=0;y<3;y++)for(int x=-2;x<=2;x++)patch[60+x*along+y*step]=Terrain.EMPTY;
            if(!OrganicSewerShape.canProject(patch,11,60,step))
                throw new AssertionError("broad side rejected");
            for(int y=-1;y<3;y++)for(int x=-2;x<=2;x++){
                int cell=60+x*along+y*step, saved=patch[cell];
                for(int t:new int[]{Terrain.DOOR,Terrain.SECRET_DOOR,Terrain.WATER,
                        Terrain.ENTRANCE,Terrain.EXIT,Terrain.TRAP,Terrain.CHASM}){
                    patch[cell]=t;
                    if(OrganicSewerShape.canProject(patch,11,60,step))
                        throw new AssertionError("protected terrain in projection");
                }
                patch[cell]=saved;
            }
            for(int i:new int[]{0,10,110,120})
                if(OrganicSewerShape.canProject(patch,11,i,step))throw new AssertionError("boundary");
        }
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
