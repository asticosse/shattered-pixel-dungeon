/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.RelayLever;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ArenaLayout;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.WaveState;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;

/** Optional defense branch, never an exit. */
public class RelayDefenseRoom extends SpecialRoom {
    @Override public int minWidth() { return 9; }
    @Override public int maxWidth() { return 13; }
    @Override public int minHeight() { return 9; }
    @Override public int maxHeight() { return 13; }
    @Override public int maxConnections(int direction) { return 1; }
    @Override public boolean canPlaceCharacter(Point p, Level l) { return false; }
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
        Room.Door door=entrance();
        Point entry=pointInside(door,1);
        ArenaLayout layout=ArenaLayout.generate(width()-2,height()-2,entry.x-left-1,entry.y-top-1,Random.Long());
        for(int y=0;y<layout.height;y++)for(int x=0;x<layout.width;x++){
            int terrain;
            switch(layout.tile(x,y)){
                case WALL:terrain=Terrain.WALL;break;
                case PROP:terrain=Terrain.REGION_DECO;break;
                case GRASS:terrain=Terrain.GRASS;break;
                case WATER:terrain=Terrain.WATER;break;
                case ALTAR:terrain=Terrain.PEDESTAL;break;
                default:terrain=Terrain.EMPTY_SP;
            }
            Painter.set(level,level.pointToCell(new Point(left+1+x,top+1+y)),terrain);
        }
        int rewardAnchor = level.pointToCell(new Point(cx, bottom - 2));
        int relay = level.pointToCell(new Point(left+1+layout.altarX,top+1+layout.altarY));
        int a = level.pointToCell(new Point(left + 1, top + 1));
        int b = level.pointToCell(new Point(right - 1, top + 1));
        Painter.set(level, rewardAnchor, Terrain.EMPTY_SP);
        Painter.set(level, relay, Terrain.PEDESTAL);
        Painter.set(level, a, Terrain.PEDESTAL);
        Painter.set(level, b, Terrain.PEDESTAL);
        Painter.set(level,level.pointToCell(new Point(left+1,bottom-1)),Terrain.PEDESTAL);
        Painter.set(level,level.pointToCell(new Point(right-1,bottom-1)),Terrain.PEDESTAL);
        level.abyssRelay = WaveState.arena();
        RelayLever lever = new RelayLever();
        lever.pos = relay;
        lever.configure(a,b,rewardAnchor);
        int outsideX=door.x+(door.x==left?-1:door.x==right?1:0);
        int outsideY=door.y+(door.y==top?-1:door.y==bottom?1:0);
        lever.configureArena(level.pointToCell(door),level.pointToCell(new Point(outsideX,outsideY)));
        level.mobs.add(lever);
    }
}
