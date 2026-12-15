// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.painters;
import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

public final class OrganicWideCornerTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static boolean wide(int[] map,int w,int i,int dx,int dy){
        try{return (boolean)OrganicSewerShape.class.getMethod("canRound",int[].class,int.class,int.class,int.class,int.class).invoke(null,map,w,i,dx,dy);}
        catch(ReflectiveOperationException e){throw new AssertionError("missing wide corner predicate",e);}
    }
    public static void main(String[] args){
        int w=11,i=5*w+5;
        for(int dx:new int[]{-1,1})for(int dy:new int[]{-1,1})for(int mask=0;mask<512;mask++){
            int[] map=new int[w*w];Arrays.fill(map,WALL);
            for(int y=0;y<3;y++)for(int x=0;x<3;x++)map[i-x*dx-y*dy*w]=(mask&(1<<(x+3*y)))==0?EMPTY:EMPTY_DECO;
            int[] original=map.clone();
            require(wide(map,w,i,dx,dy),"safe three-cell corner rejected");
            require(Arrays.equals(map,original),"predicate mutates map");
            for(int y=-1;y<3;y++)for(int x=-1;x<3;x++){
                int p=i-x*dx-y*dy*w,old=map[p];
                for(int t:new int[]{DOOR,SECRET_DOOR,ENTRANCE,EXIT,TRAP,SECRET_TRAP,CHASM,WATER,HIGH_GRASS,PEDESTAL,EMPTY_SP}){
                    map[p]=t;require(!wide(map,w,i,dx,dy),"unsafe corner accepted "+x+","+y+" terrain="+t);
                }
                map[p]=old;
            }
            // Every walkable cell outside the removed L remains connected via the six survivors.
            map[i]=map[i-dx]=map[i-dy*w]=WALL;
            boolean[] seen=new boolean[map.length];int[] queue=new int[map.length];int head=0,tail=1;
            queue[0]=i-dx-dy*w;seen[queue[0]]=true;
            while(head<tail){int p=queue[head++];for(int d:new int[]{-1,1,-w,w}){int q=p+d;if(q>=0&&q<map.length&&!seen[q]&&(map[q]==EMPTY||map[q]==EMPTY_DECO)){seen[q]=true;queue[tail++]=q;}}}
            require(tail==6,"remaining floor disconnected");
        }
        for(int n=1;n<7;n++)for(int p=0;p<n*n;p++)for(int dx:new int[]{-1,1})for(int dy:new int[]{-1,1}){
            int[] m=new int[n*n];Arrays.fill(m,EMPTY);
            require(!wide(m,n,p,dx,dy),"invalid boundary accepted");
        }
        System.out.println("OK "+checks+" wide corner assertions");
    }
}
