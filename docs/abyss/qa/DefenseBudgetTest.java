/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.DefenseBudget;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.DefenseBudget.Kind;
public final class DefenseBudgetTest {
    private static int n;
    private static void check(boolean yes) { if (!yes) throw new AssertionError("case " + (n+1)); n++; }
    private static void invalid(String data) { try { DefenseBudget.decode(data); } catch (IllegalArgumentException ex) { check(true); return; } throw new AssertionError(data); }
    public static void main(String[] args) {
        DefenseBudget b = new DefenseBudget();
        check(b.remaining()==8); check(b.cells().length==0); check(Kind.BALLISTA.cost==5); check(Kind.FROST.cost==3);
        check(b.canBuild(10,Kind.BALLISTA)); check(b.remaining()==8); check(b.build(10,Kind.BALLISTA));
        check(b.remaining()==3); check(!b.build(10,Kind.FROST)); check(!b.build(11,Kind.BALLISTA));
        check(b.build(11,Kind.FROST)); check(b.remaining()==0); check(!b.build(12,Kind.FROST));
        check(b.kindAt(10)==Kind.BALLISTA); check(b.kindAt(11)==Kind.FROST); check(b.kindAt(99)==null);
        int[] cells=b.cells(); cells[0]=99; check(b.kindAt(10)==Kind.BALLISTA);
        DefenseBudget copy=DefenseBudget.decode(b.encode()); check(copy.remaining()==0); check(copy.encode().equals(b.encode()));
        check(!new DefenseBudget().build(-1,Kind.FROST)); check(!new DefenseBudget().build(1,null));
        check(DefenseBudget.decode("1|").remaining()==8);
        invalid(null); invalid("2|"); invalid("1|1:BALLISTA,1:FROST"); invalid("1|1:BALLISTA,2:BALLISTA");
        invalid("1|-1:FROST"); invalid("1|4:UNKNOWN"); invalid("1|4:FROST,");
        check(Kind.BALLISTA.blocks); check(!Kind.FROST.blocks);
        DefenseBudget maintenance=new DefenseBudget(5);
        check(maintenance.build(4,Kind.BALLISTA)); check(maintenance.remaining()==0);
        check(maintenance.refundAt(4)==2); check(maintenance.dismantle(4));
        check(maintenance.remaining()==2); check(!maintenance.dismantle(4));
        check(!maintenance.spend(0)); check(!maintenance.spend(-1)); check(!maintenance.spend(3));
        check(maintenance.spend(1)); check(maintenance.remaining()==1);
        check(maintenance.collect(2)); check(maintenance.remaining()==3);
        check(maintenance.build(5,Kind.FROST)); check(maintenance.remaining()==0);
        check(maintenance.dismantle(5)); check(maintenance.remaining()==1);
        check(DefenseBudget.decode(maintenance.encode()).remaining()==1);
        check(DefenseBudget.decode("2|5|3|10:BALLISTA").remaining()==3);
        invalid("3|5|0|-1|"); invalid("3|5|0|6|"); invalid("3|5|0|3|1:FROST");
        System.out.println(n+" defense budget checks passed");
    }
}
