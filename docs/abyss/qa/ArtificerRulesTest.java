import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ArtificerRules;
public final class ArtificerRulesTest{
 static int n; static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args){
  check(ArtificerRules.damage(2,0,0,false)==2,"ordinary damage unchanged");
  check(ArtificerRules.damage(2,2,3,true)==5,"sapper damage");
  check(ArtificerRules.range(3,2,3)==5,"range");
  check(ArtificerRules.frost(2,2,3)==7,"frost");
  check(ArtificerRules.targets(2,2)==3,"arc");
  check(ArtificerRules.targets(1,2)==1,"single-target unchanged");
  check(ArtificerRules.capacity(0)==4&&ArtificerRules.capacity(3)==5,"cap");
  check(ArtificerRules.cooldown(0,0)==3&&ArtificerRules.cooldown(3,3)==1,"cooldown floor");
  check(ArtificerRules.incoming(4,2,3)==1&&ArtificerRules.incoming(0,2,3)==0,"damage floor");
  check(ArtificerRules.actionTime(0,0)==1f&&ArtificerRules.actionTime(2,3)>=.5f,"time floor");
  check(ArtificerRules.repair(6,5,4)==6&&ArtificerRules.repair(6,0,4)==0,"no resurrection");
  check(ArtificerRules.afterPulse(0,3)==3&&ArtificerRules.afterPulse(2,3)==3&&ArtificerRules.afterPulse(4,3)==4,"pulse resets cooldown without shortening it");
  check(ArtificerRules.shieldGrant(0,4)==4&&ArtificerRules.shieldGrant(2,4)==2&&ArtificerRules.shieldGrant(8,4)==0,"ward cannot stack without limit");
  for(int i=0;i<100;i++)check(ArtificerRules.repair(8,3,i)<=8,"repair capped");
  System.out.println("ArtificerRulesTest: "+n+" checks passed");
 }
}
