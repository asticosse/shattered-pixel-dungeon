/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.encounters;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
public class CycleTrap extends Trap {
 private int owner=-1,row,lane;
 {color=RED;shape=DIAMOND;disarmedByActivation=false;canBeHidden=false;visible=true;}
 public void configure(int owner,int row,int lane){this.owner=owner;this.row=row;this.lane=lane;}
 public int owner(){return owner;}
 public void refresh(long tick,boolean finished){
  boolean armed=!finished&&EncounterRules.trapArmed(row,lane,tick);
  if(active!=armed){active=armed;Level.set(pos,armed?Terrain.TRAP:Terrain.INACTIVE_TRAP);GameScene.updateMap(pos);}
 }
 @Override public void activate(){
  Char c=Actor.findChar(pos);if(c!=null&&!c.flying&&active){
   boolean expert=c instanceof Hero&&((Hero)c).heroClass==HeroClass.ARTIFICER;
   c.damage(CryptTrapRules.damage(Dungeon.depth,c.HP,expert),this);
   Buff.prolong(c,Cripple.class,CryptTrapRules.crippleTurns(expert));
  }
 }
 @Override public String name(){return "Dalle cyclique";}
 @Override public String desc(){return active?"Active : dégâts et ralentissement. Le cycle change toutes les trois unités de temps.":"Inactive : passage sûr jusqu'au changement de cycle.";}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("owner",owner);b.put("row",row);b.put("lane",lane);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);owner=b.getInt("owner");row=b.getInt("row");lane=b.getInt("lane");}
}
