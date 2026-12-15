// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.Arrays;

/** Per-scene immutable snapshot of art topology; neither FOV nor movement changes it. */
final class RegionalRenderCache {
    private final Region region;
    private int[] source, snapshot, frames;
    private int width, revision;
    RegionalRenderCache(Region region){this.region=region;}
    boolean refresh(int[] map,int w){
        if(source==map&&width==w&&Arrays.equals(snapshot,map))return false;
        source=map;width=w;
        if(snapshot==null||snapshot.length!=map.length){
            snapshot=new int[map.length];frames=new int[map.length];
        }
        System.arraycopy(map,0,snapshot,0,map.length);
        if(region==Region.PRISON)PrisonLayout.decorate(snapshot,w,frames);
        else PrisonLayout.regionalRelief(snapshot,w,frames,region==Region.CAVES);
        revision++;
        return true;
    }
    int revision(){return revision;}
    int[] frames(){return frames;}
}
