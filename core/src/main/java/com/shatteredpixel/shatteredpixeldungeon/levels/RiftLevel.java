/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.abyss.events.ChestElite;
import com.shatteredpixel.shatteredpixeldungeon.abyss.events.RareEvents;
import com.shatteredpixel.shatteredpixeldungeon.abyss.events.RiftRules;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;

/** Saved branch 2, one optional pocket room per ordinary floor. No ordinary loot or respawns. */
public class RiftLevel extends Level {
 private int returnPos=-1;
 private boolean guardian,guardianCreated,treasureCreated;
 {color1=0x323944;color2=0x849ca6;}
 public static boolean canEnter(Hero h){
  return h!=null&&h==Dungeon.hero&&h.isAlive()&&h.ready&&RareEvents.eligible(h)&&h.visibleEnemies()==0
   &&RiftRules.canEnter(Dungeon.depth,Dungeon.branch,Dungeon.levelHasBeenGenerated(Dungeon.depth,RiftRules.BRANCH))
   &&Dungeon.interfloorTeleportAllowed()&&Dungeon.level.passable[h.pos]&&!Dungeon.level.pit[h.pos]&&!Dungeon.level.avoid[h.pos];
 }
 public static boolean enter(Hero h){
  if(!canEnter(h))return false;
  h.interrupt();beforeTransition();
  InterlevelScene.returnDepth=Dungeon.depth;
  InterlevelScene.returnBranch=RiftRules.BRANCH;
  InterlevelScene.returnPos=-1;
  InterlevelScene.curTransition=null;
  InterlevelScene.mode=InterlevelScene.Mode.RETURN;
  Game.switchScene(InterlevelScene.class);return true;
 }
 @Override public String tilesTex(){return Assets.Environment.TILES_CAVES_CRYSTAL;}
 @Override public String waterTex(){return Assets.Environment.WATER_CAVES;}
 @Override public void playLevelMusic(){Music.INSTANCE.play(Assets.Music.CAVES_TENSE,true);}
 @Override protected boolean build(){
  returnPos=Dungeon.hero==null?-1:Dungeon.hero.pos;
  setSize(RiftRules.SIZE,RiftRules.SIZE);
  RiftRules.Layout layout=RiftRules.layout(Dungeon.seedCurDepth());
  guardian=layout.guardian;guardianCreated=false;treasureCreated=false;
  int[] tiles=layout.tiles();
  for(int c=0;c<map.length;c++)switch(tiles[c]){
   case RiftRules.FLOOR:map[c]=Terrain.EMPTY_SP;break;
   case RiftRules.WATER:map[c]=Terrain.WATER;break;
   case RiftRules.DECO:map[c]=Terrain.EMPTY_DECO;break;
   default:map[c]=Terrain.WALL;
  }
  map[RiftRules.ENTRY]=Terrain.ENTRANCE;
  transitions.add(new LevelTransition(this,RiftRules.ENTRY,LevelTransition.Type.BRANCH_ENTRANCE,Dungeon.depth,0,LevelTransition.Type.BRANCH_EXIT));
  return true;
 }
 @Override public Mob createMob(){return null;}
 @Override public Actor addRespawner(){return null;}
 @Override protected void createMobs(){
  if(!guardian||guardianCreated)return;
  guardianCreated=true;
  Item item=Generator.randomWeapon(true);
  if(item==null||Challenges.isItemBlocked(item))item=new Gold(200+Dungeon.depth*20);
  ChestElite elite=new ChestElite();elite.configure(Dungeon.depth,item);elite.pos=RiftRules.REWARD;mobs.add(elite);
 }
 @Override protected void createItems(){
  if(guardian||treasureCreated)return;
  treasureCreated=true;
  drop(new Gold(200+Dungeon.depth*20),RiftRules.REWARD).type=Heap.Type.CHEST;
  Item ring=Generator.random(Generator.Category.RING);
  if(ring!=null&&!Challenges.isItemBlocked(ring))drop(ring,RiftRules.REWARD);
 }
 @Override public boolean activateTransition(Hero h,LevelTransition transition){
  if(h!=Dungeon.hero||Dungeon.level!=this||Dungeon.branch!=RiftRules.BRANCH||!h.isAlive()||locked||transition==null||transition.cell()!=RiftRules.ENTRY||h.pos!=RiftRules.ENTRY)return false;
  // Returning is always allowed, even with a surviving guardian. No portal back to the pocket.
  beforeTransition();
  InterlevelScene.returnDepth=Dungeon.depth;InterlevelScene.returnBranch=0;InterlevelScene.returnPos=returnPos;
  InterlevelScene.curTransition=null;InterlevelScene.mode=InterlevelScene.Mode.RETURN;
  Game.switchScene(InterlevelScene.class);return true;
 }
 @Override public void storeInBundle(Bundle b){
  super.storeInBundle(b);b.put("rift_return",returnPos);b.put("rift_guardian",guardian);b.put("rift_guardian_created",guardianCreated);b.put("rift_treasure_created",treasureCreated);
 }
 @Override public void restoreFromBundle(Bundle b){
  super.restoreFromBundle(b);returnPos=b.contains("rift_return")?b.getInt("rift_return"):-1;guardian=b.getBoolean("rift_guardian");guardianCreated=b.getBoolean("rift_guardian_created");treasureCreated=b.getBoolean("rift_treasure_created");
 }
}
