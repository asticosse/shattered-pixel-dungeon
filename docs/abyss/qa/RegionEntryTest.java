// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.Set;

/** Entrances are visual region boundaries, not loot or boss bands. */
public final class RegionEntryTest {
    public static void main(String[] args) {
        Set<Integer> entrances = Set.of(1, 6, 7, 16, 21);
        int checks = 0;
        for (int d = 0; d <= 26; d++) {
            for (int branch = 0; branch <= 2; branch++) {
                boolean entrance = branch == 0 && entrances.contains(d);
                if (Region.isEntrance(d, branch) != entrance)
                    throw new AssertionError("Wrong entrance: " + d + "/" + branch);
                checks++;
                for (int deepest = 0; deepest <= 26; deepest++) {
                    boolean expected = entrance && d > deepest;
                    if (Region.shouldIntroduce(d, branch, deepest) != expected)
                        throw new AssertionError("Wrong introduction: " + d + "/" + branch + " deepest=" + deepest);
                    checks++;
                }
            }
        }
        System.out.println("OK " + checks + " region entrance / first visit checks");
    }
}
