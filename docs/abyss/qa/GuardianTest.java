/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.*;
import static com.shatteredpixel.shatteredpixeldungeon.abyss.progression.GuardianTalents.*;
import static com.shatteredpixel.shatteredpixeldungeon.abyss.progression.GuardianTalents.Node.*;
public class GuardianTest {
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
    public static void main(String[] args){
        CampState s=new CampState();check(!s.buyGuardian(RESOLVE));check(s.grantTestFragments());check(s.grantTestFragments());
        check(!s.buyGuardian(ARMOR));check(s.buyGuardian(RESOLVE));check(s.buyGuardian(ARMOR));check(s.buyGuardian(REPAIR));check(s.buyGuardian(GUARD));check(s.buyGuardian(BULWARK));
        check(!s.buyGuardian(SURVIVOR));check(s.buyGuardian(VITALITY));check(s.buyGuardian(RESILIENCE));check(!s.buyGuardian(SURVIVOR));
        check(s.balance()==15);check(health(s.guardian())==5);check(repair(s.guardian(),8)==10);
        check(relayDamage(s.guardian(),5,true)==3);check(relayDamage(s.guardian(),1,true)==1);check(relayDamage(s.guardian(),5,false)==5);
        check(defense(s.guardian(),5,true)==3);check(defense(s.guardian(),5,false)==4);
        CampState copy=CampState.restore(s.claims(),s.levels(),s.bastion(),s.scout(),s.testGrants(),s.revisionOffset(),s.guardian());
        check(copy.guardian()==s.guardian());check(copy.balance()==15);check(copy.revision()==s.revision());
        check(copy.resetTestFragments());check(copy.guardian()==0);check(copy.balance()==0);
        int m=RESOLVE.bit|ARMOR.bit|VITALITY.bit|RESILIENCE.bit|SURVIVOR.bit;
        check(valid(m));check(!valid(m|BULWARK.bit));check(!valid(SURVIVOR.bit));check(!valid(256));check(cost(m)==18);
        check(defense(m,6,true)==2);check(defense(m,1,true)==0);check(defense(0,5,true)==5);
        check(CampState.restore(new String[0],new int[3],0,0,0,0).guardian()==0);
        System.out.println(n+" guardian checks passed");
    }
}
