// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.abyss;

/** Pure presentation mapping: never changes a profile or reveals item identification. */
public final class V4VisualState {
    private V4VisualState(){}
    public static int refugeFrame(int[] levels){
        if(levels==null||levels.length!=3)throw new IllegalArgumentException("refuge levels");
        int frame=0;for(int i=0;i<levels.length;i++){
            if(levels[i]<0||levels[i]>2)throw new IllegalArgumentException("refuge level");
            if(levels[i]>0)frame|=1<<i;
        }return frame;
    }
    public static int refugeUpgradeMask(int[] levels){
        refugeFrame(levels); // Same validation contract as the base scene.
        int mask=0;for(int i=0;i<levels.length;i++)if(levels[i]==2)mask|=1<<i;
        return mask;
    }
    public static int equipmentCell(int image,int rings,int armor,int boots){
        if(image>=rings&&image<rings+12)return image-rings;
        if(image>=armor&&image<armor+11)return image-armor+12;
        if(image>=boots&&image<boots+4)return image-boots+23;
        return -1;
    }
}
