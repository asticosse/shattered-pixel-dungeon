import com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.*;
import java.util.*;
public final class RareEventStateTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args){
  RareEventState s=new RareEventState();s.boundary("run",1,true);
  check(s.ordinal()==0,"no roll at load");
  s.spend(1,1,true);s.spend(1,-1,true);s.boundary("run",1,true);
  check(s.ordinal()==0,"refunded action");
  s.spend(1,.5f,true);s.spend(1,.5f,true);s.boundary("run",1,true);
  check(s.ordinal()==1,"one action not two spends");if(s.pending()!=null)s.resolve(s.pending());
  s.boundary("run",1,true);check(s.ordinal()==1,"no menu roll");
  s.spend(1,1,false);s.boundary("run",1,false);check(s.ordinal()==1,"excluded action");
  s.spend(1,1,true);s.boundary("run",2,true);check(s.ordinal()==1,"floor transition");
  RareEventState a=new RareEventState(),b=new RareEventState();
  EnumSet<EncounterRules.Event> seen=EnumSet.noneOf(EncounterRules.Event.class);
  int rare=0,legend=0;
  for(int i=0;i<1000000;i++){
   a.spend(1,1,true);b.spend(1,1,true);
   var x=a.boundary("test-stream",1,true);var y=b.boundary("test-stream",1,true);
   check(x==y,"reproducible");
   if(x!=null){
    seen.add(x);if(x.legendary)legend++;else rare++;
    long ordinal=a.ordinal();
    RareEventState restored=new RareEventState();restored.restore(a.ordinal(),a.depth(),a.paid(),a.pendingId());
    check(restored.boundary("test-stream",1,true)==x,"persisted offer");
    check(restored.ordinal()==ordinal,"no reroll");
    check(restored.resolve(x)&&!restored.resolve(x),"single resolution");
    check(a.resolve(x)&&!a.resolve(x)&&b.resolve(y),"single resolution original");
   }
  }
  check(a.ordinal()==1000000,"paid action count");
  check(rare>45&&rare<165&&legend>0&&legend<30,"observed approximate rates");
  check(seen.size()>=6,"event diversity");
  System.out.println("RareEventStateTest: "+n+" checks; "+rare+" rare, "+legend+" legendary rolls in 1000000 actions");
 }
}
