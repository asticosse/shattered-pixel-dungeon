/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
/** Explicit ownership and effects for class and subclass talents. */
public enum DefenseTalentBonus {
    HEARTY_MEAL(HeroClass.WARRIOR,null,Effect.guardEva),
    VETERANS_INTUITION(HeroClass.WARRIOR,null,Effect.guardAcc),
    PROVOKED_ANGER(HeroClass.WARRIOR,null,Effect.guardAtk),
    IRON_STOMACH(HeroClass.WARRIOR,null,Effect.guardEva),
    LIQUID_WILLPOWER(HeroClass.WARRIOR,null,Effect.repair),
    RUNIC_TRANSFERENCE(HeroClass.WARRIOR,null,Effect.repair),
    IMPROVISED_PROJECTILES(HeroClass.WARRIOR,null,Effect.rangeAcc),
    HOLD_FAST(HeroClass.WARRIOR,null,Effect.guardEva),
    STRONGMAN(HeroClass.WARRIOR,null,Effect.guardAtk),
    EMPOWERING_MEAL(HeroClass.MAGE,null,Effect.frostAtk),
    SCHOLARS_INTUITION(HeroClass.MAGE,null,Effect.acc),
    BACKUP_BARRIER(HeroClass.MAGE,null,Effect.eva),
    ENERGIZING_MEAL(HeroClass.MAGE,null,Effect.frostTime),
    INSCRIBED_POWER(HeroClass.MAGE,null,Effect.frostAtk),
    WAND_PRESERVATION(HeroClass.MAGE,null,Effect.frostTime),
    SHIELD_BATTERY(HeroClass.MAGE,null,Effect.repair),
    DESPERATE_POWER(HeroClass.MAGE,null,Effect.lowAtk),
    ALLY_WARP(HeroClass.MAGE,null,Effect.guardEva),
    CACHED_RATIONS(HeroClass.ROGUE,null,Effect.move),
    THIEFS_INTUITION(HeroClass.ROGUE,null,Effect.farAcc),
    PROTECTIVE_SHADOWS(HeroClass.ROGUE,null,Effect.farEva),
    MYSTICAL_MEAL(HeroClass.ROGUE,null,Effect.move),
    INSCRIBED_STEALTH(HeroClass.ROGUE,null,Effect.farEva),
    WIDE_SEARCH(HeroClass.ROGUE,null,Effect.farAcc),
    ROGUES_FORESIGHT(HeroClass.ROGUE,null,Effect.farAcc),
    ENHANCED_RINGS(HeroClass.ROGUE,null,Effect.farAtk),
    LIGHT_CLOAK(HeroClass.ROGUE,null,Effect.move),
    NATURES_BOUNTY(HeroClass.HUNTRESS,null,Effect.rangeAcc),
    SURVIVALISTS_INTUITION(HeroClass.HUNTRESS,null,Effect.rangeAcc),
    NATURES_AID(HeroClass.HUNTRESS,null,Effect.guardEva),
    INVIGORATING_MEAL(HeroClass.HUNTRESS,null,Effect.move),
    LIQUID_NATURE(HeroClass.HUNTRESS,null,Effect.frostTime),
    REJUVENATING_STEPS(HeroClass.HUNTRESS,null,Effect.move),
    DURABLE_PROJECTILES(HeroClass.HUNTRESS,null,Effect.rangeAtk),
    POINT_BLANK(HeroClass.HUNTRESS,null,Effect.meleeAcc),
    SEER_SHOT(HeroClass.HUNTRESS,null,Effect.rangeAcc),
    STRENGTHENING_MEAL(HeroClass.DUELIST,null,Effect.meleeAtk),
    ADVENTURERS_INTUITION(HeroClass.DUELIST,null,Effect.meleeAcc),
    FOCUSED_MEAL(HeroClass.DUELIST,null,Effect.meleeAcc),
    LIQUID_AGILITY(HeroClass.DUELIST,null,Effect.eva),
    WEAPON_RECHARGING(HeroClass.DUELIST,null,Effect.meleeAtk),
    LETHAL_HASTE(HeroClass.DUELIST,null,Effect.move),
    SWIFT_EQUIP(HeroClass.DUELIST,null,Effect.move),
    PRECISE_ASSAULT(HeroClass.DUELIST,null,Effect.meleeAcc),
    DEADLY_FOLLOWUP(HeroClass.DUELIST,null,Effect.meleeAtk),
    SATIATED_SPELLS(HeroClass.CLERIC,null,Effect.guardEva),
    HOLY_INTUITION(HeroClass.CLERIC,null,Effect.guardAcc),
    SEARING_LIGHT(HeroClass.CLERIC,null,Effect.rangeAcc),
    ENLIGHTENING_MEAL(HeroClass.CLERIC,null,Effect.repair),
    RECALL_INSCRIPTION(HeroClass.CLERIC,null,Effect.repair),
    SUNRAY(HeroClass.CLERIC,null,Effect.rangeAtk),
    DIVINE_SENSE(HeroClass.CLERIC,null,Effect.guardAcc),
    CLEANSE(HeroClass.CLERIC,null,Effect.guardEva),
    LIGHT_READING(HeroClass.CLERIC,null,Effect.repair),
    ENDLESS_RAGE(HeroClass.WARRIOR,HeroSubClass.BERSERKER,Effect.lowAtk),
    DEATHLESS_FURY(HeroClass.WARRIOR,HeroSubClass.BERSERKER,Effect.lowEva),
    ENRAGED_CATALYST(HeroClass.WARRIOR,HeroSubClass.BERSERKER,Effect.meleeAcc),
    CLEAVE(HeroClass.WARRIOR,HeroSubClass.GLADIATOR,Effect.meleeAtk),
    LETHAL_DEFENSE(HeroClass.WARRIOR,HeroSubClass.GLADIATOR,Effect.guardEva),
    ENHANCED_COMBO(HeroClass.WARRIOR,HeroSubClass.GLADIATOR,Effect.meleeAcc),
    EMPOWERED_STRIKE(HeroClass.MAGE,HeroSubClass.BATTLEMAGE,Effect.frostAtk),
    MYSTICAL_CHARGE(HeroClass.MAGE,HeroSubClass.BATTLEMAGE,Effect.frostTime),
    EXCESS_CHARGE(HeroClass.MAGE,HeroSubClass.BATTLEMAGE,Effect.guardEva),
    SOUL_EATER(HeroClass.MAGE,HeroSubClass.WARLOCK,Effect.lowEva),
    SOUL_SIPHON(HeroClass.MAGE,HeroSubClass.WARLOCK,Effect.frostAtk),
    NECROMANCERS_MINIONS(HeroClass.MAGE,HeroSubClass.WARLOCK,Effect.frostTime),
    ENHANCED_LETHALITY(HeroClass.ROGUE,HeroSubClass.ASSASSIN,Effect.farAtk),
    ASSASSINS_REACH(HeroClass.ROGUE,HeroSubClass.ASSASSIN,Effect.farAcc),
    BOUNTY_HUNTER(HeroClass.ROGUE,HeroSubClass.ASSASSIN,Effect.farEva),
    EVASIVE_ARMOR(HeroClass.ROGUE,HeroSubClass.FREERUNNER,Effect.farEva),
    PROJECTILE_MOMENTUM(HeroClass.ROGUE,HeroSubClass.FREERUNNER,Effect.rangeAcc),
    SPEEDY_STEALTH(HeroClass.ROGUE,HeroSubClass.FREERUNNER,Effect.move),
    FARSIGHT(HeroClass.HUNTRESS,HeroSubClass.SNIPER,Effect.rangeAcc),
    SHARED_ENCHANTMENT(HeroClass.HUNTRESS,HeroSubClass.SNIPER,Effect.rangeAtk),
    SHARED_UPGRADES(HeroClass.HUNTRESS,HeroSubClass.SNIPER,Effect.rangeAtk),
    DURABLE_TIPS(HeroClass.HUNTRESS,HeroSubClass.WARDEN,Effect.frostTime),
    BARKSKIN(HeroClass.HUNTRESS,HeroSubClass.WARDEN,Effect.guardEva),
    SHIELDING_DEW(HeroClass.HUNTRESS,HeroSubClass.WARDEN,Effect.repair),
    VARIED_CHARGE(HeroClass.DUELIST,HeroSubClass.CHAMPION,Effect.meleeAcc),
    TWIN_UPGRADES(HeroClass.DUELIST,HeroSubClass.CHAMPION,Effect.meleeAtk),
    COMBINED_LETHALITY(HeroClass.DUELIST,HeroSubClass.CHAMPION,Effect.meleeAtk),
    UNENCUMBERED_SPIRIT(HeroClass.DUELIST,HeroSubClass.MONK,Effect.eva),
    MONASTIC_VIGOR(HeroClass.DUELIST,HeroSubClass.MONK,Effect.move),
    COMBINED_ENERGY(HeroClass.DUELIST,HeroSubClass.MONK,Effect.meleeAtk),
    HOLY_LANCE(HeroClass.CLERIC,HeroSubClass.PRIEST,Effect.rangeAtk),
    HALLOWED_GROUND(HeroClass.CLERIC,HeroSubClass.PRIEST,Effect.repair),
    MNEMONIC_PRAYER(HeroClass.CLERIC,HeroSubClass.PRIEST,Effect.guardAcc),
    LAY_ON_HANDS(HeroClass.CLERIC,HeroSubClass.PALADIN,Effect.repair),
    AURA_OF_PROTECTION(HeroClass.CLERIC,HeroSubClass.PALADIN,Effect.guardEva),
    WALL_OF_LIGHT(HeroClass.CLERIC,HeroSubClass.PALADIN,Effect.guardAcc);
    public enum Effect {
        guardEva("près du pylône (2 cases), +1 au score d'esquive par point contre les assaillants"),
        guardAcc("près du pylône (2 cases), +1 au score de précision par point contre les assaillants"),
        guardAtk("près du pylône (2 cases), +1 dégât de mêlée par point contre les assaillants"),
        repair("+1 PV restauré par point lors d'une réparation du pylône"),
        rangeAcc("+1 au score de précision par point sur les attaques à distance contre les assaillants"),
        frostAtk("+1 dégât par point contre les assaillants sous le givre des runes"),
        acc("+1 au score de précision par point contre les assaillants"),
        eva("+1 au score d'esquive par point contre les assaillants"),
        frostTime("+1 tour de givre des runes par point"),
        lowAtk("+1 dégât par point contre les assaillants si vos PV sont au plus à la moitié"),
        move("+2 % de vitesse par point dans un rayon de 5 cases du pylône pendant les vagues"),
        farAcc("+1 au score de précision par point contre les assaillants à plus de 2 cases du pylône"),
        farEva("+1 au score d'esquive par point contre les assaillants lorsque vous êtes à plus de 2 cases du pylône"),
        farAtk("+1 dégât par point contre les assaillants à plus de 2 cases du pylône"),
        rangeAtk("+1 dégât par point sur les attaques à distance contre les assaillants"),
        meleeAcc("+1 au score de précision par point sur les attaques de mêlée contre les assaillants"),
        meleeAtk("+1 dégât par point sur les attaques de mêlée contre les assaillants"),
        lowEva("+1 au score d'esquive par point contre les assaillants si vos PV sont au plus à la moitié");
        final String text;
        Effect(String text){this.text=text;}
    }
    final HeroClass owner;
    final HeroSubClass subclass;
    final Effect effect;
    final Talent talent;
    DefenseTalentBonus(HeroClass owner,HeroSubClass subclass,Effect effect){
        this.owner=owner;this.subclass=subclass;this.effect=effect;talent=Talent.valueOf(name());
    }
    public static String extra(Talent talent){
        for(DefenseTalentBonus bonus:values())if(bonus.talent==talent)return "Salle du pylône : "+bonus.effect.text+".";
        return "";
    }
    public static int points(Hero hero,Effect effect){
        if(hero==null)return 0;
        int n=0;
        for(DefenseTalentBonus bonus:values())if(bonus.effect==effect&&hero.heroClass==bonus.owner&&(bonus.subclass==null||hero.subClass==bonus.subclass))n+=Math.max(0,Math.min(bonus.talent.maxPoints(),hero.pointsInTalent(bonus.talent)));
        return n;
    }
}
