/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.WaveState;

public final class WaveStateTest {
    private static int passed;
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name); passed++;
    }
    private static void invalid(Runnable r, String name) {
        try { r.run(); } catch (IllegalArgumentException ex) { check(true, name); return; }
        throw new AssertionError(name);
    }
    public static void main(String[] args) {
        WaveState s = new WaveState();
        check(s.phase() == WaveState.Phase.PREPARATION && s.relayHp() == 30, "initial preparation");
        check(!s.tick() && s.pending() == 0, "no automatic start");
        check(s.startWave() && s.wave() == 1 && s.pending() == 3, "first wave manual start");
        check(!s.startWave(), "cannot start twice");
        check(s.tick() && s.spawn(101) && s.pending() == 2, "first spawn on tick");
        check(!s.spawn(102) && !s.spawn(101), "one spawn per tick");
        check(s.tick() && s.spawn(102), "second spawn");
        check(s.removeEnemy(101) && !s.removeEnemy(101), "removal idempotent");
        WaveState.Snapshot snapshot = s.snapshot();
        int[] ids = snapshot.activeIds(); ids[0] = 999;
        WaveState restored = WaveState.restore(snapshot);
        check(restored.pending() == 1 && restored.activeCount() == 1 && restored.removeEnemy(102), "restore active ids and pending; defensive copy");
        check(!restored.spawn(103), "restore tick consumption");
        check(restored.tick() && restored.spawn(103) && restored.pending() == 0, "last spawn");
        check(restored.phase() == WaveState.Phase.ACTIVE, "not finished while enemy alive");
        check(restored.removeEnemy(103) && restored.phase() == WaveState.Phase.PREPARATION, "intermission");
        check(restored.startWave() && restored.pending() == 5, "second wave");
        for (int i=0;i<5;i++) { restored.tick(); restored.spawn(200+i); restored.removeEnemy(200+i); }
        check(restored.startWave() && restored.pending() == 7, "third wave");
        for (int i=0;i<7;i++) { restored.tick(); restored.spawn(300+i); restored.removeEnemy(300+i); }
        check(restored.phase() == WaveState.Phase.VICTORY && !restored.startWave(), "victory after third wave");
        check(restored.claimReward() && !restored.claimReward(), "claim once");
        check(!WaveState.restore(restored.snapshot()).claimReward(), "reward flag restored");
        WaveState lost = new WaveState(); lost.startWave(); lost.tick(); lost.spawn(1);
        check(lost.damageRelay(29) && lost.relayHp() == 1, "damage relay");
        check(lost.repairRelay(5) && lost.relayHp() == 6, "repair relay");
        check(lost.damageRelay(99) && lost.relayHp() == 0 && lost.phase() == WaveState.Phase.ACTIVE, "destruction does not terminate wave");
        check(!lost.claimReward() && lost.tick() && !lost.startWave() && !lost.repairRelay(10), "destroyed relay continues without repair");
        check(WaveState.restore(lost.snapshot()).activeCount() == 1, "destruction retains enemies");
        lost.removeEnemy(1);
        for(int wave=1;wave<=3;wave++){while(lost.pending()>0){lost.tick();int id=10+lost.pending();lost.spawn(id);lost.removeEnemy(id);}if(wave<3)check(lost.startWave(),"next wave after destruction");}
        check(lost.phase()==WaveState.Phase.VICTORY&&!lost.intact()&&!lost.claimReward(),"stairs only after all waves");
        invalid(() -> lost.damageRelay(-1), "negative damage rejected");
        invalid(() -> WaveState.restore(new WaveState.Snapshot(WaveState.Phase.ACTIVE,1,30,3,false,false,new int[]{1})), "invalid snapshot counts rejected");
        invalid(() -> WaveState.restore(new WaveState.Snapshot(WaveState.Phase.ACTIVE,1,30,1,false,false,new int[]{1,1})), "duplicate ids rejected");
        System.out.println(passed + " wave checks passed");
    }
}
