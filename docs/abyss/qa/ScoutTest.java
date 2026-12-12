/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.*;
import static com.shatteredpixel.shatteredpixeldungeon.abyss.progression.ScoutTalents.*;
import static com.shatteredpixel.shatteredpixeldungeon.abyss.progression.ScoutTalents.Node.*;
public class ScoutTest {
    static int n;
    static void check(boolean yes){if(!yes)throw new AssertionError("case "+(n+1));n++;}
    static void invalid(String[] ids,int mask){try{CampState.restore(ids,new int[3],0,mask);}catch(IllegalArgumentException e){check(true);return;}throw new AssertionError("invalid accepted");}
    static boolean near(float a,float b){return Math.abs(a-b)<0.00001f;}
    public static void main(String[] args){
        CampState s=new CampState();
        check(!s.buyScout(ACCURACY));check(!s.buyScout(null));
        for(int i=2;i<=26;i++)check(s.claim("00000000-0000-4000-8000-000000000001",i));
        for(int i=2;i<=26;i++)check(s.claim("00000000-0000-4000-8000-000000000002",i));
        check(!s.buyScout(SEARCH));check(s.buyScout(ACCURACY));check(!s.buyScout(ACCURACY));
        check(accuracy(s.scout())==2);check(s.buyScout(EVASION));check(evasion(s.scout())==1);
        check(s.buyScout(SEARCH));check(searchRadius(s.scout(),true)==1);check(searchRadius(s.scout(),false)==0);
        check(s.buyScout(TRAPS));check(near(trapChance(s.scout(),.3f),.4f));check(near(trapChance(s.scout(),.95f),1f));
        check(s.buyScout(EXPLORER));check(searchRadius(s.scout(),false)==1);
        check(s.buyScout(STRIDE));check(near(movement(s.scout(),1f),1.05f));check(s.buyScout(REFLEX));
        check(evasion(s.scout())==3);check(!s.buyScout(RUNNER));check(s.balance()==25);check(s.revision()==57);
        check(s.buyTalent(BastionTalents.Node.TRAINING));check(s.balance()==23);check(s.revision()==58);
        check(s.buy(CampState.Building.WORKSHOP));check(s.balance()==20);
        CampState restored=CampState.restore(s.claims(),s.levels(),s.bastion(),s.scout());
        check(restored.scout()==s.scout());check(restored.bastion()==s.bastion());check(restored.balance()==20);check(restored.revision()==59);
        CampState other=CampState.restore(s.claims(),new int[3],0,ACCURACY.bit|EVASION.bit|STRIDE.bit|REFLEX.bit|RUNNER.bit);
        check(near(movement(other.scout(),1f),1.2f));check(!other.buyScout(EXPLORER));check(other.buyScout(SEARCH));check(other.buyScout(TRAPS));check(!other.buyScout(EXPLORER));
        invalid(s.claims(),256);invalid(s.claims(),-1);invalid(s.claims(),EXPLORER.bit);invalid(s.claims(),255);invalid(new String[0],ACCURACY.bit);
        check(CampState.restore(s.claims(),new int[3],s.bastion()).scout()==0);
        check(accuracy(0)==0);check(evasion(0)==0);check(searchRadius(0,true)==0);check(searchRadius(0,false)==0);check(near(trapChance(0,.3f),.3f));check(near(movement(0,1f),1f));
        CampState debug=new CampState();check(debug.grantTestFragments());check(debug.balance()==20);check(debug.revision()==1);
        check(debug.buy(CampState.Building.WORKSHOP));check(debug.balance()==17);
        CampState migrated=CampState.restore(debug.claims(),debug.levels(),debug.bastion(),debug.scout(),debug.testGrants());
        check(migrated.balance()==17);check(migrated.revision()==2);check(migrated.claims().length==0);
        check(migrated.grantTestFragments());check(migrated.balance()==37);check(migrated.revision()==3);
        check(migrated.resetWouldRefund());int rev=migrated.revision();
        check(migrated.resetTestFragments());check(migrated.balance()==0);check(migrated.testGrants()==0);check(!migrated.reserve());check(migrated.revision()==rev+1);
        check(!migrated.resetTestFragments());
        CampState reset=CampState.restore(migrated.claims(),migrated.levels(),migrated.bastion(),migrated.scout(),0,migrated.revisionOffset());
        check(reset.revision()==rev+1);check(reset.grantTestFragments());check(reset.revision()==rev+2);
        check(s.grantTestFragments());int natural=s.balance()-20;int saved=s.scout();rev=s.revision();
        check(!s.resetWouldRefund());check(s.resetTestFragments());check(s.balance()==natural);check(s.scout()==saved);check(s.revision()==rev+1);
        CampState mixed=new CampState();check(mixed.claim("00000000-0000-4000-8000-000000000001",2));check(mixed.grantTestFragments());check(mixed.buy(CampState.Building.WORKSHOP));
        check(mixed.resetTestFragments());check(mixed.balance()==1);check(mixed.claims().length==1);
        check(!mixed.claim("00000000-0000-4000-8000-000000000001",2));
        System.out.println(n+" scout checks passed");
    }
}
