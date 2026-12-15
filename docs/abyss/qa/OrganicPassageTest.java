// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.painters;
import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

public final class OrganicPassageTest {
    private static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static boolean turn(int[] map,int w,int i){
        try{return (boolean)OrganicSewerShape.class.getMethod("canOpenTurn",int[].class,int.class,int.class).invoke(null,map,w,i);}
        catch(ReflectiveOperationException e){throw new AssertionError("missing passage turn predicate",e);}
    }
    public static void main(String[] args){
        int w=9,i=4*w+4;
        int[] offsets={-w-1,-w,-w+1,-1,1,w-1,w,w+1};
        // Exhaust every pattern of wall/plain floor in the 8 neighbours.
        for(int mask=0;mask<256;mask++)for(int variant=0;variant<8;variant++){
            int[] m=new int[w*w];Arrays.fill(m,WALL);
            for(int j=0;j<8;j++)if((mask&(1<<j))!=0)m[i+offsets[j]]=(variant&(1<<(j%3)))==0?EMPTY:EMPTY_DECO;
            int[] original=m.clone();
            boolean expected=mask==11||mask==22||mask==104||mask==208;
            require(turn(m,w,i)==expected,"incorrect isolated bend mask="+mask);
            require(Arrays.equals(m,original),"predicate mutated map");
            if(expected)for(int j=-1;j<8;j++){
                int p=j<0?i:i+offsets[j],old=m[p];
                for(int t:new int[]{DOOR,SECRET_DOOR,ENTRANCE,EXIT,TRAP,SECRET_TRAP,CHASM,WATER,HIGH_GRASS,PEDESTAL,EMPTY_SP,WALL_DECO,REGION_DECO}){
                    m[p]=t;require(!turn(m,w,i),"special terrain accepted "+t);m[p]=old;
                }
            }
        }
        for(int width=1;width<=10;width++)for(int h=1;h<=10;h++){
            int[] m=new int[width*h];Arrays.fill(m,EMPTY);
            for(int p=-1;p<=m.length;p++)require(!turn(m,width,p),"invalid all-floor map accepted");
        }
        System.out.println("OK "+checks+" organic passage assertions");
    }
}
