// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.ui;

/** Logical inventory coordinates, independent of resolution and item identity. */
public final class V4BagLayout {
    public static final int EQUIPMENT_HEADER_Y=14, HEADER=9, GAP=1;
    public final int slotWidth,slotHeight,cargoColumns,width,height,cargoHeaderY,count;
    private V4BagLayout(int w,int h,int cols,int count){
        this.count=count;cargoColumns=cols;slotWidth=w;slotHeight=h;
        width=cols*w+(cols-1)*GAP;
        cargoHeaderY=EQUIPMENT_HEADER_Y+HEADER+h+2;
        int rows=(count-5+cols-1)/cols;
        height=cargoHeaderY+HEADER+rows*h+Math.max(0,rows-1)*GAP;
    }
    public static V4BagLayout fit(int maxWidth,int maxHeight,boolean landscape,int count){
        if(count<5)throw new IllegalArgumentException("equipment slots missing");
        int cols=landscape&&maxWidth>=209?10:5;
        int rows=(count-5+cols-1)/cols;
        int w=Math.min(28,(maxWidth-(cols-1)*GAP)/cols);
        int h=Math.min(28,(maxHeight-EQUIPMENT_HEADER_Y-2*HEADER-2-Math.max(0,rows-1)*GAP)/(rows+1));
        // Extremely small viewports fall back to the existing native inventory layout.
        if(w<16||h<16)return null;
        return new V4BagLayout(w,h,cols,count);
    }
    public int x(int i){
        if(i<0||i>=count)throw new IndexOutOfBoundsException();
        return (i<5?i:(i-5)%cargoColumns)*(slotWidth+GAP);
    }
    public int y(int i){
        if(i<0||i>=count)throw new IndexOutOfBoundsException();
        return i<5?EQUIPMENT_HEADER_Y+HEADER:cargoHeaderY+HEADER+(i-5)/cargoColumns*(slotHeight+GAP);
    }
}
