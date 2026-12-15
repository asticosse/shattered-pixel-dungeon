// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;
import java.util.Arrays;

public final class RegionalVolumeTest {
    private static int checks;
    static void check(boolean ok,String message) {
        if(!ok) throw new AssertionError(message);
        checks++;
    }

    private static int[] relief(int[] map,int w,boolean caves){
        int[] original=map.clone(),out=new int[map.length];
        PrisonLayout.regionalRelief(map,w,out,caves);
        check(Arrays.equals(original,map),"terrain mutation");
        return out;
    }

    static void decks(){
        for(boolean vertical:new boolean[]{false,true})for(int count=1;count<=5;count++){
            int[] map=new int[81];
            int step=vertical?9:1,start=40-(count/2)*step;
            for(int i=0;i<count;i++)map[start+i*step]=EMPTY_SP;
            map[start-step]=EMPTY;map[start+count*step]=EMPTY_DECO;
            int[] a=relief(map,9,true);
            for(int i=0;i<count;i++){
                int f=a[start+i*step];
                check(f>=(vertical?138:136)&&f<=(vertical?139:137),"native chasm deck "+count+"/"+vertical);
            }
            map[start-step]=WALL;
            check(relief(map,9,true)[start]<136,"dead end falsely painted as bridge");
            map[start-step]=EMPTY;
            map[start+(vertical?1:9)]=WATER;
            check(relief(map,9,true)[start]<136,"one bank missing");
        }
    }

    static void crowns(){
        for(Region r:new Region[]{Region.SEWERS,Region.CAVES,Region.CITY,Region.HALLS}){
            RegionalRenderCache c=new RegionalRenderCache(r);
            boolean small=r==Region.CITY||r==Region.HALLS;
            int[] map=new int[25];
            for(int t:new int[]{EMPTY,SECRET_TRAP,TRAP,EMPTY_SP,WATER,GRASS,ENTRANCE,EXIT,DOOR,LOCKED_DOOR,PEDESTAL,ALCHEMY,BOOKSHELF,STATUE,CUSTOM_DECO_EMPTY}){
                for(int mask=0;mask<4;mask++){
                    Arrays.fill(map,EMPTY);
                    map[12]=t;map[17]=WALL;
                    if((mask&1)!=0)map[16]=WALL;
                    if((mask&2)!=0)map[18]=WALL_DECO;
                    c.refresh(map,5);
                    boolean eligible=PrisonLayout.floor(t)||t==EMPTY_SP||t==WATER;
                    int expected=eligible?(small?19:140)+mask:-1;
                    check(c.overlay(12)==expected,"crown overlaps a landmark or misses floor "+r+"/"+t);
                    map[17]=SECRET_DOOR;c.refresh(map,5);
                    check(c.overlay(12)==expected,"crown reveals secret");
                    map[17]=BOOKSHELF;c.refresh(map,5);
                    check(c.overlay(12)==-1,"bookcase cap replaced");
                }
            }
            for(int below:new int[]{STATUE,STATUE_SP,REGION_DECO,REGION_DECO_ALT,MINE_CRYSTAL,
                    MINE_BOULDER,ALCHEMY,BARRICADE,BOOKSHELF,LOCKED_EXIT,UNLOCKED_EXIT,DOOR,OPEN_DOOR}){
                for(int visible:new int[]{11,18}){
                    Arrays.fill(map,WALL);
                    map[17]=below;map[visible]=EMPTY;
                    c.refresh(map,5);
                    check(c.overlay(12)==-1 && c.ground(12)==-1,"native overhang hidden "+below);
                }
            }
            int[] corner={6,8,18,16};
            for(int mask=1;mask<16;mask++){
                Arrays.fill(map,WALL);
                for(int k=0;k<4;k++)if((mask&(1<<k))!=0)map[corner[k]]=EMPTY;
                c.refresh(map,5);
                check(c.overlay(12)==(small?22:143)+mask,"diagonal joint "+mask);
            }
            for(int w=1;w<=12;w++){
                int[] cells=new int[w*7];Arrays.fill(cells,WALL);cells[2*w-1]=EMPTY;
                c.refresh(cells,w);
                if(w>2)check(c.overlay(2*w)==-1,"wrapped across row");
            }
        }
    }

    public static void main(String[] args) {
        int[] map=new int[25];Arrays.fill(map,WALL);map[12]=EMPTY_SP;
        int[] nativeTiles=new int[25];PrisonLayout.decorate(map,5,nativeTiles);
        check(nativeTiles[7]<0,"Prison must keep native special floor");
        for(boolean cave:new boolean[]{false,true}){
            int[] a=relief(map,5,cave);
            check(a[7]>=0&&a[7]<12,"missing facade at special floor");
            check(a[11]==130&&a[13]==132&&a[17]==129,"missing lateral/rear wall at special floor");
            map[11]=SECRET_DOOR;check(Arrays.equals(a,relief(map,5,cave)),"secret door visible");map[11]=WALL;
            map[11]=CHASM;check(relief(map,5,cave)[11]==114,"missing cliff under special floor");map[11]=WALL;
        }
        decks();crowns();
        for(int t:new int[]{EMPTY,EMPTY_SP,EMPTY_DECO,GRASS,HIGH_GRASS,SECRET_TRAP,TRAP,INACTIVE_TRAP,FURROWED_GRASS})
            check(PrisonLayout.nativeWaterNeighbour(t)==WATER,"double bank on "+t);
        for(int t:new int[]{WALL,SECRET_DOOR,DOOR,LOCKED_DOOR,ENTRANCE,EXIT,STATUE,ALCHEMY,PEDESTAL,CHASM})
            check(PrisonLayout.nativeWaterNeighbour(t)==t,"missing native shoreline near "+t);
        System.out.println("OK "+checks+" regional volume assertions");
    }
}
