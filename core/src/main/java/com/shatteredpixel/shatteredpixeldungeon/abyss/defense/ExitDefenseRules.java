/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

/** Policy for the first-floor vertical slice, independent of engine rendering. */
public final class ExitDefenseRules {
    private ExitDefenseRules() {}
    public static boolean prototypeFloor(int depth, int branch, boolean daily, boolean replay) {
        return depth >= 1 && depth <= 24 && depth%5!=0 && branch == 0 && !daily && !replay;
    }
    public static boolean canDescend(WaveState state) {
        return true; // Optional encounter never gates progression.
    }
    public static boolean canTravel(WaveState state,int depth,int destinationDepth) {
        return true;
    }
    public static boolean canPull(WaveState state) {
        return state != null && state.intact() && state.phase() == WaveState.Phase.PREPARATION && state.wave() == 0;
    }
    public static boolean autoNext(WaveState state) {
        return state != null && !state.isArena() && state.intact() && state.phase() == WaveState.Phase.PREPARATION && state.wave() > 0;
    }
}
