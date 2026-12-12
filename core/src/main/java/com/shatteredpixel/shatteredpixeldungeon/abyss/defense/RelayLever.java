/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SentrySprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/** Lever and relay share a placeholder sprite. The existing Actor scheduler owns time. */
public class RelayLever extends NPC {
    private int spawnA = -1, spawnB = -1;
    private boolean alternate;
    {
        spriteClass = SentrySprite.Red.class;
        HP = HT = WaveState.MAX_HP;
        properties.add(Property.IMMOVABLE);
        properties.add(Property.INORGANIC);
    }

    public void configure(int a, int b) { spawnA = a; spawnB = b; }
    @Override public String name() { return "Levier du relais"; }
    @Override public String description() { return "Active la défense des escaliers. Trois vagues à repousser. Une défense automatique de test aide le héros."; }
    @Override public boolean reset() { return true; }
    @Override public float spawningWeight() { return 0; }
    @Override public boolean add(Buff buff) { return false; }
    @Override public int defenseSkill(Char enemy) { return 0; }
    @Override public int drRoll() { return 0; }
    @Override public boolean isInvulnerable(Class effect) { return effect == null || !RelayInvader.class.isAssignableFrom(effect); }

    @Override public void damage(int amount, Object source) {
        WaveState s = Dungeon.level.abyssRelay;
        if (s == null || !(source instanceof RelayInvader) || amount <= 0) return;
        if (s.damageRelay(amount)) {
            HP = Math.max(1, s.relayHp());
            if (s.phase() == WaveState.Phase.DEFEAT) GLog.w("Relais détruit. Réactivez le levier pour recommencer.");
        }
    }

    @Override public boolean interact(Char ch) {
        if (!(ch instanceof Hero)) return true;
        WaveState s = Dungeon.level.abyssRelay;
        if (s == null) return true;
        if (ExitDefenseRules.canPull(s)) {
            if (s.phase() == WaveState.Phase.DEFEAT) {
                clearInvaders();
                Dungeon.level.abyssRelay = s = new WaveState();
                HP = HT = WaveState.MAX_HP;
                alternate = false;
            }
            s.startWave();
            GLog.i("Défense lancée : vague 1/3.");
            ((Hero) ch).spendAndNext(1f);
            return false;
        }
        if (s.phase() == WaveState.Phase.VICTORY) GLog.i("Défense réussie : les escaliers sont ouverts.");
        else GLog.i("Vague %d/3 — relais %d/%d PV — ennemis restants : %d.", s.wave(), s.relayHp(), WaveState.MAX_HP, s.pending()+s.activeCount());
        return true;
    }

    private void clearInvaders() {
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof RelayInvader) {
                mob.alignment = Alignment.NEUTRAL;
                mob.die(this);
            }
        }
    }

    @Override protected boolean act() {
        WaveState s = Dungeon.level.abyssRelay;
        if (s != null) {
            HP = Math.max(1, s.relayHp());
            if (s.phase() == WaveState.Phase.DEFEAT) clearInvaders();
            else {
                // A transformed/removed actor must not leave the exit permanently locked.
                if (s.phase() == WaveState.Phase.ACTIVE) {
                    for (int id : s.snapshot().activeIds()) {
                        Actor actor = Actor.findById(id);
                        if (!(actor instanceof RelayInvader) || !Dungeon.level.mobs.contains(actor) || !((RelayInvader)actor).isAlive()) s.removeEnemy(id);
                    }
                }
                if (ExitDefenseRules.autoNext(s)) {
                    s.startWave();
                    GLog.i("Vague %d/3.", s.wave());
                }
                if (s.phase() == WaveState.Phase.ACTIVE) {
                    if (s.tick()) spawn(s);
                    supportShot();
                }
            }
        }
        spend(TICK);
        return true;
    }

    private boolean free(int cell) {
        return Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell] && !Dungeon.level.pit[cell] && Actor.findChar(cell) == null;
    }

    private void spawn(WaveState s) {
        int first = alternate ? spawnB : spawnA;
        int second = alternate ? spawnA : spawnB;
        int cell = free(first) ? first : (free(second) ? second : -1);
        if (cell < 0) return;
        RelayInvader mob = new RelayInvader();
        mob.pos = cell;
        GameScene.add(mob, 1f);
        if (s.spawn(mob.id())) {
            alternate = cell == spawnA;
            Dungeon.level.occupyCell(mob);
        } else {
            mob.alignment = Alignment.NEUTRAL;
            mob.die(this);
        }
    }

    /** Temporary integrated support, replaced by buildable towers in the next milestone. */
    private void supportShot() {
        RelayInvader target = null;
        int best = 5;
        for (Mob mob : Dungeon.level.mobs) {
            if (!(mob instanceof RelayInvader) || !mob.isAlive()) continue;
            int distance = Dungeon.level.distance(pos, mob.pos);
            if (distance > 4 || distance > best) continue;
            if (new Ballistica(pos, mob.pos, Ballistica.PROJECTILE).collisionPos != mob.pos) continue;
            if (target == null || distance < best || mob.id() < target.id()) {
                best = distance;
                target = (RelayInvader) mob;
            }
        }
        if (target != null) target.damage(2, this);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("abyss_spawn_a", spawnA);
        bundle.put("abyss_spawn_b", spawnB);
        bundle.put("abyss_alternate", alternate);
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        spawnA = bundle.contains("abyss_spawn_a") ? bundle.getInt("abyss_spawn_a") : -1;
        spawnB = bundle.contains("abyss_spawn_b") ? bundle.getInt("abyss_spawn_b") : -1;
        alternate = bundle.getBoolean("abyss_alternate");
    }
}
