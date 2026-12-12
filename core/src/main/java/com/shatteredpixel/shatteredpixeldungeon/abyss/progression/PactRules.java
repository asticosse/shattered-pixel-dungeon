/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.progression;
import java.util.UUID;
public final class PactRules {
    private PactRules() {}
    public static boolean offered(String runId, boolean used) {
        if (used || runId==null || runId.isEmpty()) return false;
        try { return Math.floorMod(UUID.fromString(runId).getLeastSignificantBits(),100L)<15; }
        catch (IllegalArgumentException ex) { return false; }
    }
    public static int reducedHealth(int health) { return Math.max(1, (int)((long)health*3/4)); }
}
