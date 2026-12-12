import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ActorArt;
public class ActorArtTest {
 static int n;
 static void check(boolean yes){if(!yes)throw new AssertionError("case "+(n+1));n++;}
 public static void main(String[] args){
  for(int row=0;row<8;row++)for(int pose=0;pose<8;pose++){
   check(ActorArt.frame(row,pose)==row*8+pose);
  }
  check(ActorArt.pylonPose(30)==0);check(ActorArt.pylonPose(16)==0);check(ActorArt.pylonPose(15)==1);check(ActorArt.pylonPose(1)==1);check(ActorArt.pylonPose(0)==2);check(ActorArt.pylonPose(-1)==2);
  for(int[] pair:new int[][]{{-1,0},{8,0},{0,-1},{0,8}}){try{ActorArt.frame(pair[0],pair[1]);throw new AssertionError("invalid frame");}catch(IllegalArgumentException ex){check(true);}}
  System.out.println(n+" actor art checks passed");
 }
}
