// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.Game;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

public final class PrisonWash extends Tilemap {
    private static final int COMBINED_FLOOR=4, SHADE=5, ARCADE=6, BOUNCE=7;
    private final int layer;
    private final Region region;
    private final RegionalRenderCache geometry;
    private int[] terrain;
    private int lastRevision=-1;
    private volatile boolean pending;
    private RegionalTiming timing;
    private final DirtyTileBounds dirtyBounds=new DirtyTileBounds();
    public void measureWith(RegionalTiming timing){this.timing=timing;}

    public static boolean preview() {
        return Game.version != null && Game.version.endsWith("-PRISON-INDEV");
    }

    public static boolean active() {
        return Dungeon.level != null && Region.at(Dungeon.depth, Dungeon.branch) != Region.NONE && (preview()
                || (Game.version != null && Game.version.endsWith("-ENCRE-INDEV")));
    }

    static boolean regionalWalls(){
        return active() && Region.at(Dungeon.depth,Dungeon.branch)!=Region.PRISON;
    }

    static boolean curvedBanks(){
        if(!active())return false;
        Region r=Region.at(Dungeon.depth,Dungeon.branch);
        return r==Region.SEWERS || r==Region.CAVES;
    }

    public static boolean paintedWater(){
        return active();
    }

    public static String waterArt(){
        switch(Region.at(Dungeon.depth,Dungeon.branch)){
            case PRISON: return "abyss/v4/prison-water.png";
            case CAVES: return "abyss/v4/caves-water.png";
            case CITY: return "abyss/v4/city-water.png";
            case HALLS: return "abyss/v4/halls-water.png";
            default: return "abyss/v4/sewers-water.png";
        }
    }

    // Game.switchScene destroys the old scene before calling the new create().
    // Retain the current atlas for same-region transitions and context reloads.
    public static void prepareRegion(){
        Region current=active()?Region.at(Dungeon.depth,Dungeon.branch):Region.NONE;
        RegionalReliefResidency.prune(current,TextureCache::remove);
        if(!(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.HallsBossLevel))
            TextureCache.remove(com.shatteredpixel.shatteredpixeldungeon.levels.HallsBossLevel.CenterPieceVisuals.ENCRE_HALL);
    }

    public static PrisonWash[] layers() {
        Region region=Region.at(Dungeon.depth,Dungeon.branch);
        if(region==Region.NONE)return new PrisonWash[0];
        PrisonWash bounce=new PrisonWash("abyss/v4/bounce.png",16,BOUNCE,null);
        PrisonWash shade=new PrisonWash("abyss/v4/room-shade.png",32,SHADE,null);
        RegionalRenderCache cache=new RegionalRenderCache(region);
        PrisonWash arcade=new PrisonWash("abyss/v4/arcade.png",64,ARCADE,cache);
        if(region==Region.PRISON){
            return new PrisonWash[]{
                new PrisonWash("abyss/v4/floor.jpg",64,PrisonLayout.LIGHT,null),
                new PrisonWash("abyss/v4/memory.jpg",64,PrisonLayout.MEMORY,null),
                new PrisonWash("abyss/v4/relief.png",128,PrisonLayout.GRILLE,cache),shade,arcade,bounce
            };
        }
        PrisonWash floor=new PrisonWash("abyss/v4/regions-floor.png",64,COMBINED_FLOOR,null);
        String art=RegionalReliefResidency.atlas(region);
        if(art==null)throw new IllegalStateException("Unknown art region "+region);
        return new PrisonWash[]{floor,shade,bounce,new PrisonWash(art,96,PrisonLayout.GRILLE,cache),arcade,
                new PrisonWash(art,96,PrisonLayout.SIDE,cache)};
    }

    private PrisonWash(String art,int patch,int layer,RegionalRenderCache geometry){
        super(art,new TextureFilm(art,patch,patch));
        this.layer=layer;this.geometry=geometry;
        region=Region.at(Dungeon.depth,Dungeon.branch);
        scale.set(DungeonTilemap.SIZE/(float)patch);
    }

    public void bind(int[] cells,int columns){
        terrain=cells;lastRevision=-1;
        super.map(new int[cells.length],columns);
        invalidateVisibility();
    }

    public boolean isSideWallLayer(){return layer==PrisonLayout.SIDE;}
    public void invalidateVisibility(){
        if(geometry!=null)geometry.invalidate();
        pending=true;
    }

    private void compose(){
        pending=false;
        long start=System.nanoTime();
        int status=-1,changed=0;
        boolean side=isSideWallLayer(),supportsOnly=false;
        if(geometry!=null){
            status=geometry.ensureFresh(terrain,mapWidth);
            boolean maskChanged=side && geometry.updateExclusions(DungeonWallsTilemap.skipCells);
            if(layer!=ARCADE && !maskChanged && lastRevision==geometry.revision()){
                supportsOnly=side && geometry.supportCount()>0;
                if(!supportsOnly){
                    if(timing!=null)timing.composition(System.nanoTime()-start,0,status);
                    return;
                }
            }
            lastRevision=geometry.revision();
        }
        boolean[] seen=Dungeon.level.visited,lit=Dungeon.level.heroFOV;
        dirtyBounds.begin(mapWidth);
        int count=supportsOnly?geometry.supportCount():size;
        for(int k=0;k<count;k++){
            int i=supportsOnly?geometry.supportCell(k):k;
            int next;
            if(layer==ARCADE){
                next=geometry.architecturalFrame(i,lit,seen,DungeonWallsTilemap.skipCells);
            }else if(geometry!=null){
                next=side?geometry.wallArt(i,lit):geometry.floorArt(i);
            }else if(layer==BOUNCE){
                next=region.bounce(terrain,mapWidth,i,lit);
            }else if(layer==SHADE){
                next=region.shade(terrain,mapWidth,i,lit);
            }else if(layer==COMBINED_FLOOR){
                next=region.floorFrame(i,mapWidth,terrain[i],lit[i],seen[i]);
            }else{
                next=PrisonLayout.frame(layer,terrain,mapWidth,i,lit[i],seen[i]);
            }
            if(data[i]!=next){
                data[i]=next;
                dirtyBounds.add(i);
                changed++;
            }
        }
        // Tilemap already coalesces every changed cell into a rectangle. Submit
        // only its opposite corners, preserving the exact same dirty area.
        if(changed>0){
            int first=dirtyBounds.first(),last=dirtyBounds.last();
            super.updateMapCell(first);
            if(first!=last)super.updateMapCell(last);
        }
        if(timing!=null)timing.composition(System.nanoTime()-start,changed,status);
    }

    @Override public void draw(){
        if(Dungeon.level==null||terrain!=Dungeon.level.map)return;
        if(pending)compose();
        super.draw();
    }
}
