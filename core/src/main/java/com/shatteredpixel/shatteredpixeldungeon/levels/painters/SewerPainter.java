/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.levels.painters;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SewerPipeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RingRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.WaterBridgeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RegionDecoPatchRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class SewerPainter extends RegularPainter {
	
	@Override
	protected void decorate(Level level, ArrayList<Room> rooms) {
		
		int[] map = level.map;
		int w = level.width();
		int l = level.length();
		
		for (int i=0; i < w; i++) {
			if (map[i] == Terrain.WALL &&
					map[i + w] == Terrain.WATER &&
					Random.Int( 4 ) == 0) {
				
				map[i] = Terrain.WALL_DECO;
			}
		}
		
		for (int i=w; i < l - w; i++) {
			if (map[i] == Terrain.WALL &&
					map[i - w] == Terrain.WALL &&
					map[i + w] == Terrain.WATER &&
					Random.Int( 2 ) == 0) {
				
				map[i] = Terrain.WALL_DECO;
			}
		}
		
		for (int i=w + 1; i < l - w - 1; i++) {
			if (map[i] == Terrain.EMPTY) {
				
				int count =
						(map[i + 1] == Terrain.WALL ? 1 : 0) +
								(map[i - 1] == Terrain.WALL ? 1 : 0) +
								(map[i + w] == Terrain.WALL ? 1 : 0) +
								(map[i - w] == Terrain.WALL ? 1 : 0);
				
				if (Random.Int( 16 ) < count * count) {
					map[i] = Terrain.EMPTY_DECO;
				}
			}
		}
    }

    // Work on actual door positions before water, grass and traps fragment the floor.
    @Override
    protected void paintDoors(Level level,ArrayList<Room> rooms){
        super.paintDoors(level,rooms);
        if(level.getClass()==SewerLevel.class && Dungeon.branch==0 && Dungeon.depth>=1
                && Dungeon.depth<=4 && !Dungeon.daily && !Dungeon.dailyReplay)
            ((SewerLevel)level).organicCorners=softenCorners(level,rooms);
	}

    // Exact room classes: exclude entrances, exits, puzzles, arenas and quest rooms.
    private int softenCorners(Level level,ArrayList<Room> rooms){
        int changed=0,w=level.width();
        ((SewerLevel)level).organicWideCorners=0;
        ((SewerLevel)level).organicButtresses=0;
        for(Room room:rooms){
            Class<?> type=room.getClass();
            if(type!=SewerPipeRoom.class&&type!=RingRoom.class&&type!=WaterBridgeRoom.class&&type!=RegionDecoPatchRoom.class)continue;
            if(room.width()<6||room.height()<6)continue;
            if(room.width()>=8 && room.height()>=8)projectWall(level,room);
            int first=(int)((Dungeon.seed+31L*room.left+17L*room.top)&1);
            int budget=Math.min(room.width(),room.height())>=8?3:2;
            int accepted=0;
            for(int n=0;n<4 && accepted<budget;n++){
                int corner=(first+(n%2)*2+n/2)%4;
                int dx=(corner==0||corner==3)?-1:1,dy=corner<2?-1:1;
                int x=dx<0?room.left+1:room.right-1,y=dy<0?room.top+1:room.bottom-1;
                int i=y*w+x;
                if(!OrganicSewerShape.canChamfer(level.map,w,i,dx,dy))continue;
                if(occupied(level,i))continue;
                // Larger corners stay within the same room and leave a connected
                // six-cell floor. Never replace doors, special terrain or actors.
                int a=i-dx,b=i-dy*w;
                if(room.width()>=7&&room.height()>=7&&OrganicSewerShape.canRound(level.map,w,i,dx,dy)
                        &&!occupied(level,a)&&!occupied(level,b)){
                    level.map[a]=level.map[b]=Terrain.WALL;
                    ((SewerLevel)level).organicWideCorners++;
                }
                level.map[i]=Terrain.WALL;
                changed++;
                accepted++;
            }
        }
        return changed;
    }

    // One off-centre buttress per broad room at most. No game RNG consumed.
    private void projectWall(Level level,Room room){
        int w=level.width();
        long key=Dungeon.seed+13L*room.left+37L*room.top+17L*Dungeon.depth;
        for(int k=0;k<4;k++){
            int side=(int)(key+k)&3;
            boolean horizontal=(side&1)==0;
            int length=(horizontal?room.width():room.height())-2;
            int offset=3+(int)Math.floorMod(key/4+side,(long)length-4);
            int x=horizontal?room.left+offset:(side==1?room.right-1:room.left+1);
            int y=horizontal?(side==0?room.top+1:room.bottom-1):room.top+offset;
            int i=y*w+x,span=horizontal?1:w;
            int inward=side==0?w:side==1?-1:side==2?-w:1;
            if(!OrganicSewerShape.canProject(level.map,w,i,inward))continue;
            if(occupied(level,i-span)||occupied(level,i)||occupied(level,i+span))continue;
            ((SewerLevel)level).organicButtresses++;
            level.map[i-span]=level.map[i]=level.map[i+span]=Terrain.WALL;
            return;
        }
    }

    private boolean occupied(Level level,int i){
        return level.heaps.get(i)!=null||level.traps.get(i)!=null||level.plants.get(i)!=null||level.findMob(i)!=null;
    }
}
