/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.encounters;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.RelayLever;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.AbyssEncounterRoom;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
public final class EncounterTestAccess {
 private EncounterTestAccess(){}
 public static boolean enter(){
  if(Dungeon.hero==null||!Dungeon.hero.isAlive()||!Dungeon.hero.ready||Dungeon.hero.visibleEnemies()>0||Dungeon.daily||Dungeon.dailyReplay||Dungeon.branch!=0||!(Dungeon.level instanceof RegularLevel))return false;
  RegularLevel l=(RegularLevel)Dungeon.level;
  if(l.locked)return false;
  if(l.abyssRelay!=null)return RelayLever.technicalAccess();
  for(Room r:l.rooms())if(r instanceof AbyssEncounterRoom){
   AbyssEncounterRoom room=(AbyssEncounterRoom)r;
   Room.Door door=room.entrance();
   if(door==null)return false;
   int c=l.pointToCell(room.pointInside(door,1));
   if(!l.insideMap(c)||!l.passable[c]||l.solid[c]||l.pit[c]||l.avoid[c]||l.traps.get(c)!=null||Actor.findChar(c)!=null)return false;
   Dungeon.hero.interrupt();ScrollOfTeleportation.appear(Dungeon.hero,c);
   Dungeon.observe();GameScene.updateFog();GLog.i("Accès technique : entrée de la salle Abysses.");return Dungeon.hero.pos==c;
  }
  return false;
 }
}
