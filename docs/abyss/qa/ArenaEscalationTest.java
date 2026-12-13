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
            int[] sizes={2,3,4,1};
            for(int w=0;w<stop;w++){clear(s,sizes[w]);s=copy(s);check(s.isArena()&&s.wave()==w+1,"persist choice");}
            check(s.finishArena()&&s.rewardAvailable(),"cash out");
            check(!s.startWave()&&s.claimReward()&&!s.claimReward(),"one reward only");
            check(!copy(s).rewardAvailable(),"persist claim");
        }
        WaveState s=WaveState.arena();s.startWave();s.tick();s.spawn(1);
        check(s.failArena()&&s.pending()==0&&s.activeCount()==0,"fail cleans wave");
        check(!s.tick()&&!s.startWave()&&!s.claimReward()&&!s.finishArena(),"terminal defeat");
        check(copy(s).phase()==WaveState.Phase.DEFEAT,"persist defeat");
        for(int hp=1;hp<=120;hp++)for(int max=1;max<=120;max++)
            check(WaveState.restoredHealth(hp,max)==Math.max(1,Math.min(max,hp/3)),"one third entry hp, floor and cap");
        WaveState crowd=WaveState.arena();
        clear(crowd,2);
        check(crowd.startWave()&&crowd.tick()&&crowd.spawn(10)&&crowd.tick()&&crowd.spawn(11),"two simultaneous");
        check(crowd.pending()==1&&!crowd.tick()&&!crowd.spawn(12),"third spawn waits");
        check(crowd.removeEnemy(10)&&crowd.tick()&&crowd.spawn(12),"slot frees");
        check(crowd.removeEnemy(11)&&crowd.removeEnemy(12)&&crowd.phase()==WaveState.Phase.CHOICE,"wave ends");
        check(copy(crowd).phase()==WaveState.Phase.CHOICE,"persist cap progression");
        WaveState legacy=new WaveState();check(legacy.startWave()&&legacy.pending()==3,"legacy encounter unchanged");
        WaveState old=WaveStateCodec.decode("4|ACTIVE|3|30|7|0|0|");
        check(old.isArena()&&old.pending()==7&&old.nextSpawnOrdinal()>=0,"older arena active saves remain readable");
        check(WaveRoster.arenaKind(3,3,2)==WaveRoster.Kind.CHARGER,"late charger retained");
        check(WaveRoster.arenaKind(2,3,3)==WaveRoster.Kind.GUARD,"late guard retained");
        for(int d=1;d<=24;d++)for(int w=1;w<=3;w++)for(int i=0;i<4;i++)check(WaveRoster.arenaKind(d,w,i)!=WaveRoster.Kind.SABOTEUR,"no obsolete tower specialist");
        System.out.println("ArenaEscalationTest: "+n+" checks passed");
    }
}
