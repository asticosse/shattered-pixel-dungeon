// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.abyss;
public final class V4VisualStateTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args)throws Exception{
        Class<?> c=Class.forName("com.shatteredpixel.shatteredpixeldungeon.abyss.V4VisualState");
        var refuge=c.getMethod("refugeFrame",int[].class);
        var equipment=c.getMethod("equipmentCell",int.class,int.class,int.class,int.class);
        for(int a=0;a<3;a++)for(int b=0;b<3;b++)for(int d=0;d<3;d++){
            int[] p={a,b,d};int expected=(a>0?1:0)|(b>0?2:0)|(d>0?4:0);
            require((int)refuge.invoke(null,(Object)p)==expected,"wrong refuge state");
            require(java.util.Arrays.equals(p,new int[]{a,b,d}),"profile mutated");
        }
        for(int id=-1;id<=512;id++){
            int expected=id>=224&&id<236?id-224:id>=176&&id<187?id-176+12:id>=256&&id<260?id-256+23:-1;
            require((int)equipment.invoke(null,id,224,176,256)==expected,"wrong item mapping "+id);
        }
        System.out.println("OK "+checks+" visual state assertions");
    }
}
