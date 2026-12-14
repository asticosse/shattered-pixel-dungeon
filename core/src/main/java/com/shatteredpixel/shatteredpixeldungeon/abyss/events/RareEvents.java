/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.*;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.WaveState;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

/** Optional world encounters; separate from chest opening events. */
public final class RareEvents {
 private RareEvents(){}
 public static boolean eligible(Hero h){
  if(h!=Dungeon.hero||!h.isAlive()||Dungeon.daily||Dungeon.dailyReplay||Dungeon.branch!=0||
   Dungeon.depth<1||Dungeon.depth>24||Dungeon.depth%5==0||!(Dungeon.level instanceof RegularLevel))return false;
  RegularLevel l=(RegularLevel)Dungeon.level;
  if(l.abyssRelay!=null&&(l.abyssRelay.phase()==WaveState.Phase.ACTIVE||l.abyssRelay.phase()==WaveState.Phase.CHOICE))return false;
  if(!l.insideMap(h.pos)||l.locked)return false;
  Room room=l.room(h.pos);
  return room instanceof StandardRoom&&room!=l.room(l.entrance())&&room!=l.room(l.exit());
 }
 public static EncounterRules.Event boundary(Hero h){
  boolean safe=eligible(h)&&h.visibleEnemies()==0;
  EncounterRules.Event e=h.abyssRare.boundary(h.abyssRunId,Dungeon.depth,safe);
  // Reserved outcomes retain their probability until their actual mechanics are ready.
  if(e==EncounterRules.Event.RIFT||e==EncounterRules.Event.DOUBLE){h.abyssRare.resolve(e);return null;}
  return e;
 }
 public static void offer(Hero h,EncounterRules.Event event){
  final RegularLevel l=(RegularLevel)Dungeon.level;
  Game.runOnRenderThread(new Callback(){@Override public void call(){
   if(Dungeon.hero!=h||Dungeon.level!=l||!h.isAlive()||h.abyssRare.pending()!=event)return;
   switch(event){
    case MERCHANT:merchant(h,l,event);break;
    case RELIC:relic(h,l,event);break;
    case TREASURE:treasure(h,l,event);break;
    case ECHO:echo(h,l,event);break;
    case FORGE:forge(h,l,event);break;
    case DEBT:debt(h,l,event);break;
    default:h.abyssRare.resolve(event);
   }
  }});
 }
 private interface Choice {void apply(int choice);}
 private interface Enabled {boolean allowed(int choice);}
 private static void choice(Hero h,RegularLevel l,EncounterRules.Event event,String title,String message,Choice action,Enabled allowed,String... options){
  GameScene.show(new WndOptions(title,message,options){
   @Override protected boolean enabled(int i){return i==options.length-1||allowed.allowed(i);}
   @Override protected void onSelect(int i){
    if(Dungeon.hero!=h||Dungeon.level!=l||!h.isAlive()||!h.abyssRare.resolve(event))return;
    if(i>=0&&i<options.length-1&&allowed.allowed(i))action.apply(i);
   }
   @Override public void onBackPressed(){h.abyssRare.resolve(event);super.onBackPressed();}
  });
 }
 private static void drop(Hero h,RegularLevel l,Item i){if(i!=null&&!Challenges.isItemBlocked(i))l.drop(i,h.pos).sprite.drop();}
 private static boolean upgradeable(Item i){return i!=null&&i.isUpgradable();}
 private static void merchant(Hero h,RegularLevel l,EncounterRules.Event e){
  Item[] goods={new PotionOfHealing(),new PotionOfInvisibility(),new ScrollOfUpgrade()};
  int[] prices={40+Dungeon.depth*2,30+Dungeon.depth*2,90+Dungeon.depth*4};
  choice(h,l,e,"Marchand spectral","Une seule acquisition à tarif fixe. Les articles interdits par les défis sont indisponibles.",i->{
   Dungeon.gold-=prices[i];drop(h,l,goods[i]);
  },i->Dungeon.gold>=prices[i]&&!Challenges.isItemBlocked(goods[i]),
  "Soin : "+prices[0]+" or","Invisibilité : "+prices[1]+" or","Amélioration : "+prices[2]+" or","Partir");
 }
 private static void relic(Hero h,RegularLevel l,EncounterRules.Event e){
  choice(h,l,e,"Relique éveillée","Un enchantement ou une glyphe aléatoire bénéfique remplacera la propriété actuelle. Un seul objet porté.",i->{
   if(i==0)((Weapon)h.belongings.weapon()).enchant(Weapon.Enchantment.random());
   else h.belongings.armor().inscribe(Armor.Glyph.random());
   GLog.p("La relique a été éveillée.");
  },i->i==0?h.belongings.weapon() instanceof Weapon:h.belongings.armor()!=null,
  "Enchanter l'arme","Graver l'armure","Renoncer");
 }
 private static void treasure(Hero h,RegularLevel l,EncounterRules.Event e){
  int cell=ChestEvents.cacheCell(l,h);
  if(cell<0){h.abyssRare.resolve(e);GLog.i("Un écho de trésor s'efface dans la pierre.");return;}
  String direction=ChestEvents.direction(l,h.pos,cell);
  choice(h,l,e,"Trésor oublié","Une inscription indique une cache au "+direction+". Accepter y révèle un butin.",i->{
   if(l.heaps.get(cell)==null){
    l.drop(new Gold(160+Dungeon.depth*20),cell).sprite.drop();
    Item ring=Generator.random(Generator.Category.RING);
    if(ring!=null&&!Challenges.isItemBlocked(ring))l.drop(ring,cell).sprite.drop();
    GLog.i("Cache oubliée : cherchez au "+direction+".");
   }
  },i->l.heaps.get(cell)==null,"Suivre l'indice","Renoncer");
 }
 private static void echo(Hero h,RegularLevel l,EncounterRules.Event e){
  choice(h,l,e,"Écho temporel","Choisissez une faveur de 100 tours : précision et esquive, ou vitesse de déplacement.",i->{
   if(i==0)Buff.prolong(h,Bless.class,100f);else Buff.prolong(h,Haste.class,100f);
  },i->true,"Bénédiction","Hâte","Renoncer");
 }
 private static void forge(Hero h,RegularLevel l,EncounterRules.Event e){
  choice(h,l,e,"Forge errante","Une amélioration gratuite (+1). Les règles natives de conservation des enchantements restent applicables.",i->{
   Item item=i==0?h.belongings.weapon():h.belongings.armor();if(upgradeable(item))item.upgrade();
  },i->upgradeable(i==0?h.belongings.weapon():h.belongings.armor()),"Améliorer l'arme","Améliorer l'armure","Renoncer");
 }
 private static void debt(Hero h,RegularLevel l,EncounterRules.Event e){
  choice(h,l,e,"Dette des Abysses","Un artefact contre 200 tours de faiblesse, ou "+(250+Dungeon.depth*30)+" or contre 200 tours de vulnérabilité. Aucun contrat obligatoire.",i->{
   if(i==0){Item item=Generator.random(Generator.Category.ARTIFACT);if(item!=null&&!Challenges.isItemBlocked(item)){Buff.prolong(h,Weakness.class,200f);drop(h,l,item);}else GLog.w("Le contrat est indisponible.");}
   else{Buff.prolong(h,Vulnerable.class,200f);drop(h,l,new Gold(250+Dungeon.depth*30));}
  },i->true,"Artefact / faiblesse","Or / vulnérabilité","Refuser");
 }
}
