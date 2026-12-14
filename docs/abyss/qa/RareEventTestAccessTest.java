import com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.*;
public final class RareEventTestAccessTest {
 static int checks;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 public static void main(String[] args)throws Exception{
  var method=RareEventState.class.getMethod("forceForTest",int.class,EncounterRules.Event.class);
  RareEventState s=new RareEventState();
  for(var e:EncounterRules.Event.values()){
   check((Boolean)method.invoke(s,1,e),"offer created");
   check(s.ordinal()==0&&s.pending()==e,"natural stream unchanged");
   check(!(Boolean)method.invoke(s,1,e),"pending not overwritten");
   RareEventState r=new RareEventState();r.restore(s.ordinal(),s.depth(),s.paid(),s.pendingId());
   check(r.boundary("test",1,true)==e,"restore offer");
   check(r.resolve(e)&&!r.resolve(e),"one resolution after restore");
   check(s.resolve(e)&&!s.resolve(e),"one resolution");
  }
  check(!(Boolean)method.invoke(s,1,null),"null rejected");
  check((Boolean)method.invoke(s,2,EncounterRules.Event.RIFT),"new floor");
  check(s.boundary("test",3,true)==null&&s.pending()==null,"transition clears offer");
  System.out.println("RareEventTestAccessTest: "+checks+" checks passed");
 }
}
