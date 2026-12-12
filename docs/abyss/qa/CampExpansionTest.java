/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.*;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.CampState.Building;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.PactRules.Kind;
public class CampExpansionTest {
    static int n;
    static void check(boolean yes){if(!yes)throw new AssertionError("case "+(n+1));n++;}
    static void invalid(String[] ids,int[] levels){try{CampState.restore(ids,levels);}catch(IllegalArgumentException e){check(true);return;}throw new AssertionError("bad profile accepted");}
    public static void main(String[] args){
        CampState c=new CampState();
        String id="00000000-0000-4000-8000-000000000001";
        check(c.nextCost(Building.WORKSHOP)==3);check(!c.buy(Building.SANCTUARY));
        for(int i=2;i<=23;i++)check(c.claim(id,i));
        check(c.balance()==22);check(!c.claim(id,2));
        check(c.buy(Building.WORKSHOP));check(c.reserve());check(c.level(Building.WORKSHOP)==1);check(c.nextCost(Building.WORKSHOP)==5);
        CampState legacy=CampState.restore(c.claims(),true);check(legacy.balance()==19);check(legacy.level(Building.WORKSHOP)==1);check(legacy.revision()==23);
        check(c.buy(Building.WORKSHOP));check(c.nextCost(Building.WORKSHOP)==0);check(!c.buy(Building.WORKSHOP));
        check(c.buy(Building.SANCTUARY));check(c.buy(Building.SANCTUARY));check(c.buy(Building.QUARTERMASTER));check(c.buy(Building.QUARTERMASTER));
        check(c.balance()==0);check(c.revision()==28);check(c.healthBonus()==4);check(c.startingGold()==80);check(c.reserveBonus()==2);
        int[] levels=c.levels();levels[0]=0;check(c.reserveBonus()==2);
        CampState restored=CampState.restore(c.claims(),c.levels());check(restored.balance()==0);check(restored.revision()==28);check(restored.healthBonus()==4);
        invalid(c.claims(),new int[]{3,0,0});invalid(c.claims(),new int[]{-1,0,0});invalid(new String[0],new int[]{1,0,0});invalid(c.claims(),new int[]{0});
        check(PactRules.restore("",true)==Kind.BLOOD);check(PactRules.restore("",false)==Kind.NONE);check(PactRules.restore("UNKNOWN",true)==Kind.BLOOD);
        check(PactRules.health(Kind.BLOOD,21)==15);check(PactRules.health(Kind.WEAKNESS,21)==21);check(PactRules.damage(Kind.WEAKNESS,9)==6);check(PactRules.damage(Kind.BLOOD,9)==9);check(PactRules.damage(Kind.WEAKNESS,0)==0);check(PactRules.speed(Kind.BURDEN,1f)==0.8f);check(PactRules.speed(Kind.BLOOD,1f)==1f);
        for(int j=0;j<3;j++){String u=new java.util.UUID(j,0).toString();check(PactRules.choose(u,Kind.NONE)!=Kind.NONE);check(PactRules.choose(u,Kind.BLOOD)==Kind.NONE);}
        check(PactRules.choose(new java.util.UUID(0,99).toString(),Kind.NONE)==Kind.NONE);
        check(PactRules.choose("",Kind.NONE)==Kind.NONE);
        String eligible=new java.util.UUID(0,0).toString();
        check(PactRules.choose(eligible,Kind.NONE,PactRules.Preference.REFUSE)==Kind.NONE);
        for(PactRules.Preference p:PactRules.Preference.values())if(p!=PactRules.Preference.RANDOM&&p!=PactRules.Preference.REFUSE)check(PactRules.choose(eligible,Kind.NONE,p).name().equals(p.name()));
        check(PactRules.choose(eligible,Kind.BLOOD,PactRules.Preference.HORDE)==Kind.NONE);
        check(PactRules.choose(new java.util.UUID(0,99).toString(),Kind.NONE,PactRules.Preference.HORDE)==Kind.NONE);
        check(PactRules.preference("")==PactRules.Preference.RANDOM);check(PactRules.preference("REFUSE")==PactRules.Preference.REFUSE);
        check(PactRules.champion(Kind.HORDE,3,6));check(!PactRules.champion(Kind.HORDE,2,6));check(!PactRules.champion(Kind.BLOOD,3,6));
        System.out.println(n+" camp expansion checks passed");
    }
}
