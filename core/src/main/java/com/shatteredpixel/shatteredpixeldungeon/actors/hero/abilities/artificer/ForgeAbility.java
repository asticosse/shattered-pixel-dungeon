/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.artificer;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.TrapDevice;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;
public abstract class ForgeAbility extends ArmorAbility {
    { baseChargeUse=35f; }
    protected abstract boolean apply(TrapDevice device,int strength);
    protected abstract String effect();
    @Override public String desc(){return effect()+" Rayon de 5 cases (+ talents). Coût de base : 35% de charge.";}
    @Override public String shortDesc(){return effect();}
    @Override public Talent[] talents(){return new Talent[]{Talent.FORGE_RANGE,Talent.FORGE_STRENGTH,Talent.FORGE_WARD,Talent.HEROIC_ENERGY};}
    @Override protected void activate(ClassArmor armor,Hero hero,Integer target){
        if(Dungeon.level==null||hero!=Dungeon.hero||!hero.isAlive()||!hero.ready||!armor.isEquipped(hero)||hero.armorAbility!=this||armor.charge<chargeUse(hero))return;
        int range=5+hero.pointsInTalent(Talent.FORGE_RANGE),strength=hero.pointsInTalent(Talent.FORGE_STRENGTH);
        boolean done=false;
        for(Mob m:new ArrayList<Mob>(Dungeon.level.mobs))
            if(m instanceof TrapDevice&&m.isAlive()&&Dungeon.level.heroFOV[m.pos]&&Dungeon.level.distance(hero.pos,m.pos)<=range)
                done=apply((TrapDevice)m,strength)||done;
        if(!done){GLog.w("Aucun mécanisme utilisable à portée.");return;}
        int shield=hero.pointsInTalent(Talent.FORGE_WARD);
        if(shield>0)Buff.affect(hero,Barrier.class).setShield(shield);
        armor.charge-=chargeUse(hero);armor.updateQuickslot();Invisibility.dispel();hero.sprite.operate(hero.pos);hero.spendAndNext(1f);
    }
    public static final class Reforge extends ForgeAbility{
        @Override public String name(){return "Reforge";}
        @Override protected String effect(){return "Répare 2 PV (+1 par point de Mécanique renforcée) aux pièges visibles.";}
        @Override public int icon(){return HeroIcon.REFORGE;}
        @Override protected boolean apply(TrapDevice d,int strength){if(d.HP>=d.HT)return false;d.repair(2+strength);return true;}
    }
    public static final class Pulse extends ForgeAbility{
        @Override public String name(){return "Impulsion";}
        @Override protected String effect(){return "Déclenche les pièges visibles immédiatement, avec usure normale. Mécanique renforcée leur confère un bouclier.";}
        @Override public int icon(){return HeroIcon.FORGE_PULSE;}
        @Override protected boolean apply(TrapDevice d,int strength){boolean fired=d.pulse();if(fired&&d.isAlive()&&strength>0)Buff.affect(d,Barrier.class).setShield(strength);return fired;}
    }
    public static final class Ward extends ForgeAbility{
        @Override public String name(){return "Blindage runique";}
        @Override protected String effect(){return "Accorde 4 points de bouclier (+1 par point de Mécanique renforcée) aux pièges visibles.";}
        @Override public int icon(){return HeroIcon.FORGE_WARD;}
        @Override protected boolean apply(TrapDevice d,int strength){Barrier b=d.buff(Barrier.class);int current=b==null?0:b.shielding();int grant=com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ArtificerRules.shieldGrant(current,4+strength);if(grant==0)return false;Buff.affect(d,Barrier.class).incShield(grant);return true;}
    }
}
