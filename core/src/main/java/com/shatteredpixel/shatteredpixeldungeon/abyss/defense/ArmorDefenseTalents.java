/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
public final class ArmorDefenseTalents {
    public enum Effect { attack, accuracy, evasion, speed, repair, frost, range, cooldown }
    private ArmorDefenseTalents(){}
    public static Effect effect(Talent t){
        switch(t){
            case BODY_SLAM:
            case STRIKING_WAVE:
            case SUSTAINED_RETRIBUTION:
            case TELEFRAG:
            case SHADOW_BLADE:
            case DOUBLE_MARK:
            case FAN_OF_BLADES:
            case NATURES_WRATH:
            case ELIMINATION_MATCH:
            case STRIKING_FORCE:
            case EXPOSE_WEAKNESS:
            case JUDGEMENT:
            case BEAMING_RAY:
                return Effect.attack;
            case IMPACT_WAVE:
            case SHOCK_FORCE:
            case WILD_POWER:
            case FIRE_EVERYTHING:
            case FEAR_THE_REAPER:
            case PROJECTING_BLADES:
            case EAGLE_EYE:
            case ELEMENTAL_REACH:
            case DIRECTED_POWER:
            case FLASH:
                return Effect.accuracy;
            case SHRUG_IT_OFF:
            case EVEN_THE_ODDS:
            case REACTIVE_BARRIER:
            case BODY_REPLACEMENT:
            case DEATHLY_DURABILITY:
            case CLONED_ARMOR:
            case GROWING_POWER:
            case FEIGNED_RETREAT:
            case COUNTER_ABILITY:
            case BODY_FORM:
            case LIFE_LINK:
            case RATSISTANCE:
                return Effect.evasion;
            case DOUBLE_JUMP:
            case REMOTE_BEACON:
            case LONGRANGE_WARP:
            case HASTY_RETREAT:
            case SHADOW_STEP:
            case WILD_MOMENTUM:
            case SWIFT_SPIRIT:
            case CLOSE_THE_GAP:
                return Effect.speed;
            case CONSERVED_MAGIC:
            case PERFECT_COPY:
            case DIVINE_INTERVENTION:
            case SPIRIT_FORM:
            case RATFORCEMENTS:
            case INVIGORATING_VICTORY:
                return Effect.repair;
            case BLAST_RADIUS:
            case ELEMENTAL_POWER:
            case SPIRIT_BLADES:
            case GO_FOR_THE_EYES:
            case MIND_FORM:
            case STASIS:
            case RATLOMACY:
                return Effect.frost;
            case EXPANDING_WAVE:
                return Effect.range;
            case HEROIC_ENERGY:
                return Effect.cooldown;
            default:return null;
        }
    }
    public static String extra(Talent t){
        Effect e=effect(t);if(e==null)return "";
        switch(e){
            case attack:return "En défense : +1 dégât de base par point contre les assaillants.";
            case accuracy:return "En défense : +1 au score de précision par point contre les assaillants.";
            case evasion:return "En défense : +1 au score d'esquive par point contre les assaillants.";
            case speed:return "En défense : +2 % de vitesse par point à 5 cases ou moins du pylône.";
            case repair:return "En défense : +1 PV par point lors d'une réparation du pylône.";
            case frost:return "En défense : +1 tour de givre par point.";
            case range:return "En défense : +1 case de portée de baliste à partir de 2 points.";
            case cooldown:return "En défense : -1 tour de recharge commune des ordres à partir de 2 points (minimum 2).";
            default:return "";
        }
    }
    public static int points(Hero hero,Effect e){
        if(hero==null||hero.armorAbility==null)return 0;
        int n=0;
        for(Talent t:hero.armorAbility.talents())if(effect(t)==e)n+=Math.max(0,Math.min(t.maxPoints(),hero.pointsInTalent(t)));
        return n;
    }
}
