import com.shatteredpixel.shatteredpixeldungeon.abyss.events.RiftRules;
import java.util.*;
public class RiftRulesTest {
 public static void main(String[] args){int n=0;Set<String> variants=new HashSet<>();int guardians=0;
  for(int d=1;d<=24;d++)for(int branch=0;branch<4;branch++)for(boolean generated:new boolean[]{false,true}){
   if(RiftRules.canEnter(d,branch,generated)!=(branch==0&&d%5!=0&&!generated))throw new AssertionError("entry policy");n++;
  }
  for(int seed=0;seed<4096;seed++){
   RiftRules.Layout a=RiftRules.layout(seed*0x9E3779B97F4A7C15L),b=RiftRules.layout(seed*0x9E3779B97F4A7C15L);
   int w=RiftRules.SIZE;int[] map=a.tiles();if(map.length!=w*w||!Arrays.equals(map,b.tiles())||a.guardian!=b.guardian)throw new AssertionError("deterministic");n++;
   if(map[RiftRules.ENTRY]!=RiftRules.FLOOR||map[RiftRules.REWARD]!=RiftRules.FLOOR)throw new AssertionError("reserved positions");n++;
   boolean[] seen=new boolean[map.length];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(RiftRules.ENTRY);seen[RiftRules.ENTRY]=true;
   while(!q.isEmpty()){int c=q.remove();for(int p:new int[]{c-w,c+w,c-1,c+1})if(p>=0&&p<map.length&&Math.abs(c%w-p%w)+Math.abs(c/w-p/w)==1&&map[p]!=RiftRules.WALL&&!seen[p]){seen[p]=true;q.add(p);}}
   for(int c=0;c<map.length;c++){boolean edge=c%w==0||c%w==w-1||c/w==0||c/w==w-1;if(edge&&map[c]!=RiftRules.WALL||map[c]!=RiftRules.WALL&&!seen[c])throw new AssertionError("closed boundary or disconnected tile");n++;}
   variants.add(Arrays.toString(map));if(a.guardian)guardians++;
   map[RiftRules.ENTRY]=RiftRules.WALL;if(a.tiles()[RiftRules.ENTRY]!=RiftRules.FLOOR)throw new AssertionError("immutable layout");n++;
  }
  if(variants.size()<100||guardians<1800||guardians>2300)throw new AssertionError("diversity");n++;
  System.out.println("RiftRulesTest: "+n+" checks, "+variants.size()+" layouts, "+guardians+" guardian chambers");
 }
}
