// Les Abysses · 2026-12-16 · SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.Region;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;

/** The main process may open the report but never applies a test configuration. */
public final class Laboratory {
    private Laboratory() {}
    private static final String[] AREAS = {"Égouts", "Prison", "Grottes", "Cité", "Salles démoniaques"};
    private static final int[] FLOORS = {1, 6, 11, 16, 21};
    private static final String[] BOSSES = {"Goo · 5", "Tengu · 10", "DM-300 · 15", "Roi nain · 20", "Yog · 25"};
    private static final String[] KITS = {"Initial", "Renforcé +3", "Expert +8"};
    private static final int[] BONUS = {0, 3, 8};
    private static volatile boolean protection;
    private static int depth = 1, kit;
    private static long seed = 1;
    private static HeroClass hero = HeroClass.WARRIOR;
    public static volatile LabReport report = new LabReport();

    public static void newRun() {
        if (enabled()) report = new LabReport();
    }

    public static boolean enabled() {
        return Game.platform != null && Game.platform.supportsLaboratory();
    }

    public static boolean active() {
        return enabled() && Game.platform.inLaboratory();
    }

    public static boolean protectedHero() { return protection && active(); }
    public static int startingDepth() { return active() ? depth : 1; }

    /** Called only by the new-game path, after the normal class loadout is ready. */
    public static void equip(Hero h) {
        if (!active() || kit == 0) return;
        int n = BONUS[kit];
        if (h.belongings.weapon != null) h.belongings.weapon.level(n);
        if (h.belongings.armor != null) h.belongings.armor.level(n);
        h.STR += n;
    }

    private static String area(int floor, int branch) {
        Region region = Region.at(floor, branch);
        return (region == Region.NONE ? "Annexe" : AREAS[region.splash-1]) + " · " + floor;
    }

    private static String destination() {
        return depth % 5 == 0 ? BOSSES[depth/5-1] : area(depth, 0);
    }

    private static void launch() {
        if (!active()) return;
        GamesInProgress.curSlot = 1; // Android's laboratory cache root only
        GamesInProgress.selectedClass = hero;
        GamesInProgress.randomizedClass = false;
        Dungeon.hero = null;
        Dungeon.level = null;
        Dungeon.daily = Dungeon.dailyReplay = false;
        SPDSettings.challenges(0);
        SPDSettings.intro(false);
        SPDSettings.zoom(0);
        Dungeon.seed = seed;
        Dungeon.customSeedText = DungeonSeed.convertToCode(seed);
        ActionIndicator.clearAction();
        InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
        Game.switchScene(InterlevelScene.class);
    }

    private interface Choice { void pick(int index); }

    private static void options(String title, String info, Choice action, String... labels) {
        Game.scene().add(new WndOptions(title, info, labels) {
            @Override protected void onSelect(int i) { action.pick(i); }
            @Override public void onBackPressed() {
                hide();
                if (title.equals("Laboratoire")) Game.instance.finish();
                else configure();
            }
        });
    }

    public static void configure() {
        if (!active()) return;
        String config = hero.title() + " · " + KITS[kit] + "\nGraine " + seed
            + (protection ? " · invincible" : " · dégâts actifs");
        options("Laboratoire", config, i -> {
            switch (i) {
                case 0: launch(); break;
                case 1: destinationMenu(); break;
                case 2: character(); break;
                case 3: seedMenu(); break;
                default: Game.instance.finish();
            }
        }, "Jouer · " + destination(), "Régions et boss", "Héros et équipement",
            "Graine de la carte", "Retour au jeu normal");
    }

    private static void destinationMenu() {
        options("Destination", "Chaque essai commence avec un nouveau héros.", i -> {
            if (i == 2) { configure(); return; }
            options(i == 0 ? "Régions" : "Boss", "Choisis le point de départ.", choice -> {
                depth = i == 0 ? FLOORS[choice] : (choice+1)*5;
                configure();
            }, i == 0 ? AREAS : BOSSES);
        }, "Régions", "Boss", "Retour");
    }

    private static void character() {
        options("Personnage", "Le renfort augmente la force, l’arme et l’armure de départ.", i -> {
            switch (i) {
                case 0: heroes(0); break;
                case 1: options("Équipement", "Bonus de départ", k -> { kit = k; character(); }, KITS); break;
                case 2: protection = !protection; character(); break;
                default: configure();
            }
        }, hero.title(), KITS[kit], protection ? "Invincibilité · oui" : "Invincibilité · non", "Retour");
    }

