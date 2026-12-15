// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

public final class PrisonWash extends Tilemap {
    private final int layer;
    private final Region region;
    private int[] terrain, relief;
    private volatile boolean pending;

    public static boolean preview() {
        return Game.version != null && Game.version.endsWith("-PRISON-INDEV");
    }

    public static boolean active() {
        return Dungeon.level != null && Region.at(Dungeon.depth, Dungeon.branch) != Region.NONE && (preview()
                || (Game.version != null && Game.version.endsWith("-ENCRE-INDEV")));
    }

    public static PrisonWash[] layers() {
        Region region = Region.at(Dungeon.depth, Dungeon.branch);
        if (region == Region.NONE) return new PrisonWash[0];
        if (region != Region.PRISON) {
            PrisonWash light = new PrisonWash("abyss/v4/regions-seamless.png", 64, PrisonLayout.LIGHT);
            PrisonWash memory = new PrisonWash("abyss/v4/regions-memory.png", 64, PrisonLayout.MEMORY);
            if (region == Region.SEWERS || region == Region.CAVES) {
                String art = region == Region.SEWERS ? "sewers-relief" : "caves-relief";
                return new PrisonWash[]{light, memory,
                    new PrisonWash("abyss/v4/" + art + ".png", 96, PrisonLayout.GRILLE),
                    new PrisonWash("abyss/v4/" + art + ".png", 96, PrisonLayout.SIDE)};
            }
            return new PrisonWash[]{light, memory};
        }
        return new PrisonWash[]{
            new PrisonWash("abyss/v4/floor.jpg", 64, PrisonLayout.LIGHT),
            new PrisonWash("abyss/v4/memory.jpg", 64, PrisonLayout.MEMORY),
            new PrisonWash("abyss/v4/relief.png", 128, PrisonLayout.GRILLE)
        };
    }

    private PrisonWash(String art, int patch, int layer) {
        super(art, new TextureFilm(art, patch, patch));
        this.layer = layer;
        region = Region.at(Dungeon.depth, Dungeon.branch);
        scale.set(DungeonTilemap.SIZE / (float) patch);
    }

    public void bind(int[] cells, int columns) {
        terrain = cells;
        if (layer == PrisonLayout.GRILLE) relief = new int[cells.length];
        super.map(new int[cells.length], columns);
        pending = true;
    }

    public boolean isSideWallLayer() { return layer == PrisonLayout.SIDE; }

    public void invalidateVisibility() { pending = true; }

    @Override public void draw() {
        if (Dungeon.level == null || terrain != Dungeon.level.map) return;
        if (pending) {
            pending = false;
            boolean[] seen = Dungeon.level.visited, lit = Dungeon.level.heroFOV;
            if (relief != null) {
                if (region == Region.PRISON) PrisonLayout.decorate(terrain, mapWidth, relief);
                else PrisonLayout.regionalRelief(terrain, mapWidth, relief, region == Region.CAVES);
            }
            for (int i = 0; i < size; i++) {
                int next;
                if (isSideWallLayer()) {
                    next=PrisonLayout.sideWallFrame(terrain,mapWidth,i);
                } else if (relief != null) {
                    next=relief[i];
                    if(region!=Region.PRISON && next>=129)next=-1;
                } else {
                    next=PrisonLayout.frame(layer,terrain,mapWidth,i,lit[i],seen[i]);
                    if(next>=0 && region!=Region.PRISON)next=region.patch(i,mapWidth,terrain[i]);
                }
                if (data[i] != next) {
                    data[i] = next;
                    super.updateMapCell(i);
                }
            }
        }
        super.draw();
    }
}
