/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import java.util.LinkedHashSet;
import java.util.Set;

/** Relay encounter state. The engine adapter owns time, actual actors and rewards. */
public final class WaveState {
    public enum Phase { PREPARATION, ACTIVE, VICTORY, DEFEAT, CHOICE }
    public static final int MAX_HP = 30;
    private static final int[] SIZES = {3, 5, 7, 1};
    private static final int[] ARENA_SIZES = {2,3,4,1};
    public static final int ARENA_ACTIVE_LIMIT=2;
    private int size(int waveIndex){return (arena?ARENA_SIZES:SIZES)[waveIndex];}
    private boolean spawnSlot(){return !arena||active.size()<ARENA_ACTIVE_LIMIT;}
    private boolean arena;
    public static WaveState arena(){WaveState s=new WaveState();s.arena=true;return s;}
    public boolean isArena(){return arena;}
    private int maxWaves(){return arena?4:3;}
    public boolean finishArena(){if(!arena||phase!=Phase.CHOICE)return false;phase=Phase.VICTORY;return true;}
    public boolean failArena(){if(!arena||(phase!=Phase.ACTIVE&&phase!=Phase.CHOICE))return false;phase=Phase.DEFEAT;hp=0;pending=0;spawnReady=false;active.clear();return true;}
    public static int restoredHealth(int entryHp,int maxHp){return Math.max(1,Math.min(entryHp/3,maxHp));}
    private Phase phase = Phase.PREPARATION;
    private int wave, pending, hp = MAX_HP;
    private boolean spawnReady, rewardClaimed;
    private final Set<Integer> active = new LinkedHashSet<>();

    public Phase phase() { return phase; }
    public int wave() { return wave; }
    public int pending() { return pending; }
    public int relayHp() { return hp; }
    public boolean intact() { return hp>0; }
    public boolean rewardAvailable(){return phase==Phase.VICTORY&&intact()&&!rewardClaimed;}
    public int activeCount() { return active.size(); }
    public int nextSpawnOrdinal() { return phase==Phase.ACTIVE && pending>0?Math.max(0,size(wave-1)-pending):-1; }

    public boolean startWave() {
        if ((phase != Phase.PREPARATION && !(arena&&phase==Phase.CHOICE)) || wave >= maxWaves()) return false;
        pending = size(wave++);
        phase = Phase.ACTIVE;
        return true;
    }

    /** Called once per game tick; blocked spawns may retry without losing enemies. */
    public boolean tick() {
        if (phase != Phase.ACTIVE || pending == 0 || !spawnSlot()) return false;
        spawnReady = true;
        return true;
    }

    /** Confirm only after the actual enemy has been successfully placed. */
    public boolean spawn(int id) {
        if (phase != Phase.ACTIVE || !spawnReady || pending == 0 || !spawnSlot() || id <= 0 || !active.add(id)) return false;
        pending--;
        spawnReady = false;
        return true;
    }

    public boolean removeEnemy(int id) {
        if (phase != Phase.ACTIVE || !active.remove(id)) return false;
        if (pending == 0 && active.isEmpty()) {
            phase = arena ? Phase.CHOICE : wave == maxWaves() ? Phase.VICTORY : Phase.PREPARATION;
            spawnReady = false;
        }
        return true;
    }

    public boolean damageRelay(int damage) {
        if (damage < 0) throw new IllegalArgumentException("negative damage");
        if (arena || phase != Phase.ACTIVE || damage == 0 || !intact()) return false;
        hp = Math.max(0, hp - damage);
        if(hp==0){
            phase=Phase.DEFEAT;
            pending=0;
            spawnReady=false;
            active.clear();
        }
        return true;
    }

    public boolean repairRelay(int amount) {
        if (amount < 0) throw new IllegalArgumentException("negative repair");
        if (arena || phase == Phase.VICTORY || !intact() || amount == 0 || hp == MAX_HP) return false;
        hp += Math.min(amount, MAX_HP - hp);
        return true;
    }

    /** Logical claim only; the engine adapter must persist claim and reward atomically. */
    public boolean claimReward() {
        if (!rewardAvailable()) return false;
        rewardClaimed = true;
        return true;
    }

    public static final class Snapshot {
        public final Phase phase;
        public final int wave, hp, pending;
        public final boolean spawnReady, rewardClaimed, arena;
        private final int[] ids;
        public Snapshot(Phase phase, int wave, int hp, int pending, boolean spawnReady, boolean rewardClaimed, int[] ids) {
            this(phase,wave,hp,pending,spawnReady,rewardClaimed,ids,false);
        }
        public Snapshot(Phase phase,int wave,int hp,int pending,boolean spawnReady,boolean rewardClaimed,int[] ids,boolean arena){
            if (ids == null) throw new IllegalArgumentException("missing ids");
            this.arena=arena;
            this.phase = phase; this.wave = wave; this.hp = hp; this.pending = pending;
            this.spawnReady = spawnReady; this.rewardClaimed = rewardClaimed; this.ids = ids.clone();
        }
        public int[] activeIds() { return ids.clone(); }
    }

    public Snapshot snapshot() {
        int[] ids = new int[active.size()]; int i = 0;
        for (int id : active) ids[i++] = id;
        return new Snapshot(phase, wave, hp, pending, spawnReady, rewardClaimed, ids, arena);
    }

    public static WaveState restore(Snapshot s) {
        if (s == null || s.phase == null || s.wave < 0 || s.wave > (s.arena?4:3) || s.hp < 0 || s.hp > MAX_HP || s.pending < 0
                || (s.hp==0 && s.phase!=Phase.DEFEAT) || (s.hp>0 && s.phase==Phase.DEFEAT) || (s.rewardClaimed && (s.phase != Phase.VICTORY || s.hp==0))
                || (s.spawnReady && (s.phase != Phase.ACTIVE || s.pending == 0))) throw new IllegalArgumentException("invalid snapshot");
        int size = s.wave == 0 ? 0 : SIZES[s.wave - 1];
        if ((long)s.pending + s.ids.length > size
                || (s.phase == Phase.PREPARATION && ((s.arena?s.wave!=0:s.wave==3) || s.pending != 0 || s.ids.length != 0))
                || (s.phase==Phase.CHOICE&&(!s.arena||s.wave==0||s.pending!=0||s.ids.length!=0))
                || (s.arena&&s.phase!=Phase.DEFEAT&&s.hp!=MAX_HP)
                || (s.phase == Phase.ACTIVE && (s.wave == 0 || s.pending + s.ids.length == 0))
                || (s.phase == Phase.VICTORY && ((s.arena?s.wave==0:s.wave!=3) || s.pending != 0 || s.ids.length != 0))
                || (s.phase == Phase.DEFEAT && (s.wave == 0 || s.pending != 0 || s.ids.length != 0))) throw new IllegalArgumentException("invalid wave counts");
        WaveState state = new WaveState();
        for (int id : s.ids) if (id <= 0 || !state.active.add(id)) throw new IllegalArgumentException("invalid enemy id");
        state.arena=s.arena;state.phase = s.phase; state.wave = s.wave; state.hp = s.hp; state.pending = s.pending;
        state.spawnReady = s.spawnReady; state.rewardClaimed = s.rewardClaimed;
        return state;
    }
}
