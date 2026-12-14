/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TreasureMarkerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import java.util.Arrays;

/** A single physical marker at a time; saved state travels with the level. */
public class TreasureMarker extends NPC {
 private long seed;
 private int stage;
 private int[] route=new int[0];
 private boolean consumed;
 private static final String[] NAMES={"Stèle gravée","Parchemin scellé","Cache oubliée"};
 {spriteClass=TreasureMarkerSprite.class;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);}
 public int frame(){return stage;}
 public static TreasureMarker active(){
  if(Dungeon.level instanceof RegularLevel&&Dungeon.branch==0)
   for(Mob m:Dungeon.level.mobs)if(m instanceof TreasureMarker&&!((TreasureMarker)m).consumed)return (TreasureMarker)m;
  return null;
 }
 public static int[] plan(RegularLevel l,int from,long seed,int[] visited,int count){
  boolean[] walk=new boolean[l.length()],candidate=new boolean[l.length()];
  int w=l.width();
  Room entrance=l.room(l.entrance()),exit=l.room(l.exit());
  for(int c=0;c<l.length();c++){
   walk[c]=l.insideMap(c)&&l.passable[c]&&(!l.solid[c]||l.map[c]==Terrain.DOOR)&&!l.pit[c]&&!l.avoid[c]&&l.traps.get(c)==null&&l.plants.get(c)==null;
  }
  for(int c=0;c<l.length();c++){
   if(!walk[c]||!ChestEvents.vacant(l,c))continue;
   Room room=l.room(c);
   if(!(room instanceof StandardRoom)||room==entrance||room==exit)continue;
   boolean clear=true;
   // A local 3x3 open area leaves alternate paths around the solid marker.
   for(int y=-1;y<=1;y++)for(int x=-1;x<=1;x++){
    int p=c+y*w+x;
    if(p<0||p>=walk.length||Math.abs(p%w-c%w)>1||!walk[p]||l.solid[p]||l.room(p)!=room)clear=false;
   }
   candidate[c]=clear;
  }
  return TreasureTrail.plan(w,l.height(),from,walk,candidate,seed,visited,count);
 }
 public static boolean begin(Hero h,RegularLevel l,long seed){
  if(h!=Dungeon.hero||l!=Dungeon.level||!h.isAlive()||active()!=null||!RareEvents.eligible(h))return false;
  int[] route=plan(l,h.pos,seed,new int[0],3);if(route.length!=3)return false;
  spawn(seed,0,route);return true;
 }
 private static void spawn(long seed,int stage,int[] route){
  TreasureMarker m=new TreasureMarker();m.seed=seed;m.stage=stage;m.route=route.clone();m.pos=route[stage];GameScene.add(m,1f);
 }
 public static String hint(RegularLevel l,int from,int to){
  int distance=l.distance(from,to);
  if(distance<=1)return "tout près";
  return "au "+ChestEvents.direction(l,from,to)+", à environ "+distance+" cases à vol d'oiseau";
 }
 public static void showHint(){
  TreasureMarker m=active();Hero h=Dungeon.hero;if(m==null||h==null||!h.isAlive())return;
  RegularLevel l=(RegularLevel)Dungeon.level;
  GameScene.show(new WndOptions("Trésor oublié","Étape "+(m.stage+1)+"/3 : "+m.name()+" "+hint(l,h.pos,m.pos)+".","Poursuivre","Abandonner la chasse"){
   @Override protected void onSelect(int i){if(i==1&&Dungeon.level==l&&active()==m&&h==Dungeon.hero&&h.isAlive())m.depart();}
  });
 }
 @Override public String name(){return NAMES[stage];}
 @Override public String description(){return "Trace de la chasse au trésor. Approchez-vous pour poursuivre. Étape "+(stage+1)+"/3.";}
 @Override public boolean reset(){return true;}
 @Override public float spawningWeight(){return 0;}
 @Override public boolean add(Buff b){return false;}
 @Override public boolean isInvulnerable(Class effect){return true;}
 @Override public void damage(int amount,Object source){}
 @Override protected boolean act(){spend(TICK);return true;}
 @Override public boolean interact(Char ch){
  if(ch==Dungeon.hero)Game.runOnRenderThread(new Callback(){@Override public void call(){collect(Dungeon.hero);}});
  return true;
 }
 private boolean available(Hero h){return h!=null&&h==Dungeon.hero&&h.isAlive()&&h.ready&&active()==this&&Dungeon.level.adjacent(h.pos,pos)&&!consumed&&route.length==3;}
 private void depart(){if(consumed)return;consumed=true;destroy();if(sprite!=null)sprite.killAndErase();}
 private void collect(Hero h){
  if(!available(h))return;
  RegularLevel l=(RegularLevel)Dungeon.level;
  if(stage==2){
   depart();
   l.drop(new Gold(160+Dungeon.depth*20),h.pos).sprite.drop();
   Item ring=Generator.random(Generator.Category.RING);
   if(ring!=null&&!Challenges.isItemBlocked(ring))l.drop(ring,h.pos).sprite.drop();
   GLog.p("Le trésor oublié est retrouvé.");h.spendAndNext(1f);return;
  }
  // Replan unvisited sites on the current terrain, excluding collected markers.
  int[] visited=Arrays.copyOf(route,stage+1);
  int[] remaining=plan(l,h.pos,seed^(stage+1)*0x9E3779B97F4A7C15L,visited,2-stage);
  if(remaining.length!=2-stage){GLog.w("La prochaine trace est inaccessible. Réessayez lorsque le passage sera libre, ou abandonnez la chasse.");return;}
  int[] next=route.clone();System.arraycopy(remaining,0,next,stage+1,remaining.length);
  depart();spawn(seed,stage+1,next);
  GLog.i("Nouvelle trace : "+hint(l,h.pos,next[stage+1])+".");h.spendAndNext(1f);
 }
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("treasure_seed",seed);b.put("treasure_stage",stage);b.put("treasure_route",route);b.put("treasure_consumed",consumed);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);seed=b.getLong("treasure_seed");stage=Math.max(0,Math.min(2,b.getInt("treasure_stage")));route=b.getIntArray("treasure_route");consumed=b.getBoolean("treasure_consumed")||route==null||route.length!=3;}
}
