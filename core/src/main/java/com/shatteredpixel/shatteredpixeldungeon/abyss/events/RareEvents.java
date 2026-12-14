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
    case RIFT:rift(h,l,event);break;
    case DOUBLE:doubleEncounter(h,l,event);break;
    default:h.abyssRare.resolve(event);
   }
  }});
 }
 private static void rift(Hero h,RegularLevel l,EncounterRules.Event e){
  if(!com.shatteredpixel.shatteredpixeldungeon.levels.RiftLevel.canEnter(h)){
   h.abyssRare.resolve(e);GLog.i("La fissure se referme : cette chambre est déjà explorée ou le passage est indisponible.");return;
  }
  choice(h,l,e,"Fissure dimensionnelle","Un passage vers une chambre indépendante du donjon. Elle abrite soit un trésor, soit un gardien. L'escalier de retour mène à votre position actuelle. Vous pouvez renoncer ou fuir ; une seule visite par étage.",i->{
   com.shatteredpixel.shatteredpixeldungeon.levels.RiftLevel.enter(h);
  },i->com.shatteredpixel.shatteredpixeldungeon.levels.RiftLevel.canEnter(h),"Traverser","Renoncer");
 }
 private static int doubleCell(Hero h,RegularLevel l){
  for(int d=2;d<=4;d++)for(int c=0;c<l.length();c++){
   if(l.distance(h.pos,c)==d&&l.heroFOV[c]&&l.room(c)==l.room(h.pos)&&ChestEvents.vacant(l,c)&&ChestEvents.connected(l,h.pos,c))return c;
  }
  return -1;
 }
 private static void doubleEncounter(Hero h,RegularLevel l,EncounterRules.Event e){
  int cell=doubleCell(h,l);
  if(cell<0){h.abyssRare.resolve(e);GLog.i("Votre reflet disparaît, faute de place.");return;}
  choice(h,l,e,"Double déchu","Votre reflet prend forme. Acceptez le duel : sa défaite laisse un équipement amélioré. Vous pourrez fuir.",i->{
   if(!ChestEvents.vacant(l,cell))return;
   Item reward=Generator.randomArmor();
   if(reward==null||Challenges.isItemBlocked(reward))reward=new Gold(200+Dungeon.depth*20);
   else if(reward.isUpgradable())reward.upgrade();
   FallenDouble mob=new FallenDouble();mob.configure(h,Dungeon.depth,reward);mob.pos=cell;
   GameScene.add(mob,1f);mob.beckon(h.pos);GLog.w("Le double déchu apparaît !");
  },i->ChestEvents.vacant(l,cell),"Affronter","Renoncer");
 }
 public static void testMenu(){
  Hero h=Dungeon.hero;
  if(h==null||!h.ready||!eligible(h)||h.visibleEnemies()>0){GLog.w("Test : rejoignez une pièce normale hors combat.");return;}
  GameScene.show(new WndOptions("Événements (test)","Forcer un événement sans modifier les tirages naturels. Réservé aux essais de cette alpha.","Rares","Légendaires","Retour"){
   @Override protected void onSelect(int i){if(i==0||i==1)testCategory(h,i);}
  });
 }
 private static void testCategory(Hero h,int group){
  String[] labels=group==0?new String[]{"Marchand spectral","Relique éveillée","Trésor oublié","Écho temporel","Retour"}:new String[]{"Fissure dimensionnelle","Double déchu","Forge errante","Dette des Abysses","Retour"};
  GameScene.show(new WndOptions("Déclencher un événement","Une pièce normale et sûre est nécessaire. Le test peut modifier votre partie.",labels){
   @Override protected void onSelect(int i){
    if(i<0||i>=4||Dungeon.hero!=h||!h.ready||!eligible(h)||h.visibleEnemies()>0)return;
    EncounterRules.Event e=EncounterRules.Event.values()[group*4+i];
    if(h.abyssRare.forceForTest(Dungeon.depth,e))offer(h,e);
    else GLog.w("Une offre est déjà en attente.");
   }
  });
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
  if(!h.abyssRare.resolve(e))return;
  if(!SpectralMerchant.appear(h,l))GLog.i("Une silhouette spectrale se dissipe : aucun emplacement sûr ou marchand déjà présent.");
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
  if(TreasureMarker.active()!=null){h.abyssRare.resolve(e);TreasureMarker.showHint();return;}
  long seed=(h.abyssRunId==null?0:h.abyssRunId.hashCode())^h.abyssRare.ordinal();
  int[] route=TreasureMarker.plan(l,h.pos,seed,new int[0],3);
  if(route.length!=3){h.abyssRare.resolve(e);GLog.i("L'écho du trésor s'efface : aucune piste accessible.");return;}
  choice(h,l,e,"Trésor oublié","Trois traces anciennes mènent à un trésor caché. La prochaine se trouve "+TreasureMarker.hint(l,h.pos,route[0])+". Vous pourrez consulter l'indice dans le menu de pause.",i->{
   if(TreasureMarker.begin(h,l,seed))TreasureMarker.showHint();
   else GLog.i("La piste s'efface.");
  },i->TreasureMarker.active()==null,"Suivre la piste","Renoncer");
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
