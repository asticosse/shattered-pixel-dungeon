/* SPDX-License-Identifier: GPL-3.0-or-later */
import static com.shatteredpixel.shatteredpixeldungeon.abyss.defense.TowerRules.*;
public class TowerRulesTest{
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
    public static void main(String[] args){
        check(damage(4,1)==4);check(damage(4,2)==6);check(damage(9,2)==11);
        check(range(4,1)==4);check(range(4,2)==5);check(range(6,2)==7);
        check(frostRadius(1,1)==1);check(frostRadius(1,2)==2);check(frostRadius(3,2)==4);
        check(frostDuration(2,1)==2);check(frostDuration(2,2)==3);check(frostDuration(5,2)==6);
        check(MOVE_RADIUS==2);check(MOVE_TURNS==2);
        check(teslaDamage(1)==2);check(teslaDamage(2)==3);check(teslaRadius(1)==2);check(teslaRadius(2)==3);check(TESLA_TARGETS==3);
        System.out.println(n+" tower rule checks passed");
    }
}
