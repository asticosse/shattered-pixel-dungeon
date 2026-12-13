import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.*;
public final class ArenaEscalationTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    private static WaveState copy(WaveState s){return WaveStateCodec.decode(WaveStateCodec.encode(s));}
    private static void clear(WaveState s,int count){
        check(s.startWave(),"start wave");
        check(s.pending()==count,"wave size");
        check(!s.finishArena(),"no claim while active");
        check(!s.damageRelay(30),"no pylon objective");
        for(int i=1;i<=count;i++){check(s.tick()&&s.spawn(i)&&s.removeEnemy(i),"spawn and kill");}
        check(s.phase()==WaveState.Phase.CHOICE,"manual choice");
        check(!ExitDefenseRules.autoNext(s),"no auto next");
        check(!s.claimReward(),"unbanked reward");
    }
    public static void main(String[] args){
        for(int stop=1;stop<=4;stop++){
            WaveState s=WaveState.arena();check(!s.finishArena(),"no free reward");
            int[] sizes={3,5,7,1};
            for(int w=0;w<stop;w++){clear(s,sizes[w]);s=copy(s);check(s.isArena()&&s.wave()==w+1,"persist choice");}
            check(s.finishArena()&&s.rewardAvailable(),"cash out");
            check(!s.startWave()&&s.claimReward()&&!s.claimReward(),"one reward only");
            check(!copy(s).rewardAvailable(),"persist claim");
        }
        WaveState s=WaveState.arena();s.startWave();s.tick();s.spawn(1);
        check(s.failArena()&&s.pending()==0&&s.activeCount()==0,"fail cleans wave");
        check(!s.tick()&&!s.startWave()&&!s.claimReward()&&!s.finishArena(),"terminal defeat");
        check(copy(s).phase()==WaveState.Phase.DEFEAT,"persist defeat");
        check(WaveState.restoredHealth(7,20)==7&&WaveState.restoredHealth(25,20)==20,"restore only entry hp capped");
        System.out.println("ArenaEscalationTest: "+n+" checks passed");
    }
}
