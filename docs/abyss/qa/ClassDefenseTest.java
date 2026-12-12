/* SPDX-License-Identifier: GPL-3.0-or-later */
import static com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ClassDefenseRules.*;
public class ClassDefenseTest{
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
    public static void main(String[] args){
        for(int p=0;p<=2;p++){
            check(repair(8,p)==8+2*p);
            check(frostDuration(2,p)==2+p);
            check(frostRadius(1,p)==1+(p==2?1:0));
            check(ballistaDamage(4,p)==4+p);
            check(ballistaRange(4,p)==4+(p==2?1:0));
            check(attackBonus(p,true)==p);check(attackBonus(p,false)==0);
            check(Math.abs(movement(1f,p)-(1f+.05f*p))<.00001f);
            check(guardedDamage(3,p,true)==3-(p==2?1:0));check(guardedDamage(3,p,false)==3);
            check(guardedDamage(1,p,true)==1);check(mitigation(2,p)==2-(p==2?1:0));
        }
        check(repair(10,3)==14);check(ballistaDamage(7,2)==9);check(frostRadius(2,2)==3);
        check(attackBonus(-1,true)==0);check(mitigation(0,2)==0);check(guardedDamage(0,2,true)==0);
        System.out.println(n+" class defense checks passed");
    }
}
