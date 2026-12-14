import com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.EncounterRules;
import java.util.*;
public class EncounterRulesTest {
 static int checks;
 static void check(boolean b,String m){checks++;if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  int[] counts=new int[4];for(int i=0;i<10000;i++){var r=EncounterRules.room(i%4);counts[r.ordinal()]++;}for(int n:counts)check(n==2500,"equal room probability");
  int rare=0,legend=0;Set<EncounterRules.Event> seen=EnumSet.noneOf(EncounterRules.Event.class);
  for(int roll=0;roll<100000;roll++){var e=EncounterRules.event(roll,roll);if(e!=null){seen.add(e);if(e.legendary)legend++;else rare++;}}
  check(rare==10&&legend==1,"exact global rates");
  for(int i=0;i<16;i++){seen.add(EncounterRules.event(0,i));seen.add(EncounterRules.event(1,i));}check(seen.size()==8,"all events reachable");
  for(int depth=1;depth<=24;depth++)for(int seed=0;seed<128;seed++){
   int[] a=EncounterRules.runes(depth,seed);check(a.length==4+Math.min(2,(depth-1)/8),"rune length");check(Arrays.equals(a,EncounterRules.runes(depth,seed)),"stable puzzle");check(Arrays.stream(a).distinct().count()==a.length,"unique runes");int step=0;for(int rune:a){step=EncounterRules.advance(a,step,rune);check(step>0,"correct advance");}check(step==a.length,"complete");check(EncounterRules.advance(a,0,(a[0]+1)%a.length)==0,"wrong resets");check(EncounterRules.advance(a,step,a[0])==step,"completed immutable");
   int[] offer=EncounterRules.contracts(seed);check(offer.length==3&&Arrays.stream(offer).distinct().count()==3,"distinct contracts");check(Arrays.equals(offer,EncounterRules.contracts(seed)),"stable contracts");
   for(int row=0;row<3;row++){int safe=0;for(int lane=0;lane<3;lane++)if(!EncounterRules.trapArmed(row,lane,seed))safe++;check(safe==1,"safe lane each cycle");}
  }
  System.out.println("EncounterRulesTest: "+checks+" checks passed");
 }
}
