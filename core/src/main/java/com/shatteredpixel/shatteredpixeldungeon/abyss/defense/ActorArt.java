/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
public final class ActorArt {
    public static final String ATLAS="sprites/abyss_actors.png";
    public static final String CHEST_CHAMPION_ATLAS="sprites/abyss_chest_champion.png";
    public static final int SIZE=48, PYLON=7;
    private ActorArt(){}
    public static int frame(int row,int pose){
        if(row<0||row>=8||pose<0||pose>=8)throw new IllegalArgumentException("invalid actor frame");
        return row*8+pose;
    }
    public static int pylonPose(int hp){return hp<=0?2:hp<=15?1:0;}
}
