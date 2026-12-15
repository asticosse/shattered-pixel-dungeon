// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;
public final class RegionalLongVaultTest {
    private static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    // Decode the compact atlas IDs independently of the renderer.
    static int canonical(int f,boolean large){
        if(large)return f;
        switch(f){case 120:return 16;case 121:return 32;case 122:return 79;case 123:return 111;}
        return f>=124&&f<=130?160+f-124:-1;
    }
    public static void main(String[] args){
        for(Region r:new Region[]{Region.SEWERS,Region.CAVES,Region.CITY,Region.HALLS})
            for(int n=1;n<=42;n++)for(int x=2;x<=7;x++){
                int w=52,start=3*w+x;
                int[] m=new int[w*7];Arrays.fill(m,WALL);
                Arrays.fill(m,start+2*w,start+2*w+n,EMPTY);
                int[] copy=m.clone();RegionalRenderCache c=new RegionalRenderCache(r);c.refresh(m,w);
                boolean large=r==Region.SEWERS||r==Region.CAVES;
                for(int i=0;i<m.length;i++){
                    int f=canonical(c.overlay(i),large);
                    if(f>=160&&f<=166){require(i>=start+1&&i<start+n-1&&m[i]==WALL&&c.ground(i)==-1,"long vault outside interior");}
                }
                if(n==1)require(canonical(c.overlay(start),large)==16,"isolated vault");
                else {require(canonical(c.overlay(start),large)==79,"left end");require(canonical(c.overlay(start+n-1),large)==32,"right end");}
                for(int j=1;j<n-1;){
                    int f=canonical(c.overlay(start+j),large);
                    if(n==3){require(f==111,"short vault");j++;continue;}
                    int len=f==164?3:f==160||f==162?2:0;
                    require(len>0&&j+len<=n-1,"missing complete long vault module n="+n+" frame="+f);
                    for(int k=0;k<len;k++)require(canonical(c.overlay(start+j+k),large)==f+k,"split motif");
                    j+=len;
                }
                require(Arrays.equals(m,copy),"changed map");
                int[] ids=new int[n];for(int i=0;i<n;i++)ids[i]=c.overlay(start+i);
                for(int i=0;i<n;i++)m[start+i]=SECRET_DOOR;
                c.refresh(m,w);for(int i=0;i<n;i++)require(c.overlay(start+i)==ids[i],"secret exposed");
            }
        System.out.println("OK "+checks+" long vault assertions");
    }
}
