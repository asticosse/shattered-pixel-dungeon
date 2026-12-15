// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.Arrays;

/** Per-scene immutable snapshot of art topology; neither FOV nor movement changes it. */
final class RegionalRenderCache {
    private final Region region;
    private int[] source, snapshot, frames, overlays;
    private int width, revision;
    RegionalRenderCache(Region region){this.region=region;}
    // A custom wall can be added or removed without changing the terrain array.
    private java.util.HashSet<Integer> exclusions;
    boolean updateExclusions(java.util.Set<Integer> skip){
        if(skip.isEmpty() && (exclusions==null || exclusions.isEmpty()))return false;
        if(exclusions==null)exclusions=new java.util.HashSet<>();
        if(exclusions.equals(skip))return false;
        exclusions.clear();
        exclusions.addAll(skip);
        return true;
    }
    boolean excluded(int i){return exclusions!=null && !exclusions.isEmpty() && exclusions.contains(i);}

    private volatile boolean dirty=true;
    void invalidate(){dirty=true;}

    // Both layers consume one shared snapshot on the render thread.
    int ensureFresh(int[] map,int w){
        if(!dirty && source==map && width==w)return -1;
        dirty=false;
        return refresh(map,w)?1:0;
    }

    boolean refresh(int[] map,int w){
        if(source==map&&width==w){
            if(Arrays.equals(snapshot,map))return false;
            boolean same=true;
            for(int i=0;i<map.length;i++)if(!PrisonLayout.sameReliefTerrain(snapshot[i],map[i])){
                same=false;
                break;
            }
            if(same){
                // Keep the exact terrain snapshot current without rebuilding either relief layer.
                System.arraycopy(map,0,snapshot,0,map.length);
                return false;
            }
        }
        source=map;width=w;
        if(snapshot==null||snapshot.length!=map.length){
            snapshot=new int[map.length];frames=new int[map.length];
            if(region!=Region.PRISON)overlays=new int[map.length];
        }
        System.arraycopy(map,0,snapshot,0,map.length);
        if(region==Region.PRISON)PrisonLayout.decorate(snapshot,w,frames);
        else {
            boolean compact=region==Region.CITY || region==Region.HALLS;
            if(compact) PrisonLayout.regionalRelief(snapshot,w,frames);
            else PrisonLayout.regionalRelief(snapshot,w,frames,region==Region.CAVES);
            // Compose on the native topology before translating compact atlas IDs.
            for(int i=0;i<frames.length;i++)overlays[i]=PrisonLayout.overlay(snapshot,w,i,frames[i]);
            PrisonLayout.composeVaults(snapshot,w,frames,overlays);
            for(int i=0;i<frames.length;i++){
                int top=overlays[i];
                if(compact){
                    // Preserve dry rims in the compact atlas; water and native landmarks stay native.
                    int f=frames[i];
                    if(f>=33 && f<=47)frames[i]=f+7;
                    else if(f>=80 && f<=110)frames[i]=f-25;
                    else if(f>=113 && f<=127)frames[i]=f-9;
                    else if(f>=12)frames[i]=-1;
                    if(top==16)top=120;
                    else if(top==32)top=121;
                    else if(top==79)top=122;
                    else if(top==111)top=123;
                    else if(top>=160&&top<=166)top=124+top-160;
                    else if(top>=140)top-=121;
                    else if(top>=129)top-=117;
                }
                overlays[i]=top;
            }
            PrisonLayout.composeSideRuns(overlays,w,compact);
        }
        revision++;
        return true;
    }
    int overlay(int i){return overlays[i];}
    int ground(int i){
        int id=frames[i];
        return region!=Region.PRISON && id>=129 && id<=135 ? -1 : id;
    }
    int revision(){return revision;}
    int[] frames(){return frames;}
}
