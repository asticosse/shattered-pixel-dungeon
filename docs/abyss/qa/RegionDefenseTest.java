/* SPDX-License-Identifier: GPL-3.0-or-later */
import static com.shatteredpixel.shatteredpixeldungeon.abyss.defense.RegionDefenseRules.*;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.CommandState;
public class RegionDefenseTest{
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
    public static void main(String[] args){
        for(int d=1;d<=24;d++){int r=(d-1)/5;check(region(d)==r);check(health(d,6)==6+4*r);check(damage(d,2)==2+r);check(accuracy(d,8)==8+2*r);}
        CommandState c=new CommandState();check(!c.use(true,true,1,1));check(c.use(true,true,1,3));check(c.remaining()==3);
        for(int i=0;i<3;i++)c.tick();check(c.available(true,true));
        System.out.println(n+" region checks passed");
    }
}
