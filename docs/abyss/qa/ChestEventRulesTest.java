import com.shatteredpixel.shatteredpixeldungeon.abyss.events.ChestEventRules;
import java.util.EnumMap;
public final class ChestEventRulesTest{
    static int n;
    static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    public static void main(String[] args){
        int mask=0;
        check(!ChestEventRules.available(mask,1)&&!ChestEventRules.available(mask,5),"early/boss excluded");
        mask=ChestEventRules.record(mask,2);
        check(!ChestEventRules.available(mask,3)&&!ChestEventRules.available(mask,4),"region and cooldown");
        mask=ChestEventRules.record(mask,6);mask=ChestEventRules.record(mask,11);
        check(!ChestEventRules.available(mask,16)&&Integer.bitCount(mask)==3,"run cap");
        check(ChestEventRules.sanitize(-1)==mask,"invalid mask normalized");
        EnumMap<ChestEventRules.Kind,Integer> counts=new EnumMap<>(ChestEventRules.Kind.class);
        int total=100000;
        for(int i=0;i<total;i++){
            String run="run-"+i;
            ChestEventRules.Kind k=ChestEventRules.roll(run,7,81,0);
            counts.merge(k,1,Integer::sum);
            check(k==ChestEventRules.roll(run,7,81,0),"deterministic");
            check(ChestEventRules.roll(run,7,81,1<<6)==ChestEventRules.Kind.NONE,"region exhausted");
        }
        int triggered=total-counts.getOrDefault(ChestEventRules.Kind.NONE,0);
        check(triggered>5500&&triggered<6500,"six percent occurrence");
        for(ChestEventRules.Kind k:ChestEventRules.Kind.values())check(counts.getOrDefault(k,0)>250,"all events reachable "+k);
        for(int d=2;d<=24;d++)check(ChestEventRules.eliteDamageMin(d)<=ChestEventRules.eliteDamageMax(d)&&ChestEventRules.eliteHealth(d)>0,"scaled stats");
        for(int ht=1;ht<=200;ht++){
            int cost=ChestEventRules.sacrificeCost(ht);
            check(cost>=1&&cost==(ht+4)/5,"sacrifice cost");
            for(int hp=0;hp<=ht;hp++)check(ChestEventRules.canSacrifice(hp,ht)==(hp>cost),"nonlethal sacrifice");
        }
        check(ChestEventRules.blessingTurns(2)==8&&ChestEventRules.blessingTurns(24)==16,"blessing range");
        System.out.println("ChestEventRulesTest: "+n+" checks passed; observed "+triggered+"/"+total+" "+counts);
    }
}
