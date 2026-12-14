/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FallenDoubleSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
/** Independent enemy with persistent class, armor tier and unique reward. */
public class FallenDouble extends Mob {
 private HeroClass appearance=HeroClass.WARRIOR;
 private int tier,depth=1;
 private Item reward;
 private boolean paid;
 {EXP=0;maxLvl=0;state=HUNTING;alignment=Alignment.ENEMY;HP=HT=15;}
 public void configure(Hero h,int d,Item item){
  appearance=h.heroClass;tier=Math.max(0,Math.min(5,h.tier()));depth=Math.max(1,Math.min(24,d));
  HP=HT=12+depth*4;defenseSkill=3+depth;reward=item;paid=false;
 }
 @Override public CharSprite sprite(){return new FallenDoubleSprite(appearance,tier);}
 @Override public String name(){return "Double déchu";}
 @Override public String description(){return "Un reflet hostile de votre classe. Il imite votre apparence, pas vos objets ni vos talents. Vous pouvez fuir.";}
 @Override public float spawningWeight(){return 0;}
 @Override public int attackSkill(Char target){return 9+depth;}
 @Override public int damageRoll(){return Random.NormalIntRange(2+depth/2,5+depth);}
 @Override public int drRoll(){return Random.NormalIntRange(0,1+depth/5);}
 @Override public void rollToDropLoot(){if(paid)return;paid=true;if(reward!=null&&!Challenges.isItemBlocked(reward))Dungeon.level.drop(reward,pos).sprite.drop();reward=null;}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("double_class",appearance.name());b.put("double_tier",tier);b.put("double_depth",depth);b.put("double_paid",paid);if(reward!=null)b.put("double_reward",reward);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);try{appearance=HeroClass.valueOf(b.getString("double_class"));}catch(Exception e){appearance=HeroClass.WARRIOR;}tier=Math.max(0,Math.min(5,b.getInt("double_tier")));depth=Math.max(1,Math.min(24,b.getInt("double_depth")));defenseSkill=3+depth;paid=b.getBoolean("double_paid");reward=paid?null:(Item)b.get("double_reward");}
}
