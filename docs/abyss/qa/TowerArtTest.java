import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.TowerArt;
public class TowerArtTest {
 static int n;
 static void check(boolean yes){if(!yes)throw new AssertionError("case "+(n+1));n++;}
 public static void main(String[] args){
  for(int k=0;k<3;k++)for(int r=1;r<=2;r++){
   int t=TowerArt.terrain(k,r);check(TowerArt.isTower(t));check(TowerArt.frame(t)==2*k+r-1);check(TowerArt.kind(t)==k);check(TowerArt.rank(t)==r);check(TowerArt.blocks(t)==(k!=1));
  }
  check(!TowerArt.isTower(39));check(!TowerArt.isTower(46));check(TowerArt.frame(25)==-1);check(TowerArt.kind(11)==-1);check(TowerArt.rank(0)==0);
  for(int[] pair:new int[][]{{-1,1},{3,1},{0,0},{0,3}}){try{TowerArt.terrain(pair[0],pair[1]);throw new AssertionError("accepted invalid");}catch(IllegalArgumentException ex){check(true);}}
  System.out.println(n+" tower art checks passed");
 }
}
