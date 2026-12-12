/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.*;
public final class ExitDefenseRulesTest {
    private static int n;
    private static void check(boolean ok) { if (!ok) throw new AssertionError("case " + (n+1)); n++; }
    public static void main(String[] args) {
        check(ExitDefenseRules.prototypeFloor(1,0,false,false));
        check(ExitDefenseRules.prototypeFloor(2,0,false,false));
        check(ExitDefenseRules.prototypeFloor(3,0,false,false));
        check(ExitDefenseRules.prototypeFloor(4,0,false,false));
        check(!ExitDefenseRules.prototypeFloor(5,0,false,false));
        check(ExitDefenseRules.prototypeFloor(6,0,false,false));
        for(int d=1;d<=26;d++)check(ExitDefenseRules.prototypeFloor(d,0,false,false)==(d<=24&&d%5!=0));
        check(!ExitDefenseRules.prototypeFloor(0,0,false,false));
        check(!ExitDefenseRules.prototypeFloor(1,1,false,false));
        check(!ExitDefenseRules.prototypeFloor(1,0,true,false));
        check(!ExitDefenseRules.prototypeFloor(1,0,false,true));
        check(ExitDefenseRules.canDescend(null));
        WaveState s=new WaveState();
        check(!ExitDefenseRules.canDescend(s));
        check(!ExitDefenseRules.canTravel(s,2,3));
        check(ExitDefenseRules.canTravel(s,2,1));
        check(ExitDefenseRules.canTravel(s,2,2));
        check(ExitDefenseRules.canTravel(null,2,3));
        check(ExitDefenseRules.canPull(s));
        check(!ExitDefenseRules.autoNext(s));
        s.startWave();
        check(!ExitDefenseRules.canPull(s));
        check(!ExitDefenseRules.canDescend(s));
        for (int w=1;w<=3;w++) {
            while(s.pending()>0) { s.tick(); int id=100+s.pending(); s.spawn(id); s.removeEnemy(id); }
            check(ExitDefenseRules.canDescend(s)==(w==3));
            check(ExitDefenseRules.autoNext(s)==(w<3));
            if(w<3) s.startWave();
        }
        check(!ExitDefenseRules.canPull(s));
        WaveState lost=new WaveState(); lost.startWave(); lost.damageRelay(30);
        check(!ExitDefenseRules.canDescend(lost));
        check(!ExitDefenseRules.canPull(lost));
        check(!ExitDefenseRules.autoNext(lost));
        System.out.println(n+" exit defense checks passed");
    }
}
