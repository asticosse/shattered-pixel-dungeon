/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.encounters;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EncounterRuneSprite;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
public class EncounterRune extends NPC {
 private int altar=-1,rune;
 {spriteClass=EncounterRuneSprite.class;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);}
 public void configure(int altar,int rune){this.altar=altar;this.rune=rune;}
 public int altarPosition(){return altar;}
 public int runeIndex(){return rune;}
 private EncounterAltar owner(){
  if(Dungeon.level!=null)for(Mob m:Dungeon.level.mobs)if(m instanceof EncounterAltar&&m.pos==altar)return (EncounterAltar)m;
  return null;
 }
 public int frame(){EncounterAltar a=owner();return rune+(a!=null&&a.runeLit(rune)?6:0);}
 @Override public String name(){return "Rune : "+EncounterAltar.runeName(rune);}
 @Override public String description(){return "Pierre gravée. Consultez les inscriptions de l'autel pour connaître l'ordre d'activation.";}
 @Override public boolean reset(){return true;}
 @Override public float spawningWeight(){return 0;}
 @Override public boolean add(Buff b){return false;}
 @Override public boolean isInvulnerable(Class effect){return true;}
 @Override public void damage(int amount,Object source){}
 @Override protected boolean act(){spend(TICK);return true;}
 @Override public boolean interact(Char ch){
  if(ch==Dungeon.hero)Game.runOnRenderThread(new Callback(){@Override public void call(){EncounterAltar a=owner();if(a!=null)a.activateRune(EncounterRune.this);}});
  return true;
 }
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("rune_altar",altar);b.put("rune_index",rune);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);altar=b.getInt("rune_altar");rune=Math.max(0,Math.min(5,b.getInt("rune_index")));}
}
