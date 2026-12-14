// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

final class PrisonLayout {
    static final int LIGHT = 0, MEMORY = 1, GRILLE = 2;

    static boolean floor(int t) {
        return t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.SECRET_TRAP;
    }

    private static boolean front(int[] map, int i, int width) {
        int t = map[i];
        return (t == Terrain.WALL || t == Terrain.WALL_DECO || t == Terrain.SECRET_DOOR)
                && i + width < map.length && floor(map[i + width]);
    }

    static int frame(int layer, int[] map, int w, int i, boolean visible, boolean visited) {
        int x = i % w, y = i / w;
        if (layer == GRILLE) {
            // Fixed three-cell spans never cross a row, a doorway or a special tile.
            int first = i - x % 3;
            if (first % w + 2 >= w) return -1;
            for (int j = first; j < first + 3; j++) if (!front(map, j, w)) return -1;
            return x % 3;
        }
        if (!floor(map[i])) return -1;
        if ((layer == MEMORY) != (visited && !visible)) return -1;
        return x % 11 + 11 * (y % 11);
    }
}
