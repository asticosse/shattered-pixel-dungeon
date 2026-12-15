// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.ui;

/** Safe-area coordinates for eight native commands, title artwork and footer. */
public final class V4TitleLayout {
    private final int[][] boxes=new int[10][4];
    private void box(int i,int x,int y,int w,int h){boxes[i]=new int[]{x,y,w,h};}
    public int[] rect(int i){return boxes[i].clone();}
    public static V4TitleLayout fit(int w,int h,boolean landscape){
        if(w<(landscape?210:108)||h<(landscape?130:172))return null;
        V4TitleLayout l=new V4TitleLayout();
        int gap=3,play=24,camp=20,small=18,footer=18,area=play+camp+3*small+4*gap;
        int panel=landscape?Math.min(190,(w-12)/2):Math.min(176,w-8);
        int left=landscape?w-panel-4:(w-panel)/2;
        int y=landscape?Math.max(1,(h-footer-area)/2):h-footer-area-4;
        if(!landscape&&y<32)return null;
        l.box(0,left,y,panel,play);y+=play+gap;
        l.box(1,left,y,panel,camp);y+=camp+gap;
        int half=(panel-gap)/2;
        for(int i=2;i<8;i+=2){l.box(i,left,y,half,small);l.box(i+1,left+half+gap,y,panel-half-gap,small);y+=small+gap;}
        if(landscape)l.box(8,4,4,left-8,h-footer-8);
        else l.box(8,4,2,w-8,l.boxes[0][1]-6);
        l.box(9,4,h-footer,w-8,footer);
        return l;
    }
}
