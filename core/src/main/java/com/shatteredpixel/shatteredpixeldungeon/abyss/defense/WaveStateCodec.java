/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

/** Versioned, bounded representation for the optional Level Bundle field. */
public final class WaveStateCodec {
    private WaveStateCodec() {}

    public static String encode(WaveState state) {
        WaveState.Snapshot s = state.snapshot();
        StringBuilder out = new StringBuilder("1|").append(s.phase.name()).append('|')
                .append(s.wave).append('|').append(s.hp).append('|').append(s.pending).append('|')
                .append(s.spawnReady ? 1 : 0).append('|').append(s.rewardClaimed ? 1 : 0).append('|');
        for (int id : s.activeIds()) {
            if (out.charAt(out.length() - 1) != '|') out.append(',');
            out.append(id);
        }
        return out.toString();
    }

    public static WaveState decode(String data) {
        if (data == null || data.length() > 256) throw new IllegalArgumentException("invalid relay data");
        String[] parts = data.split("\\|", -1);
        if (parts.length != 8 || !"1".equals(parts[0])) throw new IllegalArgumentException("unsupported relay schema");
        String[] ids = parts[7].isEmpty() ? new String[0] : parts[7].split(",", -1);
        if (ids.length > 7) throw new IllegalArgumentException("too many enemies");
        int[] active = new int[ids.length];
        for (int i = 0; i < active.length; i++) active[i] = Integer.parseInt(ids[i]);
        return WaveState.restore(new WaveState.Snapshot(WaveState.Phase.valueOf(parts[1]),
                Integer.parseInt(parts[2]), Integer.parseInt(parts[3]), Integer.parseInt(parts[4]),
                flag(parts[5]), flag(parts[6]), active));
    }

    private static boolean flag(String value) {
        if ("1".equals(value)) return true;
        if ("0".equals(value)) return false;
        throw new IllegalArgumentException("invalid relay flag");
    }
}
