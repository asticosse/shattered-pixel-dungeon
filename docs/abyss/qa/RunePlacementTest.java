import com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.RunePlacement;
import java.util.*;
public class RunePlacementTest {
 public static void main(String[] args){int checks=0;
  for(int w=5;w<=7;w++)for(int h=5;h<=7;h++)for(int count=4;count<=6;count++)for(int seed=0;seed<128;seed++){
   int[] a=RunePlacement.cells(w,h,count,seed);if(a.length!=count||Arrays.stream(a).distinct().count()!=count||!Arrays.equals(a,RunePlacement.cells(w,h,count,seed)))throw new AssertionError("unique reproducible positions");checks++;
   boolean[] blocked=new boolean[w*h];blocked[(h-1)*w+w/2]=true;for(int p:a){if(p/w<1||p/w>h-2||p%w!=0&&p%w!=w-1)throw new AssertionError("side placement");blocked[p]=true;checks++;}
   for(int entry=0;entry<w;entry++){boolean[] seen=new boolean[w*h];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(entry);seen[entry]=true;
    while(!q.isEmpty()){int p=q.remove();for(int n:new int[]{p-w,p+w,p-1,p+1})if(n>=0&&n<w*h&&Math.abs(n%w-p%w)+Math.abs(n/w-p/w)==1&&!blocked[n]&&!seen[n]){seen[n]=true;q.add(n);}}
    for(int p:a)if(!seen[p+(p%w==0?1:-1)])throw new AssertionError("inaccessible rune");if(!seen[(h-2)*w+w/2])throw new AssertionError("inaccessible altar");checks++;
   }
  }System.out.println("RunePlacementTest: "+checks+" checks passed");
 }
}