    private static void heroes(int offset) {
        HeroClass[] classes = HeroClass.values();
        int n = Math.min(4, classes.length-offset);
        String[] names = new String[n+1];
        for (int i=0;i<n;i++) names[i] = classes[offset+i].title();
        names[n] = offset == 0 ? "Autres héros" : "Précédents";
        options("Héros", "Choisis ta classe.", k -> {
            if (k == n) heroes(offset == 0 ? n : 0);
            else { hero = classes[offset+k]; character(); }
        }, names);
    }

    private static void seedMenu() {
        options("Graine", "Même version et même graine pour comparer deux essais.", i -> {
            if (i == 0) {
                Game.scene().add(new WndTextInput("Graine numérique", "De 0 à " + (DungeonSeed.TOTAL_SEEDS-1),
                        Long.toString(seed), 13, false, "Utiliser", "Annuler") {
                    @Override public void onSelect(boolean ok, String value) {
                        if (ok) {
                            long n;
                            try { n = Long.parseLong(value.trim()); } catch (NumberFormatException e) { n = -1; }
                            if (n < 0 || n >= DungeonSeed.TOTAL_SEEDS) {
                                options("Graine invalide", "La valeur précédente est conservée.", k -> seedMenu(), "Corriger");
                                return;
                            }
                            seed = n;
                        }
                        configure();
                    }
                });
            } else {
                if (i == 1) seed = 1;
                if (i == 2) seed = DungeonSeed.randomSeed();
                configure();
            }
        }, "Saisir un numéro", "Témoin · 1", "Tirer une graine", "Retour");
    }

    private static String position() {
        int p = Dungeon.hero.pos, w = Dungeon.level.width();
        return area(Dungeon.depth, Dungeon.branch) + " · case " + p + " (" + p%w + ", " + p/w
            + ") · zoom " + Camera.main.zoom;
    }

    public static String details() {
        Hero h = Dungeon.hero;
        return "Les Abysses · " + Game.version + " (" + Game.versionCode + ")"
            + "\n" + (active() ? "Laboratoire · départ " + destination() + " · " + KITS[kit]
                + (protection ? " · invincible" : "") : "Partie normale")
            + "\n" + position() + " · branche " + Dungeon.branch
            + "\nGraine " + Dungeon.seed + " · " + h.heroClass.title() + " niv. " + h.lvl
            + "\nSurface " + Game.width + " × " + Game.height + "\n" + report.results();
    }

    public static void controls() {
        if (!active()) return;
        GameScene.show(new WndOptions("Essai · " + destination(), "Graine " + seed,
                "Rapport et mesure", "Vue et zoom", protection ? "Rétablir les dégâts" : "Activer l’invincibilité",
                "Rejouer ce départ", "Changer d’essai") {
            @Override protected void onSelect(int i) {
                switch (i) {
                    case 0: diagnostics(); break;
                    case 1: view(); break;
                    case 2: protection = !protection; break;
                    case 3: replay = true; Game.switchScene(TitleScene.class); break;
                    default: Game.switchScene(TitleScene.class);
                }
            }
        });
    }

    private static boolean replay;
    public static void enter() {
        if (replay) { replay = false; launch(); }
        else configure();
    }

    private static void view() {
        GameScene.show(new WndOptions("Cadrage", "Zoom " + Camera.main.zoom + ". Pour rétablir les commandes, touche le bord de l’écran ou utilise Retour.",
                "Rapprocher", "Éloigner", "Zoom initial", "Capture sans interface", "Masquer les commandes") {
            @Override protected void onSelect(int i) {
                if (i == 4) { GameScene.cleanView(); return; }
                if (i == 3) { GameScene.requestReport(true, true); return; }
                float z = i == 2 ? PixelScene.defaultZoom : Camera.main.zoom + (i == 0 ? 1 : -1);
                GameScene.labZoom(z);
            }
        });
    }

    public static void diagnostics() {
        if (!enabled()) return;
        GameScene.show(new WndOptions("Rapport de test", "Mesure sans vidéo. Les pauses et menus sont exclus. Relis le rapport avant tout partage.",
                report.running() ? "Arrêter la mesure" : "Mesurer pendant 90 s",
                "Rapport texte", "Rapport avec capture", "Annuler") {
            @Override protected void onSelect(int i) {
                if (i == 0) {
                    if (report.running()) report.stop();
                    else report.start(position());
                } else if (i == 1 || i == 2) GameScene.requestReport(false, i == 2);
            }
        });
    }
}
