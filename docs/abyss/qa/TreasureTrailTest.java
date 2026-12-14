import com.shatteredpixel.shatteredpixeldungeon.abyss.events.TreasureTrail;
import java.util.*;
public class TreasureTrailTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args){
  int w=13,h=13;boolean[] walk=new boolean[w*h],candidate=new boolean[w*h];
  for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){walk[y*w+x]=true;candidate[y*w+x]=x>=2&&x<=10&&y>=2&&y<=10;}
  int origin=6*w+6;
  for(int seed=0;seed<512;seed++){
   int[] path=TreasureTrail.plan(w,h,origin,walk,candidate,seed,new int[0],3);
   check(path.length==3&&Arrays.stream(path).distinct().count()==3,"three distinct markers");
   check(Arrays.equals(path,TreasureTrail.plan(w,h,origin,walk,candidate,seed,new int[0],3)),"stable route");
   int prev=origin;for(int c:path){check(candidate[c]&&c!=prev&&c!=origin,"valid marker");check(Math.abs(c%w-prev%w)+Math.abs(c/w-prev/w)>=3,"minimum separation");prev=c;}
   int[] tail=TreasureTrail.plan(w,h,origin,walk,candidate,seed,new int[]{path[0],path[1]},1);
   check(tail.length==1&&tail[0]!=path[0]&&tail[0]!=path[1],"no repeated marker");
  }
  for(int y=1;y<h-1;y++)walk[y*w+7]=false;
  int[] path=TreasureTrail.plan(w,h,origin,walk,candidate,15,new int[0],3);
  check(path.length==3&&Arrays.stream(path).allMatch(c->c%w<7),"reject disconnected cells");
  Arrays.fill(candidate,false);check(TreasureTrail.plan(w,h,origin,walk,candidate,1,new int[0],3).length==0,"no unsafe partial route");
  candidate[2*w+2]=true;check(TreasureTrail.plan(w,h,origin,walk,candidate,1,new int[0],3).length==0,"not enough markers");
  check(TreasureTrail.plan(w,h,-1,walk,candidate,1,new int[0],3).length==0,"invalid origin");
  System.out.println("TreasureTrailTest: "+n+" checks passed");
 }
}
