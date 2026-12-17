// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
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
            if(region==Region.SEWERS)indexSewerArt();
        }
        indexGalleries();
        indexPavements();
        revision++;
        return true;
    }
    // A gallery joins two or three complete painted bays. The byte stores the
    // length and column. The original frames remain available for partial FOV.
    private byte[] galleries;
    private void indexGalleries(){
        if(galleries==null || galleries.length!=snapshot.length)galleries=new byte[snapshot.length];
        else Arrays.fill(galleries,(byte)0);
        for(int i=0;i+width<snapshot.length;i++){
            int first=bayWidth(i);
            if(first==0 || i%width+first>=width)continue;
            int second=bayWidth(i+first),n=first+second;
            if(second==0 || i%width+n>width)continue;
            if(n==4 && i%width+6<=width && bayWidth(i+4)==2
                    && PrisonLayout.floor(snapshot[i+width+5]))n=6;
            boolean dry=true;
            for(int j=0;j<n;j++)
                if(!PrisonLayout.wall(snapshot[i+j]) || !PrisonLayout.floor(snapshot[i+width+j]))dry=false;
            if(!dry)continue;
            for(int j=0;j<n;j++)galleries[i+j]=(byte)(n*8+j);
            // One focal point per uninterrupted facade.
            i+=n-1;
            while(i%width<width-1 && PrisonLayout.wall(snapshot[i+1])
                    && PrisonLayout.floor(snapshot[i+1+width]))i++;
        }
    }

    private int bayWidth(int i){
        if(!PrisonLayout.wall(snapshot[i]) || !PrisonLayout.floor(snapshot[i+width]))return 0;
        int part=bayPart(i);
        return part==0?3:part==3?2:0;
    }

    private int bayPart(int wall){
        int id=frames[wall];
        if(region==Region.PRISON){
            if(id>=118)id-=118;
            else if(id>=112)id-=112;
            else if(id>=11)id-=11;
        }else if(id>=6 && id<12)id-=6;
        return id;
    }

    // Stable decoration derived from the floor footprint. No random draws.
    // The central 3x3 must be dry and clear, with room for a border.
    private byte[] pavement;
    private void indexPavements(){
        if(pavement==null || pavement.length!=snapshot.length)pavement=new byte[snapshot.length];
        else Arrays.fill(pavement,(byte)0);
        int h=snapshot.length/width;
        for(int y=3;y<h-3;y++)for(int x=3;x<width-3;x++){
            int i=y*width+x;
            if(((x*13+y*7+width)%5)!=0)continue;
            boolean ok=true;
            for(int dy=-2;dy<=2 && ok;dy++)for(int dx=-2;dx<=2;dx++){
                if(Math.abs(dx)+Math.abs(dy)==4)continue;
                int t=snapshot[i+dy*width+dx];
                if(!PrisonLayout.floor(t)){ok=false;break;}
            }
            if(!ok)continue;
            for(int dy=-5;dy<=0 && ok;dy++)for(int dx=-5;dx<=5;dx++){
                if(y+dy>=0 && x+dx>=0 && x+dx<width && pavement[i+dy*width+dx]==5){ok=false;break;}
            }
            if(ok)for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++)
                pavement[i+dy*width+dx]=(byte)(5+3*dy+dx);
        }
    }

    private int gallery(int i,boolean[] lit,boolean[] seen,java.util.Set<Integer> skip){
        boolean foot=PrisonLayout.floor(snapshot[i]);
        int wall=foot?i-width:i;
        if(wall<0 || galleries[wall]==0)return -1;
        int n=galleries[wall]>>3,part=galleries[wall]&7;
        for(int j=wall-part;j<wall-part+n;j++){
            // Once explored, losing the far end of an arch must not redraw
            // the visible end. Unexplored cells still prohibit the large bay.
            if((!lit[j] && (seen==null || !seen[j])) ||
                    (!lit[j+width] && (seen==null || !seen[j+width])) || (!skip.isEmpty() &&
                    (skip.contains(j)||skip.contains(j+width))))return -1;
        }
        return 240+30*(region.splash-1)+(n==4?0:n==5?8:18)+(foot?n:0)+part;
    }

    // Both halves use the same composed bay, including the prison's four
    // disjoint frame ranges. Never infer a bay from a neighbouring hidden cell.
    int arcade(int i,boolean[] lit,java.util.Set<Integer> skip){
        if(!lit[i])return -1;
        boolean foot=PrisonLayout.floor(snapshot[i]);
        int wall=foot?i-width:i;
        if(wall<0 || wall+width>=snapshot.length || !lit[wall]
                || !PrisonLayout.wall(snapshot[wall]) || !PrisonLayout.floor(snapshot[wall+width])
                || !lit[wall+width] || skip.contains(wall) || skip.contains(wall+width))return -1;
        int id=bayPart(wall);
        if(id<0 || id>=6)return -1;
        return (region.splash-1)*12+(foot?6:0)+id;
    }

    private int flank(int i,boolean[] lit,java.util.Set<Integer> skip){
        if(!lit[i])return 0;
        int tile=snapshot[i];
        if(!PrisonLayout.wall(tile) && tile!=Terrain.WATER)return 0;
        if(!skip.isEmpty() && skip.contains(i))return 0;
        return tile==Terrain.WATER?2:1;
    }

    // One layer for the facade, its returns and the stone lip on dry banks.
    // Unknown neighbours never select a profile, even across a row boundary.
    int architecturalFrame(int i,boolean[] lit,java.util.Set<Integer> skip){
        return architecturalFrame(i,lit,null,skip);
    }
    int architecturalFrame(int i,boolean[] lit,boolean[] seen,java.util.Set<Integer> skip){
        if(!lit[i])return -1;
        int full=gallery(i,lit,seen,skip);
        if(full>=0)return full;
        int bay=arcade(i,lit,skip);
        if(!PrisonLayout.floor(snapshot[i]) ||
                (!skip.isEmpty() && skip.contains(i)))return bay;
        int x=i%width;
        int left=x==0?0:flank(i-1,lit,skip);
        int right=x+1==width?0:flank(i+1,lit,skip);
        int start=60+26*(region.splash-1);
        if(bay>=0){
            int mask=(left==1?1:0)+(right==1?2:0);
            return mask==0?bay:start+6*(mask-1)+bay%6;
        }
        int base=190+10*(region.splash-1);
        // Only a revealed door selects a threshold. Keep the door itself native.
        for(int dir=0;dir<4;dir++){
            if((dir==1 && x==width-1) || (dir==3 && x==0))continue;
            int j=i+(dir==0?-width:dir==1?1:dir==2?width:-1);
            if(j<0 || j>=snapshot.length || !lit[j] || !PrisonLayout.door(snapshot[j]))continue;
            if(skip.isEmpty() || !skip.contains(j))
                return base+dir+(snapshot[j]==Terrain.OPEN_DOOR?4:0);
        }
        int pair=left+3*right;
        if(pair!=0)return start+18+pair-1;
        if(i>=width && flank(i-width,lit,skip)==2)return base+8;
        if(i+width<snapshot.length && flank(i+width,lit,skip)==2)return base+9;
        return pavement[i]==0?-1:390+9*(region.splash-1)+pavement[i]-1;
    }

    int overlay(int i){return overlays[i];}
    int ground(int i){
        int id=frames[i];
        return region!=Region.PRISON && id>=129 && id<=135 ? -1 : id;
    }
    // Keep the topology IDs stable for vaults, bridges and map diagnostics.
    // The alternate two/three-cell recess occupies unused sewer slots only.
    int floorArt(int i){
        int id=ground(i);
        if(region!=Region.SEWERS || id<6 || id>10)return id;
        // Never count preceding modules: a hidden door could change a visible motif.
        // Equal-width neighbours alternate. Mixed widths already have different art.
        int n=id<=8?3:2, part=id-(n==3?6:9);
        int start=i%width-part;
        if(((start/n+i/width)&1)==0)return id;
        if(n==2)return 12+part;
        return part==2?112:14+part;
    }

    // Only these cells can change with visibility. The list survives ordinary moves.
    private int[] supports;
    private int supportCount;
    int supportCount(){return supportCount;}
    int supportCell(int n){return supports[n];}
    private void indexSewerArt(){
        supportCount=0;
        for(int i=0;i<frames.length;i++){
            if(overlays[i]>=0 || support(i,null)<0)continue;
            if(supports==null)supports=new int[16];
            if(supportCount==supports.length)supports=Arrays.copyOf(supports,2*supportCount);
            supports[supportCount++]=i;
        }
    }

    // Null visibility is used only while indexing, independent of custom wall masks.
    private boolean available(int i,boolean[] lit){
        return lit==null || lit[i]&&!excluded(i);
    }
    private boolean doorway(int neighbor,boolean[] lit){
        if(!available(neighbor,lit))return false;
        int below=neighbor+width;
        return PrisonLayout.door(snapshot[neighbor])
                || PrisonLayout.wall(snapshot[neighbor]) && below<snapshot.length
                && PrisonLayout.door(snapshot[below]) && available(below,lit);
    }
    private int support(int i,boolean[] lit){
        if(frames[i]>=0 && frames[i]<12){
            int x=i%width;
            if(x>0 && doorway(i-1,lit))return 128;
            if(x+1<width && doorway(i+1,lit))return 159;
        }else if(snapshot[i]==Terrain.WATER && i>=width && available(i-width,lit)){
            int above=frames[i-width];
            if(above==0 || above==3)return 167;
            if(above==2 || above==4)return 183;
        }
        return -1;
    }
    int wallArt(int i,boolean[] lit){
        if(overlays[i]>=0)return excluded(i)?-1:overlays[i];
        if(region!=Region.SEWERS || !lit[i] || excluded(i))return -1;
        return support(i,lit);
    }
    int revision(){return revision;}
    int[] frames(){return frames;}
}
