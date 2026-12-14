/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.encounters;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EncounterShrineSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import java.util.Arrays;
public class EncounterAltar extends NPC {
 private EncounterRules.Room kind=EncounterRules.Room.RUNES;
 private long seed,tick;
 private int depth=1,step;
 private boolean claimed,physicalRunes;
 private static final String[] RUNES={"Cendre","Lune","Fer","Sang","Ombre","Étoile"};
 private static final String[] CONTRACTS={"150 or → artefact","Arme +1 ; faiblesse 60 tours","Armure +1 ; vulnérabilité 60 tours","100 or → parchemin d'amélioration","Vulnérabilité 100 tours → anneau"};
 {spriteClass=EncounterShrineSprite.class;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);}
 public int shrineFrame(){return Math.max(0,kind.ordinal()-1)+(claimed?3:0);}
 public void configure(EncounterRules.Room kind,long seed,int depth){this.kind=kind;this.seed=seed;this.depth=depth;}
 @Override public String name(){switch(kind){case CRYPT:return "Crypte des pièges";case PACT:return "Chambre du pacte";default:return "Sanctuaire des runes";}}
 @Override public String description(){switch(kind){case CRYPT:return "Traversez les dalles cycliques pour rejoindre cet autel.";case PACT:return "Un contrat facultatif, un prix annoncé.";default:return "Reconstituez la séquence à partir des inscriptions.";}}
 @Override public float spawningWeight(){return 0;}
 @Override public boolean reset(){return true;}
 @Override public boolean add(Buff b){return false;}
 @Override public boolean isInvulnerable(Class effect){return true;}
 @Override public void damage(int amount,Object source){}
 @Override protected boolean act(){
  if(kind==EncounterRules.Room.CRYPT&&!claimed){
   tick++;
   if(tick%3==0)refreshTraps();
  }
  spend(TICK);return true;
 }
 private void refreshTraps(){for(Trap t:Dungeon.level.traps.valueList())if(t instanceof CycleTrap&&((CycleTrap)t).owner()==pos)((CycleTrap)t).refresh(tick,claimed);}
 @Override public boolean interact(Char ch){
  if(ch==Dungeon.hero)Game.runOnRenderThread(new Callback(){@Override public void call(){open();}});
  return true;
 }
 private boolean active(){return Dungeon.hero!=null&&Dungeon.hero.isAlive()&&Dungeon.hero.ready&&Dungeon.level!=null&&Dungeon.level.mobs.contains(this)&&!claimed;}
 private boolean available(){return active()&&Dungeon.level.adjacent(Dungeon.hero.pos,pos);}
 public void enablePhysicalRunes(){physicalRunes=true;}
 public static String runeName(int rune){return RUNES[Math.max(0,Math.min(RUNES.length-1,rune))];}
 public boolean runeLit(int rune){
  if(kind!=EncounterRules.Room.RUNES)return false;
  int[] seq=EncounterRules.runes(depth,seed);for(int i=0;i<Math.min(step,seq.length);i++)if(seq[i]==rune)return true;return false;
 }
 public void activateRune(EncounterRune rune){
  if(!physicalRunes||kind!=EncounterRules.Room.RUNES||!active()||rune==null||rune.altarPosition()!=pos||
    !Dungeon.level.mobs.contains(rune)||!Dungeon.level.adjacent(Dungeon.hero.pos,rune.pos))return;
  if(runeLit(rune.runeIndex())){GLog.i("Cette rune est déjà activée.");return;}
  progressRune(rune.runeIndex());
 }
 private void progressRune(int i){
  int[] seq=EncounterRules.runes(depth,seed);
  if(i<0||i>=seq.length||claimed)return;
  int next=EncounterRules.advance(seq,step,i);
  if(next==0){Buff.prolong(Dungeon.hero,Weakness.class,6f);GLog.w("La séquence est réinitialisée.");}
  else GLog.i("Rune %s activée : %d/%d.",runeName(i),next,seq.length);
  step=next;
  if(step==seq.length){claimed=true;reward(Generator.random(depth%2==0?Generator.Category.RING:Generator.Category.ARTIFACT));}
  Dungeon.hero.spendAndNext(1f);
 }
 private void open(){
  if(!available()){if(claimed)GLog.i("Cette épreuve est terminée.");return;}
  if(kind==EncounterRules.Room.RUNES)runes();
  else if(kind==EncounterRules.Room.CRYPT){
   String hint=Dungeon.hero.heroClass==HeroClass.ARTIFICER?" Votre maîtrise réduit les dégâts des dalles de moitié (arrondi supérieur) et leur ralentissement à un tour.":"";
   GameScene.show(new WndOptions(name(),"Vous avez atteint l'autel. Prenez votre récompense et libérez le passage."+hint,"Réclamer","Retour"){
    @Override protected void onSelect(int i){if(i==0&&available()){claimed=true;refreshTraps();reward(Generator.randomWeapon(true));Dungeon.hero.spendAndNext(1f);}}
   });
  }else pact();
 }
 private void runes(){
  final int[] seq=EncounterRules.runes(depth,seed);
  StringBuilder clues=new StringBuilder("Inscriptions : ");
  // Present predecessor/successor relations in rune-name order, not the answer order.
  for(int rune=0;rune<seq.length;rune++)for(int i=0;i<seq.length;i++)if(seq[i]==rune){
   if(i==0)clues.append("\n").append(RUNES[rune]).append(" ouvre la voie.");
   if(i+1<seq.length)clues.append("\n").append(RUNES[rune]).append(" précède ").append(RUNES[seq[i+1]]).append(".");
  }
  clues.append("\nProgression : ").append(step).append("/").append(seq.length).append(". Une erreur réinitialise la séquence et donne 6 tours de faiblesse.");
  if(physicalRunes){
   clues.append("\nTouchez les pierres gravées dans la salle pour les activer. Leur nom apparaît à l'inspection.");
   GameScene.show(new WndOptions(name(),clues.toString(),"Fermer"));return;
  }
  String[] options=Arrays.copyOf(RUNES,seq.length+1);options[seq.length]="Retour";
  GameScene.show(new WndOptions(name(),clues.toString(),options){
   @Override protected void onSelect(int i){
    if(i>=seq.length||!available())return;
    progressRune(i);
   }
  });
 }
 private boolean upgradeable(Item i){return i!=null&&i.isUpgradable();}
 private boolean allowed(int c){switch(c){case 0:return Dungeon.gold>=150;case 1:return upgradeable(Dungeon.hero.belongings.weapon());case 2:return upgradeable(Dungeon.hero.belongings.armor());case 3:return Dungeon.gold>=100;default:return true;}}
 private void pact(){
  int[] offer=EncounterRules.contracts(seed);String[] options={CONTRACTS[offer[0]],CONTRACTS[offer[1]],CONTRACTS[offer[2]],"Refuser"};
  GameScene.show(new WndOptions(name(),"Un seul contrat peut être accepté. Les coûts sont définitifs, les malus sont temporaires.",options){
   @Override protected boolean enabled(int i){return i>=offer.length||allowed(offer[i]);}
   @Override protected void onSelect(int i){
    if(i>=offer.length||!available()||!allowed(offer[i]))return;
    claimed=true;
    switch(offer[i]){
     case 0:Dungeon.gold-=150;reward(Generator.random(Generator.Category.ARTIFACT));break;
     case 1:Dungeon.hero.belongings.weapon().upgrade();Buff.prolong(Dungeon.hero,Weakness.class,60f);break;
     case 2:Dungeon.hero.belongings.armor().upgrade();Buff.prolong(Dungeon.hero,Vulnerable.class,60f);break;
     case 3:Dungeon.gold-=100;reward(new ScrollOfUpgrade());break;
     default:Buff.prolong(Dungeon.hero,Vulnerable.class,100f);reward(Generator.random(Generator.Category.RING));break;
    }
    Dungeon.hero.spendAndNext(1f);
   }
  });
 }
 private void reward(Item item){
  if(item==null||Challenges.isItemBlocked(item))item=new Gold(80+depth*10);
  Dungeon.level.drop(item,Dungeon.hero.pos).sprite.drop();GLog.p("Récompense des Abysses.");
 }
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("kind",kind.name());b.put("seed",seed);b.put("tick",tick);b.put("depth",depth);b.put("step",step);b.put("claimed",claimed);b.put("physical_runes",physicalRunes);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);try{kind=EncounterRules.Room.valueOf(b.getString("kind"));}catch(Exception e){kind=EncounterRules.Room.RUNES;}seed=b.getLong("seed");tick=b.getLong("tick");depth=Math.max(1,b.getInt("depth"));step=Math.max(0,Math.min(EncounterRules.runes(depth,seed).length,b.getInt("step")));claimed=b.getBoolean("claimed");physicalRunes=b.getBoolean("physical_runes");}
}
