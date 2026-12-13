/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TrapDeviceSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
import java.util.Comparator;
/** Immobile allied mechanism, not a follower or construction budget. */
public final class TrapDevice extends NPC {
    private int kind;
    { alignment=Alignment.ALLY;state=PASSIVE;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);EXP=0;maxLvl=0;configure(0,TrapRules.hp(0)); }
    public void configure(int kind,int integrity){this.kind=kind;HT=TrapRules.hp(kind);HP=TrapRules.durability(kind,integrity);selectSprite();}
    private void selectSprite(){spriteClass=kind==0?TrapDeviceSprite.Perforating.class:kind==1?TrapDeviceSprite.Frost.class:TrapDeviceSprite.Electric.class;}
    @Override public String name(){return TrapRules.name(kind);}
    @Override public String description(){return "Piège allié. Récupérable uniquement par l’Artificier. Intégrité : "+HP+"/"+HT+". Dégâts : "+ArtificerTraits.damage(kind)+". Portée : "+ArtificerTraits.range(kind)+" cases. Recharge : "+ArtificerTraits.cooldown()+" tours. Déclenchement : 1 PV consommé.";}
    @Override public int defenseSkill(Char enemy){return 0;}
    @Override public int drRoll(){return 0;}
    @Override public float spawningWeight(){return 0;}
    @Override public boolean reset(){return true;}
    @Override public void beckon(int cell){}
    @Override public void rollToDropLoot(){}
    @Override public boolean interact(Char ch){
        if(ch!=Dungeon.hero||!isAlive())return true;
        if(!TrapRules.canRecover(Dungeon.hero.heroClass==HeroClass.ARTIFICER,isAlive())){GLog.w("Seul l’Artificier peut récupérer un mécanisme déployé.");return true;}
        TrapItem item=new TrapItem(kind,HP).markRecovered();item.identify();
        if(!item.collect()){GLog.w("Le sac est plein.");return true;}
        destroy();if(sprite!=null)sprite.killAndErase();
        GLog.i("Piège récupéré.");Dungeon.hero.spendAndNext(ArtificerTraits.recovery());return true;
    }
    @Override public void damage(int amount,Object source){super.damage(ArtificerTraits.incoming(amount),source);}
    public void repair(int amount){HP=ArtificerRules.repair(HT,HP,amount);}
    private boolean trigger(){
        if(!isAlive())return false;
        ArrayList<Mob> targets=new ArrayList<>();
        for(Mob m:Dungeon.level.mobs)if(m!=this&&m.alignment==Alignment.ENEMY&&m.isAlive()&&m.invisible<=0
            &&Dungeon.level.distance(pos,m.pos)<=ArtificerTraits.range(kind)&&!m.isInvulnerable(getClass())
            &&new Ballistica(pos,m.pos,Ballistica.PROJECTILE).collisionPos==m.pos)targets.add(m);
        targets.sort(Comparator.comparingInt((Mob m)->Dungeon.level.distance(pos,m.pos)).thenComparingInt(Mob::id));
        boolean fired=false;
        for(int i=0;i<Math.min(targets.size(),ArtificerTraits.targets(kind));i++){
            Mob m=targets.get(i);if(!m.isAlive()||!Dungeon.level.mobs.contains(m))continue;
            if(kind==1){TowerFx.frost(pos);Buff.prolong(m,Slow.class,ArtificerTraits.frost());}else TowerFx.shot(pos,m.pos,kind==2);
            m.damage(ArtificerTraits.damage(kind),this);fired=true;
        }
        if(fired){HP--;if(HP<=0)die(this);}
        return fired;
    }
    public boolean pulse(){
        if(!trigger())return false;
        if(isAlive())postpone(ArtificerRules.afterPulse(cooldown(),ArtificerTraits.cooldown()));
        return true;
    }
    @Override protected boolean act(){
        if(trigger()){if(isAlive())spend(ArtificerTraits.cooldown());}
        else spend(TICK);
        return true;
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("trap_kind",kind);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=Math.max(0,Math.min(TrapRules.COUNT-1,b.getInt("trap_kind")));selectSprite();}
}
