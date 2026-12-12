/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.CommandState;
public final class CommandStateTest{
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
    static void invalid(int v){try{CommandState.restore(v);}catch(IllegalArgumentException ex){check(true);return;}throw new AssertionError("invalid cooldown");}
    public static void main(String[] args){
        CommandState s=new CommandState();
        check(s.remaining()==0);check(!s.available(false,true));check(!s.available(true,false));check(s.available(true,true));
        check(!s.use(false,true,1));check(!s.use(true,false,1));check(!s.use(true,true,0));check(!s.use(true,true,-1));check(s.remaining()==0);
        check(s.use(true,true,2));check(s.remaining()==4);check(!s.use(true,true,2));
        for(int i=3;i>=0;i--){s.tick();check(s.remaining()==i);s=CommandState.restore(s.remaining());check(s.available(true,true)==(i==0));}
        s.tick();check(s.remaining()==0);check(s.use(true,true,1));check(!s.available(true,false));
        check(CommandState.restore(0).available(true,true));invalid(-1);invalid(5);
        check(CommandState.focusedDamage(4)==4);check(CommandState.surgeRadius(2)==3);check(CommandState.surgeDuration(3)==4);
        System.out.println(n+" command checks passed");
    }
}
