/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import java.util.ArrayDeque;

/** Pure, side-effect-free placement validation for the relay prototype. */
public final class PlacementRules {
    private PlacementRules() { }

    /**
     * Floor includes the relay cell as the virtual endpoint. Occupied cells
     * cannot receive another defense; only blocking cells obstruct movement.
     * Four-neighbor connectivity is intentional for the first relay room.
     * The caller must additionally reject the hero and other reserved cells.
     */
    public static boolean canPlace(int width, int height, boolean[] floor,
                                   boolean[] occupied, boolean[] blocking,
                                   int[] spawns, int relay, int cell,
                                   boolean blocksMovement) {
        if (width <= 0 || height <= 0 || (long) width * height > Integer.MAX_VALUE) return false;
        int size = width * height;
        if (floor == null || occupied == null || blocking == null || spawns == null
                || floor.length != size || occupied.length != size || blocking.length != size
                || spawns.length == 0 || !valid(cell, size) || !valid(relay, size)
                || cell == relay || !floor[cell] || occupied[cell] || blocking[cell]
                || !floor[relay] || blocking[relay]) return false;
        for (int spawn : spawns) {
            if (!valid(spawn, size) || spawn == cell || spawn == relay || !floor[spawn] || blocking[spawn]) return false;
        }
        boolean[] seen = new boolean[size];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        seen[relay] = true;
        queue.add(relay);
        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            int x = current % width, y = current / width;
            if (x > 0) visit(current - 1, cell, blocksMovement, floor, blocking, seen, queue);
            if (x + 1 < width) visit(current + 1, cell, blocksMovement, floor, blocking, seen, queue);
            if (y > 0) visit(current - width, cell, blocksMovement, floor, blocking, seen, queue);
            if (y + 1 < height) visit(current + width, cell, blocksMovement, floor, blocking, seen, queue);
        }
        for (int spawn : spawns) if (!seen[spawn]) return false;
        return true;
    }

    private static boolean valid(int cell, int size) { return cell >= 0 && cell < size; }

    private static void visit(int next, int candidate, boolean blocksMovement,
                              boolean[] floor, boolean[] blocking, boolean[] seen,
                              ArrayDeque<Integer> queue) {
        if (!seen[next] && floor[next] && !blocking[next] && !(blocksMovement && next == candidate)) {
            seen[next] = true;
            queue.addLast(next);
        }
    }
}
