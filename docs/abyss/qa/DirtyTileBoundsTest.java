// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import java.util.Random;
public final class DirtyTileBoundsTest {
    private static int checks;
    static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
    public static void main(String[] args)throws Exception{
        Class<?> type;try{type=Class.forName("com.shatteredpixel.shatteredpixeldungeon.tiles.DirtyTileBounds");}catch(ClassNotFoundException e){throw new AssertionError("missing batched dirty bounds",e);}
        var ctor=type.getDeclaredConstructor();var begin=type.getDeclaredMethod("begin",int.class);var add=type.getDeclaredMethod("add",int.class);var first=type.getDeclaredMethod("first");var last=type.getDeclaredMethod("last");Object b=ctor.newInstance();
        Random rng=new Random(429);
        for(int w=1;w<=64;w++)for(int h=1;h<=32;h++)for(int sample=0;sample<12;sample++){
            begin.invoke(b,w);require((Integer)first.invoke(b)==-1&&(Integer)last.invoke(b)==-1,"empty rectangle");
            int n=sample==0?0:sample==1?1:rng.nextInt(w*h+1);
            boolean[] changed=new boolean[w*h];
            for(int i=0;i<n;i++){int cell=rng.nextInt(w*h);changed[cell]=true;add.invoke(b,cell);}
            int left=w,right=-1,top=h,bottom=-1;
            for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(changed[y*w+x]){left=Math.min(left,x);right=Math.max(right,x);top=Math.min(top,y);bottom=Math.max(bottom,y);}
            require((Integer)first.invoke(b)==(right<0?-1:top*w+left),"wrong first corner");
            require((Integer)last.invoke(b)==(right<0?-1:bottom*w+right),"wrong last corner");
        }
        begin.invoke(b,10);add.invoke(b,19);add.invoke(b,20);
        require((Integer)first.invoke(b)==10&&(Integer)last.invoke(b)==29,"row crossing collapsed rectangle");
        System.out.println("OK "+checks+" dirty rectangle assertions");
    }
}
