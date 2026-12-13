import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ArenaBlessings;
import java.util.*;
public final class ArenaVictoryTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args)throws Exception{
  Class<?> rules=ArenaBlessings.class;
  check(ArenaBlessings.duration(1,false)==30,"wave 1 duration must be 30");
  check(ArenaBlessings.duration(2,false)==40,"wave 2 duration");
  check(ArenaBlessings.duration(3,false)==50,"wave 3 duration");
  check(ArenaBlessings.duration(4,false)==60,"champion duration");
  check(ArenaBlessings.duration(4,true)==100,"major duration");
  check(ArenaBlessings.duration(-1,false)==30&&ArenaBlessings.duration(99,false)==60,"bounds");
  var method=rules.getMethod("rewardOffer",long.class,int.class,boolean.class);
  Set<Integer> seen=new HashSet<>();Set<String> variants=new HashSet<>();
  for(long seed=0;seed<256;seed++)for(int wave=1;wave<=4;wave++)for(boolean major:new boolean[]{false,true}){
   var offer=(ArenaBlessings.Reward[])method.invoke(null,seed,wave,major);
   check(offer.length==3&&Arrays.stream(offer).distinct().count()==3,"three distinct rewards");
   check(Arrays.equals(offer,(ArenaBlessings.Reward[])method.invoke(null,seed,wave,major)),"stable when reopening window");
   variants.add(Arrays.toString(offer));for(var r:offer)seen.add(r.id);
  }
  check(seen.size()==8&&variants.size()>20,"diversified offers");
  check(ArenaBlessings.Reward.fromId(1)==ArenaBlessings.Reward.ADRENALINE&&ArenaBlessings.Reward.fromId(2)==ArenaBlessings.Reward.HASTE&&ArenaBlessings.Reward.fromId(3)==ArenaBlessings.Reward.BLESS,"legacy reward ids");
  var desc=ArenaBlessings.Reward.class.getField("description");
  for(var r:ArenaBlessings.Reward.values())check(!((String)desc.get(r)).isBlank()&&ArenaBlessings.Reward.fromId(r.id)==r,"description and stable ID");
  System.out.println("ArenaVictoryTest: "+n+" checks passed");
 }
}
