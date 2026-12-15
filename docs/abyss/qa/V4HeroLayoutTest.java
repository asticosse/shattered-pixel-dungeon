// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.ui;
public final class V4HeroLayoutTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args)throws Exception{
        Class<?> c;try{c=Class.forName("com.shatteredpixel.shatteredpixeldungeon.ui.V4HeroLayout");}catch(ClassNotFoundException e){throw new AssertionError("missing portrait hero grid");}
        var fit=c.getMethod("fit",int.class,int.class,int.class);var rect=c.getMethod("rect",int.class);var top=c.getField("top");
        for(int w=110;w<=320;w+=3)for(int h=180;h<=640;h+=11){
            Object a=fit.invoke(null,w,h,7);require(a!=null,"ordinary viewport rejected");int[][] boxes=new int[7][];
            for(int i=0;i<7;i++){
                int[] p=boxes[i]=(int[])rect.invoke(a,i);require(p[0]>=0&&p[1]>=top.getInt(a)&&p[0]+p[2]<=w&&p[1]+p[3]<=h,"outside safe area");
                require(p[2]>=24&&p[3]>=24,"small tap target");
                for(int j=0;j<i;j++){int[] q=boxes[j];require(p[0]+p[2]<=q[0]||q[0]+q[2]<=p[0]||p[1]+p[3]<=q[1]||q[1]+q[3]<=p[1],"overlap");}
            }
            require(boxes[0][1]==boxes[3][1]&&boxes[4][1]==boxes[6][1]&&boxes[4][1]>boxes[0][1],"wrong 4+3 grouping");
            require(top.getInt(a)>=100,"no room for portrait and start");
        }
        require(fit.invoke(null,90,180,7)==null,"tiny viewport must fall back");require(fit.invoke(null,110,180,8)==null,"unexpected class count");
        System.out.println("OK "+checks+" hero grid assertions");
    }
}
