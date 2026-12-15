// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.util.Arrays;
import java.lang.reflect.Method;

public final class RegionalBridgeTest {
    static int checks;
    static void require(boolean value,String message){if(!value)throw new AssertionError(message);checks++;}
    static int[] relief(int[] map,int w,boolean caves)throws Exception{
        int[] original=map.clone(),out=new int[map.length];
        Method m;
        try{m=PrisonLayout.class.getDeclaredMethod("regionalRelief",int[].class,int.class,int[].class,boolean.class);}
        catch(NoSuchMethodException e){throw new AssertionError("Cave bridge selection is absent",e);}
        m.invoke(null,map,w,out,caves);
        require(Arrays.equals(original,map),"changed gameplay terrain");
        return out;
    }
    static boolean bridge(int id){return id>=12&&id<=15;}
    public static void main(String[] args)throws Exception{
        int[] ring={1,5,7,3};
        int[] options={Terrain.EMPTY,Terrain.CHASM,Terrain.WALL,Terrain.WATER,Terrain.SECRET_DOOR};
        for(int code=0;code<625;code++){
            int[] map=new int[9];Arrays.fill(map,Terrain.WALL);map[4]=Terrain.EMPTY;
            int k=code;
            for(int i:ring){map[i]=options[k%5];k/=5;}
            boolean horizontal=map[1]==Terrain.CHASM&&map[7]==Terrain.CHASM&&map[3]==Terrain.EMPTY&&map[5]==Terrain.EMPTY;
            boolean vertical=map[3]==Terrain.CHASM&&map[5]==Terrain.CHASM&&map[1]==Terrain.EMPTY&&map[7]==Terrain.EMPTY;
            int frame=relief(map,3,true)[4];
            require(horizontal?frame==12||frame==13:vertical?frame==14||frame==15:!bridge(frame),"wrong bridge topology "+code);
            require(!bridge(relief(map,3,false)[4]),"bone bridge outside caves");
            for(int t:new int[]{Terrain.EMPTY_DECO,Terrain.SECRET_TRAP,Terrain.TRAP,Terrain.INACTIVE_TRAP}){
                map[4]=t;require(relief(map,3,true)[4]==frame,"revealed floor or trap state "+t);
            }
            for(int t:new int[]{Terrain.CHASM,Terrain.WATER,Terrain.ENTRANCE,Terrain.EXIT,Terrain.DOOR,Terrain.PEDESTAL,Terrain.ALCHEMY,Terrain.EMPTY_SP,Terrain.GRASS}){
                map[4]=t;require(!bridge(relief(map,3,true)[4]),"bridge hides landmark or non-path "+t);
            }
        }
        int[] map=new int[7*5];Arrays.fill(map,Terrain.CHASM);
        for(int x=0;x<7;x++)map[2*7+x]=Terrain.EMPTY;
        int[] a=relief(map,7,true);
        require(!bridge(a[14])&&!bridge(a[20]),"bridge wraps at edge");
        for(int i=15;i<20;i++)require(a[i]==12||a[i]==13,"discontinuous existing bridge");
        require(Arrays.equals(a,relief(map,7,true)),"unstable bridge selection");
        int[] deck=new int[25];Arrays.fill(deck,Terrain.WATER);
        for(int x=0;x<5;x++)deck[10+x]=Terrain.EMPTY_SP;
        int[] painted=relief(deck,5,false);
        require(painted[10]<136&&painted[14]<136,"map border painted as deck");
        for(int i=11;i<14;i++)require(painted[i]>=136&&painted[i]<=137,"horizontal special timber missing");
        deck[12]=Terrain.PEDESTAL;
        require(relief(deck,5,false)[12]<136,"wood covers pedestal");
        require(relief(deck,5,true)[11]<136,"sewer timber leaks to caves");
        System.out.println("OK "+checks+" cave bridge and special timber assertions");
    }
}
