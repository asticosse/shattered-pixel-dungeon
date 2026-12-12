/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import java.util.ArrayList;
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
    private DefenseBudget budget = new DefenseBudget();
    {
        spriteClass = SentrySprite.Red.class;
        HP = HT = WaveState.MAX_HP;
        properties.add(Property.IMMOVABLE);
        properties.add(Property.INORGANIC);
    }

    public void configure(int a, int b) { spawnA = a; spawnB = b; budget = new DefenseBudget(5 + (Dungeon.hero != null && Dungeon.hero.abyssCampReserve ? 1 : 0)); }
    public boolean collectMaterial(int amount) { return budget.collect(amount); }
    @Override public String name() { return "Levier du relais"; }
    @Override public String description() { return "Préparez vos constructions, puis activez la défense des escaliers. Trois vagues à repousser."; }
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
        if (ch != Dungeon.hero || Dungeon.level.abyssRelay == null) return true;
        Game.runOnRenderThread(new com.watabou.utils.Callback() {
            @Override public void call() { openMenu(); }
        });
        return true;
    }

    private boolean available() {
        return Dungeon.level != null && Dungeon.hero != null && Dungeon.hero.isAlive()
                && Dungeon.hero.ready && Dungeon.level.mobs.contains(this)
                && Dungeon.level.adjacent(Dungeon.hero.pos, pos) && Dungeon.level.abyssRelay != null;
    }

    private void openMenu() {
        if (!available()) return;
        WaveState s = Dungeon.level.abyssRelay;
        if (s.phase() == WaveState.Phase.VICTORY) {
            GLog.i("Défense réussie : les escaliers sont ouverts.");
            return;
        }
        String launch = s.phase() == WaveState.Phase.DEFEAT ? "Recommencer" : "Lancer les vagues";
        String status = "Matériaux : " + budget.remaining() + "/" + budget.total() + ". Relais : " + s.relayHp()
                + "/30 PV. Vague : " + s.wave() + "/3. Ennemis : " + (s.pending()+s.activeCount())
                + ". Chaque construction consomme un tour.";
        GameScene.show(new WndOptions("Défense du relais", status,
                launch, "Baliste — 5", "Rune de givre — 3", "Fermer") {
            @Override protected boolean enabled(int index) {
                if (index == 0) return ExitDefenseRules.canPull(s);
                if (index == 1) return budget.remaining() >= DefenseBudget.Kind.BALLISTA.cost;
                if (index == 2) return budget.remaining() >= DefenseBudget.Kind.FROST.cost;
                return true;
            }
            @Override protected void onSelect(int index) {
                if (!available()) return;
                if (index == 0) launch();
                else if (index == 1) selectBuild(DefenseBudget.Kind.BALLISTA);
                else if (index == 2) selectBuild(DefenseBudget.Kind.FROST);
            }
        });
    }

    private void launch() {
        if (!available()) return;
        WaveState s = Dungeon.level.abyssRelay;
        if (!ExitDefenseRules.canPull(s)) return;
        if (s.phase() == WaveState.Phase.DEFEAT) {
            clearInvaders();
            Dungeon.level.abyssRelay = s = new WaveState();
            HP = HT = WaveState.MAX_HP;
            alternate = false;
        }
        if (s.startWave()) {
            GLog.i("Défense lancée : vague 1/3.");
            Dungeon.hero.spendAndNext(1f);
        }
    }

    private void selectBuild(final DefenseBudget.Kind kind) {
        GameScene.selectCell(new CellSelector.Listener() {
            @Override public String prompt() { return "Choisissez une case libre dans la salle."; }
            @Override public void onSelect(Integer cell) {
                if (cell == null || !available()) return;
                if (!validBuild(cell, kind)) {
                    GLog.w("Placement refusé : case réservée, occupée, inaccessible ou passage bloqué.");
                    return;
                }
                String details = kind == DefenseBudget.Kind.BALLISTA
                        ? "Baliste : 4 dégâts par tour, portée 4 cases, ligne de tir dégagée. Bloque le passage."
                        : "Rune : ralentit les assaillants dans un rayon d'une case. Traversable.";
                GameScene.show(new WndOptions("Confirmer la construction",
                        details + " Coût : " + kind.cost + ". Après achat : " + (budget.remaining()-kind.cost) + " matériaux.",
                        "Construire", "Annuler") {
                    @Override protected void onSelect(int index) {
                        if (index == 0) build(cell, kind);
                    }
                });
            }
        });
    }

    private boolean validBuild(int cell, DefenseBudget.Kind kind) {
        if (!available() || !budget.canBuild(cell, kind)
                || Dungeon.level.abyssRelay.phase() == WaveState.Phase.VICTORY) return false;
        Level l = Dungeon.level;
        if (!l.insideMap(cell) || !l.heroFOV[cell] || Actor.findChar(cell) != null
                || l.heaps.get(cell) != null || l.traps.get(cell) != null || l.plants.get(cell) != null) return false;
        int terrain = l.map[cell];
        if (terrain != Terrain.EMPTY_SP && terrain != Terrain.EMPTY && terrain != Terrain.EMPTY_DECO) return false;
        int w = l.width(), h = l.height(), exit = l.exit();
        if (!l.insideMap(spawnA) || !l.insideMap(spawnB) || !l.insideMap(exit)) return false;
        int left = Math.min(spawnA % w, spawnB % w), right = Math.max(spawnA % w, spawnB % w);
        int top = spawnA / w, bottom = exit / w + 1;
        int x = cell % w, y = cell / w;
        if (x <= left || x >= right || y <= top || y >= bottom || cell == exit || cell == pos) return false;
        boolean[] floor = new boolean[l.length()], occupied = new boolean[l.length()], blocking = new boolean[l.length()];
        ArrayList<Integer> required = new ArrayList<>();
        for (int yy=top; yy<=bottom; yy++) for (int xx=left; xx<=right; xx++) {
            int c = yy*w+xx;
            if (!l.insideMap(c)) return false;
            floor[c] = l.passable[c] && !l.pit[c] && !l.solid[c];
            DefenseBudget.Kind built = budget.kindAt(c);
            if (built != null) {
                occupied[c] = true;
                blocking[c] = built.blocks;
                floor[c] = true;
            }
            if (floor[c] && !blocking[c] && (xx==left || xx==right || yy==top || yy==bottom)) required.add(c);
        }
        required.add(spawnA); required.add(spawnB); required.add(exit);
        for (Char ch : Actor.chars()) {
            if (ch.pos >= 0 && ch.pos < floor.length && floor[ch.pos] && ch.pos != pos) required.add(ch.pos);
        }
        int[] targets = new int[required.size()];
        for (int i=0;i<targets.length;i++) targets[i]=required.get(i);
        return PlacementRules.canPlace(w,h,floor,occupied,blocking,targets,pos,cell,kind.blocks);
    }

    private void build(int cell, DefenseBudget.Kind kind) {
        if (!validBuild(cell, kind) || !budget.build(cell, kind)) {
            GLog.w("Construction impossible : les conditions ont changé.");
            return;
        }
        Level.set(cell, kind.blocks ? Terrain.STATUE_SP : Terrain.PEDESTAL);
        GameScene.updateMap(cell);
        GLog.i("Construction terminée. Matériaux restants : %d.", budget.remaining());
        Dungeon.hero.spendAndNext(1f);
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
                    fireDefenses();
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

    private void fireDefenses() {
        for (int cell : budget.cells()) {
            if (Dungeon.level.abyssRelay.phase() != WaveState.Phase.ACTIVE) break;
            if (!Dungeon.level.insideMap(cell)) continue;
            DefenseBudget.Kind kind = budget.kindAt(cell);
            if (kind == DefenseBudget.Kind.BALLISTA && Dungeon.level.map[cell] == Terrain.STATUE_SP) {
                RelayInvader target = null;
                int best = 5;
                for (Mob mob : Dungeon.level.mobs) {
                    if (!(mob instanceof RelayInvader) || !mob.isAlive()) continue;
                    int distance = Dungeon.level.distance(cell, mob.pos);
                    if (distance > 4 || distance > best) continue;
                    if (new Ballistica(cell, mob.pos, Ballistica.PROJECTILE).collisionPos != mob.pos) continue;
                    if (target == null || distance < best || mob.id() < target.id()) {
                        best = distance;
                        target = (RelayInvader) mob;
                    }
                }
                if (target != null) target.damage(4, this);
            } else if (kind == DefenseBudget.Kind.FROST && Dungeon.level.map[cell] == Terrain.PEDESTAL) {
                for (Mob mob : Dungeon.level.mobs) {
                    if (mob instanceof RelayInvader && mob.isAlive() && Dungeon.level.distance(cell, mob.pos) <= 1)
                        Buff.prolong(mob, Slow.class, 2f);
                }
            }
        }
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("abyss_spawn_a", spawnA);
        bundle.put("abyss_spawn_b", spawnB);
        bundle.put("abyss_alternate", alternate);
        bundle.put("abyss_builds", budget.encode());
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        spawnA = bundle.contains("abyss_spawn_a") ? bundle.getInt("abyss_spawn_a") : -1;
        spawnB = bundle.contains("abyss_spawn_b") ? bundle.getInt("abyss_spawn_b") : -1;
        alternate = bundle.getBoolean("abyss_alternate");
        budget = bundle.contains("abyss_builds") ? DefenseBudget.decode(bundle.getString("abyss_builds")) : new DefenseBudget();
    }
}
