import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ArenaBlessings;
import java.util.Arrays;
public final class ArenaBlessingsTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args){
  check(ArenaBlessings.Entry.PROTECTION.id==1&&ArenaBlessings.Entry.HASTE.id==2&&ArenaBlessings.Entry.LOOT.id==3,"legacy IDs");
  boolean[] seen=new boolean[6];
  for(int seed=0;seed<100;seed++){
   ArenaBlessings.Entry[] a=ArenaBlessings.offer(seed);
   check(a.length==3&&a[0]==ArenaBlessings.Entry.PROTECTION,"guaranteed help");
   check(Arrays.stream(a).distinct().count()==3,"unique offer");
   check(Arrays.equals(a,ArenaBlessings.offer(seed)),"deterministic offer");
   for(ArenaBlessings.Entry e:a)seen[e.id-1]=true;
  }
  for(boolean b:seen)check(b,"all favors available");
  for(int w=1;w<=4;w++){
   check(ArenaBlessings.duration(w,false)==20+10*w,"regular duration");
   check(ArenaBlessings.duration(w,true)==100,"elite duration");
  }
  check(ArenaBlessings.entry(0)==null&&ArenaBlessings.entry(999)==null,"invalid entry");
  check(ArenaBlessings.Reward.fromId(0)==ArenaBlessings.Reward.ADRENALINE,"legacy reward default");
  System.out.println("ArenaBlessingsTest: "+n+" checks passed");
 }
}
