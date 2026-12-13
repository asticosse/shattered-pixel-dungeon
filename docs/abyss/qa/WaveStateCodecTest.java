/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.WaveState;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.WaveStateCodec;

public final class WaveStateCodecTest {
    private static int passed;
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name); passed++;
    }
    private static void invalid(String data) {
        try { WaveStateCodec.decode(data); }
        catch (IllegalArgumentException ex) { check(true, "reject " + data); return; }
        throw new AssertionError("accepted " + data);
    }
    private static WaveState roundTrip(WaveState s, String name) {
        String data = WaveStateCodec.encode(s);
        WaveState copy = WaveStateCodec.decode(data);
        check(data.equals(WaveStateCodec.encode(copy)), name);
        return copy;
    }
    public static void main(String[] args) {
        WaveState s = roundTrip(new WaveState(), "initial preparation");
        s.startWave(); s.tick(); s.spawn(101); s.tick(); s.damageRelay(7);
        s = roundTrip(s, "active wave with pending spawn");
        check(s.relayHp() == 23 && s.pending() == 2 && s.activeCount() == 1, "restore counters and HP");
        check(s.spawn(102) && !s.spawn(103), "restore ready flag once");
        check(s.removeEnemy(101) && s.removeEnemy(102), "restore active IDs");
        s.tick(); s.spawn(103); s.removeEnemy(103);
        s = roundTrip(s, "intermission");
        for (int w=2; w<=3; w++) {
            s.startWave();
            while (s.pending() > 0) { s.tick(); s.spawn(200+s.pending()); s.removeEnemy(201+s.pending()); }
        }
        s = roundTrip(s, "victory");
        check(s.claimReward(), "claim unclaimed victory");
        check(!roundTrip(s, "claimed victory").claimReward(), "claim remains locked");
        WaveState lost = new WaveState(); lost.startWave(); lost.tick(); lost.spawn(8); lost.damageRelay(30);
        lost = roundTrip(lost, "defeat");
        check(lost.activeCount() == 0 && lost.pending()==0 && !lost.claimReward(), "defeat terminal and empty");
        invalid(null); invalid(""); invalid("5|PREPARATION|0|30|0|0|0|");
        invalid("3|DEFEAT|1|0|1|0|0|");
        invalid("3|ACTIVE|1|0|1|0|0|");
        check(WaveStateCodec.decode("1|DEFEAT|1|0|2|0|0|8").phase()==WaveState.Phase.DEFEAT,"legacy defeat migrated");
        check(!WaveStateCodec.decode("1|VICTORY|3|30|0|0|0|").claimReward(),"old victory no duplicate reward");
        invalid("2|VICTORY|3|0|0|0|1|");
        invalid("1|UNKNOWN|0|30|0|0|0|"); invalid("1|PREPARATION|0|30|0|false|0|");
        invalid("1|ACTIVE|1|30|1|0|0|1,1"); invalid("1|ACTIVE|1|30|3|0|0|1");
        invalid("1|ACTIVE|1|30|1|0|0|1,"); invalid("1|VICTORY|3|30|0|0|1|0");
        invalid("1|PREPARATION|0|30|0|0|0||"); invalid("1|ACTIVE|1|30|1|0|0|-1");
        invalid("1|ACTIVE|1|999999999999|1|0|0|1");
        System.out.println(passed + " wave codec checks passed");
    }
}
