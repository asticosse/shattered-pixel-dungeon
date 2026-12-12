/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.*;
import static com.shatteredpixel.shatteredpixeldungeon.abyss.progression.BastionTalents.*;
import static com.shatteredpixel.shatteredpixeldungeon.abyss.progression.BastionTalents.Node.*;
public class BastionTest {
    static int n;
    static void check(boolean yes){if(!yes)throw new AssertionError("case "+(n+1));n++;}
    static void invalid(String[] ids,int mask){try{CampState.restore(ids,new int[3],mask);}catch(IllegalArgumentException e){check(true);return;}throw new AssertionError("accepted invalid");}
    public static void main(String[] args){
        CampState s=new CampState();
        check(!s.buyTalent(TRAINING));check(!s.buyTalent(null));
        for(int i=2;i<=26;i++)check(s.claim("00000000-0000-4000-8000-000000000001",i));
        for(int i=2;i<=26;i++)check(s.claim("00000000-0000-4000-8000-000000000002",i));
        check(!s.buyTalent(SIGHT));check(s.buyTalent(TRAINING));check(!s.buyTalent(TRAINING));
        check(heroDamage(s.bastion())==1);check(s.buyTalent(ENDURANCE));check(health(s.bastion())==2);
        check(s.buyTalent(SIGHT));check(ballistaRange(s.bastion())==5);
        check(s.buyTalent(FORCE));check(ballistaDamage(s.bastion())==5);
        check(s.buyTalent(ARTILLERY));check(ballistaDamage(s.bastion())==7);
        check(s.buyTalent(FROST));check(frostDuration(s.bastion())==3);check(s.buyTalent(REPAIR));
        check(repair(s.bastion())==10);check(!s.buyTalent(NETWORK));check(frostRadius(s.bastion())==1);
        check(s.balance()==25);check(s.revision()==57);
        CampState restored=CampState.restore(s.claims(),s.levels(),s.bastion());check(restored.bastion()==s.bastion());check(restored.balance()==25);
        check(restored.buy(CampState.Building.WORKSHOP));check(restored.balance()==22);check(restored.revision()==58);
        CampState other=CampState.restore(s.claims(),new int[3],TRAINING.bit|ENDURANCE.bit|FROST.bit|REPAIR.bit|NETWORK.bit);
        check(frostRadius(other.bastion())==2);check(!other.buyTalent(ARTILLERY));check(other.buyTalent(SIGHT));check(other.buyTalent(FORCE));check(!other.buyTalent(ARTILLERY));
        invalid(s.claims(),256);invalid(s.claims(),-1);invalid(s.claims(),ARTILLERY.bit);invalid(s.claims(),255);invalid(new String[0],TRAINING.bit);
        check(CampState.restore(s.claims(),new int[3]).bastion()==0);
        check(ballistaDamage(0)==4);check(ballistaRange(0)==4);check(frostRadius(0)==1);check(frostDuration(0)==2);check(repair(0)==8);check(health(0)==0);check(heroDamage(0)==0);
        System.out.println(n+" bastion checks passed");
    }
}
