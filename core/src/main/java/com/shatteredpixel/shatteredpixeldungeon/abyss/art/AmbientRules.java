/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.art;
import java.util.Arrays;
import java.util.function.IntPredicate;
/** Pure render-only selection and flicker; never consumes the gameplay RNG. */
public final class AmbientRules {
    private AmbientRules(){}
    public static final int MAX_SOURCES=4;
    public static int[] nearest(int width,int hero,boolean[] fov,IntPredicate candidate,int limit){
        if(width<=0||fov==null||hero<0||hero>=fov.length||candidate==null||limit<=0)return new int[0];
        int cap=Math.min(MAX_SOURCES,limit),count=0;int[] cells=new int[cap],distance=new int[cap];
        int hx=hero%width,hy=hero/width;
        int lastRow=(fov.length-1)/width;
        for(int row=Math.max(0,hy-10);row<=Math.min(lastRow,hy+10);row++)
        for(int c=row*width+Math.max(0,hx-10),endCell=Math.min(fov.length,row*width+Math.min(width,hx+11));c<endCell;c++)if(fov[c]&&candidate.test(c)){
            int dx=c%width-hx,dy=c/width-hy;if(Math.abs(dx)>10||Math.abs(dy)>10)continue;
            int d=dx*dx+dy*dy;if(d>100)continue;
            int i=0;while(i<count&&distance[i]<=d)i++;
            if(i==cap)continue;
            int end=Math.min(count,cap-1);for(int j=end;j>i;j--){cells[j]=cells[j-1];distance[j]=distance[j-1];}
            cells[i]=c;distance[i]=d;count=Math.min(cap,count+1);
        }
        return Arrays.copyOf(cells,count);
    }
    public static final float HERO_SCALE=1.65f;
    public static final int MOTES_PER_SOURCE=1;
    public static int[] select(int width,int hero,boolean[] fov,IntPredicate primary,IntPredicate floor){
        int[] main=nearest(width,hero,fov,primary,3);
        int[] extra=nearest(width,hero,fov,c->floor.test(c)&&!primary.test(c),1);
        int[] result=Arrays.copyOf(main,main.length+extra.length);
        System.arraycopy(extra,0,result,main.length,extra.length);
        return result;
    }
    public static float radius(int depth,boolean primary){return primary?(depth<=5?10:12):7;}
    public static float intensity(int cell,float seconds,boolean primary){return flicker(cell,seconds)*(primary?1f:.40f);}
    public static float moteAlpha(float phase,boolean primary){return (float)Math.sin(Math.PI*Math.max(0,Math.min(1,phase)))*(primary?.28f:.12f);}
    public static final float MOTE_SIZE=.8f;
    public static int moteColor(int depth){return depth<=5?0x9fe5dd:depth==6?0xffd18a:depth<=15?0xb7e8ff:depth<=20?0xb1f4ca:0xffae6c;}
    // Water glints move laterally. Cinders rise, mineral dust settles.
    public static float travel(int depth,boolean wet,float phase){
        if(wet)return (float)Math.sin(phase*Math.PI*2)*.7f;
        return (.5f-phase)*(depth<=5?4f:depth==6?6f:depth<=15?-5f:depth<=20?4f:7f);
    }
    public static float speed(int depth,boolean wet){
        return wet?.16f:depth==6?.18f:depth<=15?.08f:depth<=20?.07f:.135f;
    }
    public static float fade(float age){
        float t=Math.max(0,Math.min(1,age/.35f));
        return t*t*(3-2*t);
    }
    public static float phase(int cell,int index){return ((cell*31L+index*73L)&255)/256f;}
    public static float flicker(int cell,float seconds){double p=phase(cell,0)*Math.PI*2;return (float)(.13+.025*Math.sin(seconds*1.8+p)+.015*Math.sin(seconds*3.1+p*1.7));}
    public static int lightColor(int depth){return depth<=5?0x648e96:depth==6?0xe5a05d:depth<=15?0x91b7d1:depth<=20?0x8db7a1:0xc48368;}
}
