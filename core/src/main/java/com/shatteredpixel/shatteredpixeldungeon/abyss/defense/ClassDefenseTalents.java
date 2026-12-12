/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import static com.shatteredpixel.shatteredpixeldungeon.abyss.defense.DefenseTalentBonus.Effect.*;

public final class ClassDefenseTalents {
    private ClassDefenseTalents(){}
    private static int armor(Hero h,ArmorDefenseTalents.Effect e){return ArmorDefenseTalents.points(h,e);}
    private static int points(Hero h,DefenseTalentBonus.Effect e){return DefenseTalentBonus.points(h,e);}
    private static boolean low(Hero h){return h!=null&&2L*h.HP<=h.HT;}
    private static int rank(Hero h,HeroClass c,Talent t){return h!=null&&h.heroClass==c?h.pointsInTalent(t):0;}
    private static boolean active(){return Dungeon.level!=null&&Dungeon.level.abyssRelay!=null&&Dungeon.level.abyssRelay.phase()==WaveState.Phase.ACTIVE;}
    private static boolean nearRelay(Char ch,int radius){
        if(ch==null||Dungeon.level==null)return false;
        for(Mob mob:Dungeon.level.mobs)if(mob instanceof RelayLever)return Dungeon.level.distance(ch.pos,mob.pos)<=radius;
        return false;
    }
    public static int relayDamage(int damage){
        Hero h=Dungeon.hero;
        return ClassDefenseRules.guardedDamage(damage,rank(h,HeroClass.WARRIOR,Talent.IRON_WILL),nearRelay(h,1));
    }
    public static int repair(int base){return ClassDefenseRules.repair(base,rank(Dungeon.hero,HeroClass.CLERIC,Talent.SHIELD_OF_LIGHT))+points(Dungeon.hero,repair)+armor(Dungeon.hero,ArmorDefenseTalents.Effect.repair);}
    public static int frostDuration(int base){return ClassDefenseRules.frostDuration(base,rank(Dungeon.hero,HeroClass.MAGE,Talent.LINGERING_MAGIC))+points(Dungeon.hero,frostTime)+armor(Dungeon.hero,ArmorDefenseTalents.Effect.frost);}
    public static int frostRadius(int base){return ClassDefenseRules.frostRadius(base,rank(Dungeon.hero,HeroClass.MAGE,Talent.ARCANE_VISION));}
    public static int ballistaDamage(int base){return ClassDefenseRules.ballistaDamage(base,rank(Dungeon.hero,HeroClass.HUNTRESS,Talent.FOLLOWUP_STRIKE));}
    public static int ballistaRange(int base){return ClassDefenseRules.ballistaRange(base,rank(Dungeon.hero,HeroClass.HUNTRESS,Talent.HEIGHTENED_SENSES))+(armor(Dungeon.hero,ArmorDefenseTalents.Effect.range)>=2?1:0);}
    public static int attackBonus(Hero h,Char target,boolean melee){
        if(!active()||!(target instanceof RelayInvader))return 0;
        return ClassDefenseRules.attackBonus(rank(h,HeroClass.WARRIOR,Talent.LETHAL_MOMENTUM),melee&&nearRelay(h,1))
            +ClassDefenseRules.attackBonus(rank(h,HeroClass.ROGUE,Talent.SUCKER_PUNCH),!nearRelay(target,2))
            +ClassDefenseRules.attackBonus(rank(h,HeroClass.DUELIST,Talent.PATIENT_STRIKE),melee)
            +(melee?points(h,meleeAtk):points(h,rangeAtk))
            +(melee&&nearRelay(h,2)?points(h,guardAtk):0)
            +(!nearRelay(target,2)?points(h,farAtk):0)
            +(target.buff(RelayFrost.class)!=null?points(h,frostAtk):0)
            +(low(h)?points(h,lowAtk):0)+armor(h,ArmorDefenseTalents.Effect.attack);
    }
    public static int accuracy(Hero h,Char target,boolean melee){
        if(!active()||!(target instanceof RelayInvader))return 0;
        return points(h,acc)+(melee?points(h,meleeAcc):points(h,rangeAcc))
            +(nearRelay(h,2)?points(h,guardAcc):0)+(!nearRelay(target,2)?points(h,farAcc):0)+armor(h,ArmorDefenseTalents.Effect.accuracy);
    }
    public static int evasion(Hero h,Char enemy){
        if(!active()||!(enemy instanceof RelayInvader))return 0;
        return points(h,eva)+(nearRelay(h,2)?points(h,guardEva):points(h,farEva))+(low(h)?points(h,lowEva):0)+armor(h,ArmorDefenseTalents.Effect.evasion);
    }
    public static float movement(Hero h,float speed){
        return active()&&nearRelay(h,5)?ClassDefenseRules.movement(speed,rank(h,HeroClass.ROGUE,Talent.SILENT_STEPS))*(1f+0.02f*(points(h,move)+armor(h,ArmorDefenseTalents.Effect.speed))):speed;
    }
    public static int defense(Hero h,Char enemy,int damage){
        if(!active()||!(enemy instanceof RelayInvader))return damage;
        return ClassDefenseRules.mitigation(damage,rank(h,HeroClass.DUELIST,Talent.AGGRESSIVE_BARRIER));
    }
    public static int relayMitigation(int damage){
        Hero h=Dungeon.hero;
        return ClassDefenseRules.guardedDamage(damage,rank(h,HeroClass.CLERIC,Talent.BLESS),nearRelay(h,2));
    }
    public static String extra(Talent t){
        switch(t){
            case IRON_WILL:return "Guerrier — Défense : au rang 2, près du pylône (1 case), réduit de 1 les dégâts qu'il reçoit (minimum 1).";
            case LETHAL_MOMENTUM:return "Guerrier — Défense : +1/+2 dégâts aux attaques de mêlée contre les assaillants à proximité du pylône (héros à 1 case).";
            case LINGERING_MAGIC:return "Mage — Défense : les runes ralentissent 1/2 tour(s) supplémentaire(s).";
            case ARCANE_VISION:return "Mage — Défense : au rang 2, les runes gagnent 1 case de rayon.";
            case SUCKER_PUNCH:return "Voleur — Défense : +1/+2 dégâts contre un assaillant situé à plus de 2 cases du pylône.";
            case SILENT_STEPS:return "Voleur — Défense : +5/+10 % vitesse de déplacement dans un rayon de 5 cases du pylône pendant les vagues.";
            case FOLLOWUP_STRIKE:return "Chasseresse — Défense : +1/+2 dégâts aux balistes.";
            case HEIGHTENED_SENSES:return "Chasseresse — Défense : au rang 2, +1 case de portée aux balistes.";
            case PATIENT_STRIKE:return "Duelliste — Défense : +1/+2 dégâts aux attaques de mêlée contre les assaillants.";
            case AGGRESSIVE_BARRIER:return "Duelliste — Défense : au rang 2, réduit de 1 les dégâts d'attaque des assaillants.";
            case SHIELD_OF_LIGHT:return "Clerc — Défense : +2/+4 PV restaurés par réparation du pylône.";
            case BLESS:return "Clerc — Défense : au rang 2, réduit de 1 les dégâts du pylône si le héros est à 2 cases ou moins (minimum 1).";
            default:String extra=DefenseTalentBonus.extra(t);return extra.isEmpty()?ArmorDefenseTalents.extra(t):extra;
        }
    }
}
