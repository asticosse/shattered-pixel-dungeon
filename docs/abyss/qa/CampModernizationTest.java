import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.*;
public final class CampModernizationTest{
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args){
  CampState c=new CampState();c.grantTestFragments();c.grantTestFragments();c.grantTestFragments();
  check(c.buy(CampState.Building.WORKSHOP)&&c.buy(CampState.Building.WORKSHOP),"workshop");
  for(BastionTalents.Node v:BastionTalents.Node.values())if(v!=BastionTalents.Node.NETWORK)check(c.buyTalent(v),"bastion "+v);
  for(GuardianTalents.Node v:new GuardianTalents.Node[]{GuardianTalents.Node.RESOLVE,GuardianTalents.Node.ARMOR,GuardianTalents.Node.REPAIR,GuardianTalents.Node.GUARD,GuardianTalents.Node.BULWARK})check(c.buyGuardian(v),"guardian "+v);
  check(c.startingTraps()==2,"workshop gives portable traps");
  check(BastionTalents.combatAccuracy(c.bastion())==2,"accuracy");
  check(BastionTalents.combatDamage(c.bastion())==4,"damage");
  check(BastionTalents.combatHealth(c.bastion())==4,"health");
  check(BastionTalents.combatEvasion(c.bastion())==1,"evasion");
  check(GuardianTalents.combatHealth(c.guardian())==4,"guardian health");
  check(GuardianTalents.combatEvasion(c.guardian())==3,"guardian evasion");
  CampState r=CampState.restore(c.claims(),c.levels(),c.bastion(),c.scout(),c.testGrants(),c.revisionOffset(),c.guardian());
  check(r.balance()==c.balance()&&r.revision()==c.revision()&&r.startingTraps()==2,"no fragment or revision loss");
  check(BastionTalents.combatDamage(0)==0&&GuardianTalents.combatHealth(0)==0,"no free bonuses");
  for(BastionTalents.Node v:BastionTalents.Node.values())check(!v.effect.toLowerCase().matches(".*(pylône|relais|baliste|runes).*"),"obsolete label");
  for(GuardianTalents.Node v:GuardianTalents.Node.values())check(!v.effect.toLowerCase().contains("pylône"),"obsolete guardian label");
  System.out.println("CampModernizationTest: "+n+" checks passed");
 }
}
