/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import java.util.Random;
public final class CornerSpawn {
    private CornerSpawn(){}
    public static int[] corners(int a,int b,int exit,int width,int height){
        if(width<3||height<3||(long)width*height>Integer.MAX_VALUE||a<0||b<0||exit<0||a>=width*height||b>=width*height||exit>=width*height||a/width!=b/width)return new int[0];
        int left=Math.min(a%width,b%width),right=Math.max(a%width,b%width),top=a/width,bottom=exit/width+1;
        if(left<=0||right>=width-1||left==right||top<=0||bottom>=height-1||bottom<=top)return new int[0];
        return new int[]{top*width+left,top*width+right,bottom*width+left,bottom*width+right};
    }
    public static int choose(int[] corners,boolean[] free,long seed,int wave,int ordinal){
        if(corners==null||free==null||corners.length!=4||free.length!=4||wave<1||ordinal<0)return -1;
        int n=0;for(boolean f:free)if(f)n++;
        if(n==0)return -1;
        long key=seed^((long)wave*0x9E3779B97F4A7C15L)^((long)ordinal*0xBF58476D1CE4E5B9L);
        int pick=new Random(key).nextInt(n);
        for(int i=0;i<4;i++)if(free[i]&&pick--==0)return corners[i];
        return -1;
    }
}
