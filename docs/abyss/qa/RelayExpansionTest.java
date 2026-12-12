/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.*;
public final class RelayExpansionTest {
    static int n;
    static void check(boolean yes){if(!yes)throw new AssertionError("case "+(n+1));n++;}
    public static void main(String[] args){
        boolean[] safe=new boolean[49], known=new boolean[49];
        check(FallRecovery.landing(7,7,24,23,8,safe,known)==-1);
        safe[23]=known[23]=true; check(FallRecovery.landing(7,7,24,23,8,safe,known)==23);
        safe[24]=true;check(FallRecovery.landing(7,7,24,23,8,safe,known)==24);
        safe[24]=safe[23]=false;safe[25]=known[25]=true;safe[8]=true;
        check(FallRecovery.landing(7,7,24,23,8,safe,known)==25);
        safe[25]=false;check(FallRecovery.landing(7,7,24,23,8,safe,known)==8);
        safe[8]=false;safe[0]=true;check(FallRecovery.landing(7,7,24,0,8,safe,known)==-1);
        safe[40]=true;check(FallRecovery.landing(7,7,24,23,8,safe,known)==40);
        check(FallRecovery.landing(7,7,-1,23,8,safe,known)==-1);
        check(FallRecovery.landing(7,7,24,23,8,null,known)==-1);
        check(WaveRoster.kind(1,3,2)==WaveRoster.Kind.BASIC);
        check(WaveRoster.kind(2,1,1)==WaveRoster.Kind.BASIC);
        check(WaveRoster.kind(2,2,1)==WaveRoster.Kind.SWIFT);
        check(WaveRoster.kind(2,3,2)==WaveRoster.Kind.GUARD);
        check(WaveRoster.kind(3,1,1)==WaveRoster.Kind.SWIFT);
        check(WaveRoster.kind(4,3,0)==WaveRoster.Kind.GUARD);
        check(WaveRoster.kind(4,3,-1)==WaveRoster.Kind.BASIC);
        check(WaveRoster.kind(1,3,5)==WaveRoster.Kind.SABOTEUR);
        check(WaveRoster.kind(2,2,3)==WaveRoster.Kind.CHARGER);
        check(WaveRoster.kind(3,3,4)==WaveRoster.Kind.PROTECTOR);
        WaveState s=new WaveState();check(s.nextSpawnOrdinal()==-1);s.startWave();
        check(s.nextSpawnOrdinal()==0);s.tick();s.spawn(1);check(s.nextSpawnOrdinal()==1);
        WaveState copy=WaveStateCodec.decode(WaveStateCodec.encode(s));check(copy.nextSpawnOrdinal()==1);
        check(!ExitDefenseRules.canTravel(s,2,3));
        for(int w=1;w<=3;w++){while(s.pending()>0){s.tick();int id=10+s.pending();s.spawn(id);s.removeEnemy(id);}if(w==1)s.removeEnemy(1);if(w<3)s.startWave();}
        check(ExitDefenseRules.canTravel(s,2,3));
        System.out.println(n+" relay expansion checks passed");
    }
}
