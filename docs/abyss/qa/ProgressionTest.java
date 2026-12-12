/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.DefenseBudget;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.*;
public class ProgressionTest {
    static int n;
    static void check(boolean b) { if(!b)throw new AssertionError("case "+(n+1)); n++; }
    public static void main(String[] args) {
        DefenseBudget b=new DefenseBudget(5);
        check(b.remaining()==5);check(b.collect(2));check(!b.collect(2));check(b.collect(1));check(b.total()==8);
        check(b.build(8,DefenseBudget.Kind.BALLISTA));check(b.remaining()==3);
        DefenseBudget c=DefenseBudget.decode(b.encode());check(c.remaining()==3);check(!c.collect(1));check(!c.collect(2));
        check(DefenseBudget.decode("1|").total()==8);check(new DefenseBudget(6).total()==6);
        String id="00000000-0000-4000-8000-000000000001";
        CampState s=new CampState();check(!s.claim(id,1));check(s.claim(id,2));check(!s.claim(id,2));check(!s.buyReserve());
        check(s.claim(id,3));check(s.claim(id,4));check(s.balance()==3);check(s.buyReserve());check(s.reserve());check(s.balance()==0);check(!s.buyReserve());
        CampState restored=CampState.restore(s.claims(),s.reserve());check(restored.reserve());check(!restored.claim(id,3));check(restored.revision()==4);
        int offered=0; for(int i=0;i<100;i++){String u=new java.util.UUID(0,i).toString();if(PactRules.offered(u,false))offered++;check(!PactRules.offered(u,true));}
        check(offered==15);check(!PactRules.offered("",false));check(PactRules.reducedHealth(20)==15);check(PactRules.reducedHealth(1)==1);
        System.out.println(n+" progression checks passed");
    }
}
