// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

final class PrisonLayout {
    static final int LIGHT = 0, MEMORY = 1, GRILLE = 2;

    static boolean floor(int t) {
        return t == Terrain.EMPTY || t == Terrain.EMPTY_DECO
                || t == Terrain.SECRET_TRAP || t == Terrain.TRAP || t == Terrain.INACTIVE_TRAP
                || t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS;
    }

    private static boolean wall(int t) {
        return t == Terrain.WALL || t == Terrain.WALL_DECO || t == Terrain.SECRET_DOOR;
    }

    private static boolean front(int[] map, int i, int w) {
        if (!wall(map[i]) || i + w >= map.length) return false;
        int t = map[i + w];
        return floor(t) || t == Terrain.WATER || t == Terrain.EXIT || t == Terrain.ENTRANCE;
    }

    private static boolean edge(int neighbor, boolean water) {
        return water ? floor(neighbor) : wall(neighbor);
    }

    // One linear pass. A four-cell remainder takes two paired bays.
    static void relief(int[] map, int w, int[] out) {
        for (int i = 0; i < map.length;) {
            int x = i % w;
            if (front(map, i, w)) {
                int end = i + 1;
                while (end < i - x + w && front(map, end, w)) end++;
                while (i < end) {
                    int n = end - i;
                    if (n == 1) out[i++] = 5;
                    else if (n == 2 || n == 4) {
                        out[i++] = 3;
                        out[i++] = 4;
                    } else {
                        out[i++] = 0;
                        out[i++] = 1;
                        out[i++] = 2;
                    }
                }
                continue;
            }
            boolean water = map[i] == Terrain.WATER;
            int mask = 0;
            if (water || floor(map[i])) {
                if (i >= w && edge(map[i-w], water)) mask |= 1;
                if (x + 1 < w && edge(map[i+1], water)) mask |= 2;
                if (i + w < map.length && edge(map[i+w], water)) mask |= 4;
                if (x > 0 && edge(map[i-1], water)) mask |= 8;
            }
            out[i++] = mask == 0 ? -1 : (water ? 16 : 32) + mask;
        }
    }

    static int frame(int layer, int[] map, int w, int i, boolean visible, boolean visited) {
        int x = i % w, y = i / w;
        if (layer == GRILLE) throw new IllegalArgumentException("Use relief for the complete map");
        if (!floor(map[i])) return -1;
        if ((layer == MEMORY) != (visited && !visible)) return -1;
        return x % 11 + 11 * (y % 11);
    }
}
