/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

/** Versioned, bounded representation for the optional Level Bundle field. */
public final class WaveStateCodec {
    private WaveStateCodec() {}

    public static String encode(WaveState state) {
        WaveState.Snapshot s = state.snapshot();
        StringBuilder out = new StringBuilder("2|").append(s.phase.name()).append('|')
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
        if (parts.length != 8 || (!"1".equals(parts[0]) && !"2".equals(parts[0]))) throw new IllegalArgumentException("unsupported relay schema");
        String[] ids = parts[7].isEmpty() ? new String[0] : parts[7].split(",", -1);
        if (ids.length > 7) throw new IllegalArgumentException("too many enemies");
        int[] active = new int[ids.length];
        for (int i = 0; i < active.length; i++) active[i] = Integer.parseInt(ids[i]);
        WaveState.Phase phase=WaveState.Phase.valueOf(parts[1]);
        int wave=Integer.parseInt(parts[2]),hp=Integer.parseInt(parts[3]),pending=Integer.parseInt(parts[4]);
        boolean ready=flag(parts[5]),claimed=flag(parts[6]);
        if("1".equals(parts[0]) && phase==WaveState.Phase.DEFEAT){
            if(hp!=0||wave<1||wave>3||pending<0||claimed||ready)throw new IllegalArgumentException("invalid legacy defeat");
            phase=pending+active.length>0?WaveState.Phase.ACTIVE:wave==3?WaveState.Phase.VICTORY:WaveState.Phase.PREPARATION;
        }
        // Already completed old encounters do not retroactively grant a chest.
        if("1".equals(parts[0])&&phase==WaveState.Phase.VICTORY&&hp>0)claimed=true;
        return WaveState.restore(new WaveState.Snapshot(phase,wave,hp,pending,ready,claimed,active));
    }

    private static boolean flag(String value) {
        if ("1".equals(value)) return true;
        if ("0".equals(value)) return false;
        throw new IllegalArgumentException("invalid relay flag");
    }
}
