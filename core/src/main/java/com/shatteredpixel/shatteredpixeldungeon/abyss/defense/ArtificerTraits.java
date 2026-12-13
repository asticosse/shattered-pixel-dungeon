/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import static com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.*;
public final class ArtificerTraits {
    private ArtificerTraits(){}
    private static int p(Talent t){return Dungeon.hero==null?0:Dungeon.hero.pointsInTalent(t);}
    private static boolean sapper(){return Dungeon.hero!=null&&Dungeon.hero.subClass==HeroSubClass.SAPPER;}
    public static int damage(int kind){return ArtificerRules.damage(TrapRules.damage(kind),p(TRAP_POWER),p(SAPPER_FORCE),sapper());}
    public static int range(int kind){return ArtificerRules.range(TrapRules.range(kind),p(TRAP_SIGHT),p(SAPPER_SWEEP));}
    public static int frost(){return ArtificerRules.frost(2,p(TRAP_FROST),p(SAPPER_SNARE));}
    public static int targets(int kind){return ArtificerRules.targets(TrapRules.targets(kind),p(TRAP_ARC));}
    public static int capacity(){return ArtificerRules.capacity(p(TRAP_CAPACITY));}
    public static int cooldown(){return ArtificerRules.cooldown(p(TRAP_CYCLE),p(MECH_CYCLE));}
    public static int incoming(int damage){return ArtificerRules.incoming(damage,p(TRAP_PLATING),p(MECH_PLATING));}
    public static float placement(){return ArtificerRules.actionTime(p(TRAP_SPEED),0);}
    public static float recovery(){return ArtificerRules.actionTime(p(TRAP_RECLAIM),p(MECH_RECLAIM));}
    public static int heroDamage(Hero h){return h.pointsInTalent(IRON_HAND);}
    public static int heroEvasion(Hero h){return h.pointsInTalent(IRON_STEP);}
}
