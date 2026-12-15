// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

public final class PrisonWash extends Tilemap {
    private static final int COMBINED_FLOOR=4;
    private final int layer;
    private final Region region;
    private final RegionalRenderCache geometry;
    private int[] terrain;
    private int lastRevision=-1;
    private volatile boolean pending;

    public static boolean preview() {
        return Game.version != null && Game.version.endsWith("-PRISON-INDEV");
    }

    public static boolean active() {
        return Dungeon.level != null && Region.at(Dungeon.depth, Dungeon.branch) != Region.NONE && (preview()
                || (Game.version != null && Game.version.endsWith("-ENCRE-INDEV")));
    }

    public static boolean paintedWater(){
        return active() && Region.at(Dungeon.depth,Dungeon.branch)==Region.SEWERS;
    }

    public static PrisonWash[] layers() {
        Region region=Region.at(Dungeon.depth,Dungeon.branch);
        if(region==Region.NONE)return new PrisonWash[0];
        if(region==Region.PRISON){
            RegionalRenderCache cache=new RegionalRenderCache(region);
            return new PrisonWash[]{
                new PrisonWash("abyss/v4/floor.jpg",64,PrisonLayout.LIGHT,null),
                new PrisonWash("abyss/v4/memory.jpg",64,PrisonLayout.MEMORY,null),
                new PrisonWash("abyss/v4/relief.png",128,PrisonLayout.GRILLE,cache)
            };
        }
        PrisonWash floor=new PrisonWash("abyss/v4/regions-floor.png",64,COMBINED_FLOOR,null);
        if(region==Region.SEWERS||region==Region.CAVES){
            String art="abyss/v4/"+(region==Region.SEWERS?"sewers-relief":"caves-relief")+".png";
            RegionalRenderCache cache=new RegionalRenderCache(region);
            return new PrisonWash[]{floor,new PrisonWash(art,96,PrisonLayout.GRILLE,cache),
                new PrisonWash(art,96,PrisonLayout.SIDE,cache)};
        }
        return new PrisonWash[]{floor};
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
        pending=true;
    }

    public boolean isSideWallLayer(){return layer==PrisonLayout.SIDE;}
    public void invalidateVisibility(){pending=true;}

    @Override public void draw(){
        if(Dungeon.level==null||terrain!=Dungeon.level.map)return;
        if(pending){
            pending=false;
            int[] frames=null;
            if(geometry!=null){
                geometry.refresh(terrain,mapWidth);
                if(lastRevision==geometry.revision()){super.draw();return;}
                lastRevision=geometry.revision();
                frames=geometry.frames();
            }
            boolean[] seen=Dungeon.level.visited,lit=Dungeon.level.heroFOV;
            for(int i=0;i<size;i++){
                int next;
                if(frames!=null){
                    next=frames[i];
                    if(region!=Region.PRISON){
                        boolean side=next>=129&&next<=135;
                        if(side!=isSideWallLayer())next=-1;
                    }
                } else if(layer==COMBINED_FLOOR){
                    next=region.floorFrame(i,mapWidth,terrain[i],lit[i],seen[i]);
                } else {
                    next=PrisonLayout.frame(layer,terrain,mapWidth,i,lit[i],seen[i]);
                }
                if(data[i]!=next){data[i]=next;super.updateMapCell(i);}
            }
        }
        super.draw();
    }
}
