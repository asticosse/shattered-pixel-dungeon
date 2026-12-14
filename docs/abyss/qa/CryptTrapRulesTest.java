import com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.CryptTrapRules;
public class CryptTrapRulesTest {
 public static void main(String[] args){int n=0;
  for(int d=1;d<=24;d++)for(int hp=1;hp<=100;hp++){
   int normal=CryptTrapRules.damage(d,hp,false),expert=CryptTrapRules.damage(d,hp,true);
   if(normal!=Math.min(hp-1,2+d/4)||expert!=Math.min(hp-1,(2+d/4+1)/2)||expert>normal||normal>=hp)throw new AssertionError("damage cap and class reduction");n++;
  }
  if(CryptTrapRules.crippleTurns(false)!=3||CryptTrapRules.crippleTurns(true)!=1)throw new AssertionError("cripple duration");n++;
  System.out.println("CryptTrapRulesTest: "+n+" checks passed");
 }
}
