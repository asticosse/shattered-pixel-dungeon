/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/** Prototype wave enemy using the engine's existing movement and combat. */
public class RelayInvader extends Mob {
    {
        spriteClass = RatSprite.class;
        HP = HT = 6;
        defenseSkill = 2;
        EXP = 0;
        maxLvl = 0;
        state = HUNTING;
    }
    public static class Swift extends RelayInvader {
        { spriteClass=com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite.class; HP=HT=5; baseSpeed=1.5f; }
        @Override public String name(){return "Assaillant rapide";}
        @Override public String description(){return "Plus rapide, mais fragile. Les runes de givre ralentissent sa progression.";}
    }
    public static class Guard extends RelayInvader {
        { spriteClass=com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite.class; HP=HT=10; baseSpeed=0.8f; }
        @Override public int damageRoll(){return 3;}
        @Override public String name(){return "Assaillant lourd";}
        @Override public String description(){return "Plus résistant et plus dangereux au contact, mais lent.";}
    }
    @Override public String name() { return "Assaillant du relais"; }
    @Override public String description() { return "Cherche à détruire le relais et attaque le héros à proximité."; }
    @Override public int damageRoll() { return 2; }
    @Override public int attackSkill(Char target) { return 8; }
    @Override public float spawningWeight() { return 0; }
    @Override public boolean reset() { return true; }
    @Override public void rollToDropLoot() { /* No farming wave loot. */ }

    @Override protected Char chooseEnemy() {
        WaveState wave=Dungeon.level.abyssRelay;
        if(wave!=null&&!wave.intact()&&Dungeon.hero!=null&&Dungeon.hero.isAlive()){
            target=Dungeon.hero.pos;state=HUNTING;return Dungeon.hero;
        }
        if (Dungeon.hero != null && Dungeon.hero.isAlive() && Dungeon.hero.invisible <= 0
                && Dungeon.level.adjacent(pos, Dungeon.hero.pos)) return Dungeon.hero;
        for (Mob mob : Dungeon.level.mobs) {
            if (mob instanceof RelayLever && mob.isAlive()) {
                target = mob.pos;
                if (state == WANDERING || state == SLEEPING) state = HUNTING;
                return mob;
            }
        }
        return super.chooseEnemy();
    }
    @Override public void destroy() {
        WaveState s = Dungeon.level.abyssRelay;
        boolean victory = false;
        if (s != null && s.removeEnemy(id())) victory = s.phase() == WaveState.Phase.VICTORY;
        // Relay waves are not a source of normal monster kills, badges or Monk energy.
        alignment = Alignment.NEUTRAL;
        super.destroy();
        if (victory) {
            GLog.i(s.intact()?"Troisième vague repoussée ! Les escaliers sont ouverts.":"Vagues terminées sans pylône. Escaliers ouverts, aucun coffre bonus.");
            for(Mob mob:Dungeon.level.mobs)if(mob instanceof RelayLever)((RelayLever)mob).ensureReward();
        }
    }
}
