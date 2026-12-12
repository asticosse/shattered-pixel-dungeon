/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
/** Separately identifiable tower slow. It never stacks with ordinary Slow. */
public class RelayFrost extends Slow {
    { announced=false; }
    @Override public String toString(){return "Givre du relais";}
    @Override public String desc(){return "Les runes ralentissent les actions. L'effet cesse si le pylône est détruit.";}
}
