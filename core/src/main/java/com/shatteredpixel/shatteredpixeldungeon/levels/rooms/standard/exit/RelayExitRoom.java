/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit;

import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.RelayLever;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.WaveState;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;

/** First-floor prototype; standard exit, not an optional special room. */
public class RelayExitRoom extends ExitRoom {
    @Override public int minWidth() { return 9; }
    @Override public int maxWidth() { return 11; }
    @Override public int minHeight() { return 9; }
    @Override public int maxHeight() { return 11; }
    @Override public int mobSpawnWeight() { return 0; }
    @Override public boolean canMerge(Level l, Room other, Point p, int terrain) { return false; }
    @Override public boolean canPlaceWater(Point p) { return false; }
    @Override public boolean canPlaceGrass(Point p) { return false; }
    @Override public boolean canPlaceTrap(Point p) { return false; }
    @Override public boolean canPlaceItem(Point p,Level l){return false;}

    @Override public void paint(Level level) {
        Painter.fill(level, this, Terrain.WALL);
        Painter.fill(level, this, 1, Terrain.EMPTY_SP);
        for (Room.Door door : connected.values()) door.set(Room.Door.Type.REGULAR);
        int cx = (left + right) / 2;
        int cy = (top + bottom) / 2;
        int exit = level.pointToCell(new Point(cx, bottom - 2));
        int relay = level.pointToCell(new Point(cx, cy));
        int a = level.pointToCell(new Point(left + 1, top + 1));
        int b = level.pointToCell(new Point(right - 1, top + 1));
        Painter.set(level, exit, Terrain.EXIT);
        Painter.set(level, relay, Terrain.PEDESTAL);
        Painter.set(level, a, Terrain.PEDESTAL);
        Painter.set(level, b, Terrain.PEDESTAL);
        Painter.set(level,level.pointToCell(new Point(left+1,bottom-1)),Terrain.PEDESTAL);
        Painter.set(level,level.pointToCell(new Point(right-1,bottom-1)),Terrain.PEDESTAL);
        level.transitions.add(new LevelTransition(level, exit, LevelTransition.Type.REGULAR_EXIT));
        level.abyssRelay = new WaveState();
        RelayLever lever = new RelayLever();
        lever.pos = relay;
        lever.configure(a, b);
        level.mobs.add(lever);
    }
}
