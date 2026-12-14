/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpectralMerchantSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

/** Optional temporary merchant. Seed, stock consumption and lifespan survive save/load. */
public class SpectralMerchant extends NPC {
 private long seed;
 private int depth=1;
 private MerchantStock stock=new MerchantStock(1,0);
 private static final String[] NAMES={"Potion de soin","Potion d'invisibilité","Parchemin d'amélioration","Potion de hâte","Parchemin de cartographie","Parchemin d'identification"};
 {spriteClass=SpectralMerchantSprite.class;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);}
 public static boolean appear(Hero h,RegularLevel l){
  if(Dungeon.hero!=h||Dungeon.level!=l||!h.isAlive()||!RareEvents.eligible(h))return false;
  for(Mob m:l.mobs)if(m instanceof SpectralMerchant)return false;
  Room room=l.room(h.pos);
  boolean[] open=new boolean[l.length()],candidate=new boolean[l.length()];
  for(int c=0;c<l.length();c++){
   open[c]=l.insideMap(c)&&l.room(c)==room&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&!l.avoid[c]&&l.traps.get(c)==null&&l.plants.get(c)==null;
   if(open[c]&&l.heroFOV[c]&&l.distance(h.pos,c)<=4&&ChestEvents.vacant(l,c))candidate[c]=ChestEvents.connected(l,h.pos,c);
  }
  int pos=MerchantStock.spawnCell(l.width(),l.height(),h.pos,open,candidate);
  if(pos<0)return false;
  SpectralMerchant merchant=new SpectralMerchant();
  merchant.depth=Dungeon.depth;
  merchant.seed=((long)h.abyssRunId.hashCode()<<32)^h.abyssRare.ordinal()^pos;
  merchant.stock=new MerchantStock(merchant.depth,merchant.seed);
  merchant.pos=pos;
  GameScene.add(merchant,1f);
  GLog.i("Un marchand spectral apparaît. Il ne restera que 30 tours.");
  return true;
 }
 @Override public String name(){return "Marchand spectral";}
 @Override public String description(){return "Une silhouette des Abysses. Trois offres, une seule transaction. Temps restant : "+stock.remaining()+" tours.";}
 @Override public float spawningWeight(){return 0;}
 @Override public boolean reset(){return true;}
 @Override public boolean add(Buff b){return false;}
 @Override public boolean isInvulnerable(Class effect){return true;}
 @Override public void damage(int amount,Object source){}
 @Override protected boolean act(){stock.tick();if(stock.closed()){depart();return true;}spend(TICK);return true;}
 private void depart(){if(Dungeon.level==null||!Dungeon.level.mobs.contains(this))return;destroy();if(sprite!=null)sprite.killAndErase();}
 private boolean available(Hero h){return h!=null&&h==Dungeon.hero&&h.isAlive()&&h.ready&&Dungeon.level!=null&&Dungeon.level.mobs.contains(this)&&Dungeon.level.adjacent(h.pos,pos)&&!stock.closed();}
 @Override public boolean interact(Char ch){
  if(ch==Dungeon.hero)Game.runOnRenderThread(new Callback(){@Override public void call(){open(Dungeon.hero);}});
  return true;
 }
 private Item item(int id){switch(id){case 0:return new PotionOfHealing();case 1:return new PotionOfInvisibility();case 2:return new ScrollOfUpgrade();case 3:return new PotionOfHaste();case 4:return new ScrollOfMagicMapping();default:return new ScrollOfIdentify();}}
 private void open(Hero h){
  if(!available(h))return;
  final int[] ids=stock.offers();final Item[] goods={item(ids[0]),item(ids[1]),item(ids[2])};
  final String[] options=new String[4];
  for(int i=0;i<3;i++)options[i]=NAMES[ids[i]]+" — "+stock.price(i)+" or";
  options[3]="Fermer";
  GameScene.show(new WndOptions(name(),"Une seule acquisition. Vous pouvez revenir avant sa disparition. Temps restant : "+stock.remaining()+" tours.",options){
   @Override protected boolean enabled(int i){return i==3||i>=0&&i<3&&available(h)&&Dungeon.gold>=stock.price(i)&&!Challenges.isItemBlocked(goods[i]);}
   @Override protected void onSelect(int i){
    if(i<0||i>=3||!available(h))return;
    int price=stock.buy(i,Dungeon.gold,!Challenges.isItemBlocked(goods[i]));
    if(price<0)return;
    Dungeon.gold-=price;Dungeon.level.drop(goods[i],h.pos).sprite.drop();
    GLog.i("Le marchand spectral disparaît après la transaction.");
    depart();h.spendAndNext(1f);
   }
  });
 }
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("merchant_seed",seed);b.put("merchant_depth",depth);b.put("merchant_remaining",stock.remaining());b.put("merchant_closed",stock.closed());}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);seed=b.getLong("merchant_seed");depth=Math.max(1,b.getInt("merchant_depth"));stock=new MerchantStock(depth,seed);stock.restore(b.getInt("merchant_remaining"),b.getBoolean("merchant_closed"));}
}
