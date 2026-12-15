// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.util.Arrays;
import java.lang.reflect.Method;

public final class RegionalReliefTest {
    private static void require(boolean ok,String message) {
        if(!ok) throw new AssertionError(message);
    }

    private static int[] relief(int[] map,int w) throws Exception {
        int[] out=new int[map.length];
        int[] before=map.clone();
        Method method;
        try {
            method=PrisonLayout.class.getDeclaredMethod("regionalRelief",int[].class,int.class,int[].class);
        } catch(NoSuchMethodException absent) {
            throw new AssertionError("Regional relief is not implemented",absent);
        }
        method.invoke(null,map,w,out);
        require(Arrays.equals(before,map),"changed gameplay map");
        return out;
    }

    public static void main(String[] args) throws Exception {
        int checks=0;
        for(int w=1;w<=47;w++) {
            for(int len=1;len<=w;len++) {
                int[] map=new int[3*w];
                Arrays.fill(map,Terrain.EMPTY);
                Arrays.fill(map,0,len,Terrain.WALL);
                int[] a=relief(map,w);
                for(int x=0;x<len;) {
                    int frame=a[x++];
                    require(frame>=0&&frame<12,"invalid wall frame");
                    int base=frame/6*6,t=frame-base;
                    if(t==0) {require(x+1<len&&a[x]==base+1&&a[x+1]==base+2,"broken triple");x+=2;}
                    else if(t==3) {require(x<len&&a[x]==base+4,"broken double");x++;}
                    else require(t==5&&len==1,"broken single");
                }
                for(int x=0;x<len;x++)map[x]=Terrain.SECRET_DOOR;
                require(Arrays.equals(a,relief(map,w)),"secret door revealed");
                checks++;
            }
        }
        int[] longWall=new int[3*45];Arrays.fill(longWall,Terrain.EMPTY);
        Arrays.fill(longWall,0,45,Terrain.WALL);
        int[] varied=relief(longWall,45);
        boolean aFamily=false,bFamily=false;
        for(int x=0;x<45;x++){aFamily|=varied[x]<6;bFamily|=varied[x]>=6;}
        require(aFamily&&bFamily,"long facade repeats a single motif");
        require(Arrays.equals(varied,relief(longWall,45)),"unstable wall variation");
        checks+=2;
        int[] ring={1,5,7,3,2,8,6,0};
        for(int bits=0;bits<256;bits++) {
            int[] map=new int[9];
            Arrays.fill(map,Terrain.EMPTY);
            for(int k=0;k<8;k++)if((bits&(1<<k))!=0)map[ring[k]]=Terrain.WALL;
            int wall=relief(map,3)[4];
            for(int k:ring)if(map[k]==Terrain.WALL)map[k]=Terrain.CHASM;
            int pit=relief(map,3)[4];
            require(wall==pit,"cliff rim missing for "+bits);
            require(wall==-1||wall>=33&&wall<=47||wall>=80&&wall<=110,"wrong dry frame");
            map[4]=Terrain.SECRET_TRAP;
            require(relief(map,3)[4]==pit,"secret trap revealed");
            checks++;
        }
        java.util.Set<Integer> wetFrames=new java.util.HashSet<>();
        for(int bits=0;bits<256;bits++){
            int[] map=new int[9];Arrays.fill(map,Terrain.WATER);
            for(int k=0;k<8;k++)if((bits&(1<<k))!=0)map[ring[k]]=Terrain.EMPTY;
            int wet=relief(map,3)[4];wetFrames.add(wet);
            require(wet==-1||wet>=17&&wet<=31||wet>=48&&wet<=78,"wrong wet frame");
            for(int k:ring)if(map[k]==Terrain.EMPTY)map[k]=Terrain.SECRET_TRAP;
            require(relief(map,3)[4]==wet,"shore reveals hidden trap");
            checks++;
        }
        require(wetFrames.size()==47,"shore topology incomplete");
        int[] doors={Terrain.ENTRANCE,Terrain.EXIT,Terrain.DOOR,Terrain.OPEN_DOOR,
            Terrain.LOCKED_DOOR,Terrain.CRYSTAL_DOOR,Terrain.HERO_LKD_DR,Terrain.LOCKED_EXIT,Terrain.UNLOCKED_EXIT,
            Terrain.PEDESTAL,Terrain.ALCHEMY,Terrain.BARRICADE,Terrain.REGION_DECO,Terrain.CUSTOM_DECO};
        for(int t:doors){
            int[] map=new int[9];Arrays.fill(map,Terrain.WALL);map[4]=t;
            require(relief(map,3)[4]==-1,"native landmark hidden: "+t);checks++;
        }
        int[] wrap=new int[9];Arrays.fill(wrap,Terrain.EMPTY);wrap[3]=Terrain.CHASM;
        require(relief(wrap,3)[2]==-1,"row wrap");
        checks++;
        System.out.println("OK "+checks+" regional relief topology and variation cases");
        int[] card={1,5,7,3};
        for(int mask=0;mask<16;mask++){
            int[] cliff=new int[9];Arrays.fill(cliff,Terrain.CHASM);
            for(int k=0;k<4;k++)if((mask&(1<<k))!=0)cliff[card[k]]=Terrain.EMPTY;
            int expected=mask==0?-1:112+mask;
            require(relief(cliff,3)[4]==expected,"missing vertical cliff face for mask "+mask);
            for(int k:card)if(cliff[k]==Terrain.EMPTY)cliff[k]=Terrain.SECRET_TRAP;
            require(relief(cliff,3)[4]==expected,"cliff face reveals hidden trap");
            checks++;
        }
        int[] cliffWrap=new int[9];Arrays.fill(cliffWrap,Terrain.CHASM);cliffWrap[3]=Terrain.EMPTY;
        require(relief(cliffWrap,3)[2]==-1,"cliff face wraps across rows");
        // Rear and side walls must not retain the old native wall art when they border a room.
        for(int mask=0;mask<8;mask++){
            int[] walls=new int[9];Arrays.fill(walls,Terrain.WALL);
            int[] sides={1,5,3};
            for(int k=0;k<3;k++)if((mask&(1<<k))!=0)walls[sides[k]]=Terrain.EMPTY;
            int expected=mask==0?-1:128+mask;
            require(relief(walls,3)[4]==expected,"missing side/rear wall for "+mask);
            require(PrisonLayout.sideWallFrame(walls,3,4)==expected,"wall overlay partition "+mask);
            walls[4]=Terrain.SECRET_DOOR;
            require(relief(walls,3)[4]==expected,"side wall reveals secret");
            checks++;
        }
        for(int t:new int[]{Terrain.DOOR,Terrain.OPEN_DOOR,Terrain.LOCKED_DOOR,Terrain.HERO_LKD_DR,Terrain.CRYSTAL_DOOR,Terrain.BOOKSHELF}){
            int[] walls=new int[9];Arrays.fill(walls,Terrain.WALL);
            walls[3]=Terrain.EMPTY;walls[7]=t;
            require(PrisonLayout.sideWallFrame(walls,3,4)==-1,"native sideways doorway or bookshelf covered");
            require(relief(walls,3)[4]==-1,"native landmark partition mismatch");
            checks++;
        }
        System.out.println("OK "+(checks+1)+" regional relief topology, variation, cliff and side wall cases");
    }
}
