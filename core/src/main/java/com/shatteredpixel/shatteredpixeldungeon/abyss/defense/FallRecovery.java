/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
public final class FallRecovery {
    private FallRecovery() {}
    public static int landing(int width,int height,int current,int previous,int entrance,boolean[] safe,boolean[] known) {
        if(width<3||height<3||(long)width*height>Integer.MAX_VALUE||safe==null||known==null
            ||safe.length!=width*height||known.length!=safe.length||current<0||current>=safe.length) return -1;
        if(valid(current,width,height,safe)) return current;
        if(valid(previous,width,height,safe)&&known[previous]&&distance(width,current,previous)<=1) return previous;
        int best=-1,dist=Integer.MAX_VALUE;
        for(int i=0;i<safe.length;i++) if(valid(i,width,height,safe)&&known[i]){
            int d=distance(width,current,i);
            if(d<=2&&d<dist){best=i;dist=d;}
        }
        if(best>=0)return best;
        if(valid(entrance,width,height,safe))return entrance;
        for(int i=0;i<safe.length;i++) if(valid(i,width,height,safe)&&known[i]){
            int d=distance(width,current,i);if(d<dist){best=i;dist=d;}
        }
        if(best>=0)return best;
        for(int i=0;i<safe.length;i++) if(valid(i,width,height,safe)){
            int d=distance(width,current,i);if(d<dist){best=i;dist=d;}
        }
        return best;
    }
    private static boolean valid(int p,int w,int h,boolean[] safe){
        return p>=0&&p<safe.length&&p%w>0&&p%w<w-1&&p/w>0&&p/w<h-1&&safe[p];
    }
    private static int distance(int w,int a,int b){return Math.max(Math.abs(a%w-b%w),Math.abs(a/w-b/w));}
}
