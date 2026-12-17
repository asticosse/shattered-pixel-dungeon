// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;
public final class RegionalSideRunTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args){
        for(Region r:new Region[]{Region.SEWERS,Region.CAVES,Region.CITY,Region.HALLS})
            for(int dir=0;dir<3;dir++)for(int n=1;n<=40;n++){
                int w=48,start=3*w+3,step=dir==0?1:w,off=dir==0?-w:dir==1?1:-1;
                int[] m=new int[w*w];Arrays.fill(m,WALL);
                for(int j=0;j<n;j++)m[start+j*step+off]=EMPTY;
                int[] original=m.clone();RegionalRenderCache c=new RegionalRenderCache(r);c.refresh(m,w);
                boolean large=r==Region.SEWERS||r==Region.CAVES;
                int legacy=dir==0?129:dir==1?130:132,first=(large?168:88)+5*dir;
                int previous=0,repeats=0;
                for(int j=0;j<n;){
                    int f=c.overlay(start+j*step);
                    if(n==1){require(f==(large?legacy:legacy-117),"single side changed");j++;continue;}
                    int len=f==first?2:f==first+2?3:0;
                    require(len>0&&j+len<=n,"missing full side module n="+n+" frame="+f);
                    for(int k=0;k<len;k++){
                        require(c.overlay(start+(j+k)*step)==f+k,"split side module");
                        require(c.ground(start+(j+k)*step)==-1,"side overwrote ground");
                    }
                    if(previous==len)repeats++;
                    previous=len;
                    j+=len;
                }
                require(repeats<=1,"repeated galleries");
                require(Arrays.equals(m,original),"map changed");
                int[] ids=new int[n];for(int j=0;j<n;j++){ids[j]=c.overlay(start+j*step);m[start+j*step]=SECRET_DOOR;}
                c.refresh(m,w);for(int j=0;j<n;j++)require(c.overlay(start+j*step)==ids[j],"revealed secret");
                for(int j=0;j<n;j++)m[start+j*step]=DOOR;
                c.refresh(m,w);for(int j=0;j<n;j++)require(c.overlay(start+j*step)==-1,"covered door");
            }
        System.out.println("OK "+checks+" side run assertions");
    }
}
