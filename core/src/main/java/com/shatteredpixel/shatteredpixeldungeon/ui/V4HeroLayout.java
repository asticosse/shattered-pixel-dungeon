// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.ui;
/** Two rows of seven class buttons within the portrait safe area. */
public final class V4HeroLayout {
    private final int width,side;
    public final int top;
    private V4HeroLayout(int width,int height,int side){this.width=width;this.side=side;top=height-2*side-6;}
    public static V4HeroLayout fit(int w,int h,int count){
        if(w<110||h<180||count!=7)return null;
        int side=Math.min(32,Math.min((w-10)/4,(h-106)/2));
        return side<24?null:new V4HeroLayout(w,h,side);
    }
    public int[] rect(int i){
        if(i<0||i>=7)throw new IndexOutOfBoundsException();
        int row=i<4?0:1,cols=row==0?4:3,j=row==0?i:i-4;
        return new int[]{(width-cols*side-(cols-1)*2)/2+j*(side+2),top+row*(side+2),side,side};
    }
}
