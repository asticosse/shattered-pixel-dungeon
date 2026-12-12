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
        DefenseBudget upgraded=new DefenseBudget(7);
        check(upgraded.collect(1));check(upgraded.collect(2));check(upgraded.build(20,Kind.BALLISTA));
        check(upgraded.rankAt(20)==1);check(upgraded.canUpgrade(20));check(upgraded.upgrade(20));check(upgraded.rankAt(20)==2);
        check(upgraded.remaining()==3);check(!upgraded.upgrade(20));check(upgraded.build(21,Kind.FROST));check(upgraded.remaining()==0);
        check(!upgraded.upgrade(21));check(!upgraded.move(20,21));check(!upgraded.move(20,-1));check(!upgraded.move(20,20));check(!upgraded.move(99,22));
        check(upgraded.move(20,22));check(upgraded.rankAt(20)==0);check(upgraded.rankAt(22)==2);check(upgraded.remaining()==0);
        DefenseBudget restored=DefenseBudget.decode(upgraded.encode());check(restored.encode().equals(upgraded.encode()));check(restored.rankAt(22)==2);check(restored.remaining()==0);
        check(restored.dismantle(22));check(restored.rankAt(22)==0);check(restored.remaining()==2);check(restored.upgrade(21));check(restored.remaining()==0);
        check(DefenseBudget.decode(restored.encode()).rankAt(21)==2);
        check(DefenseBudget.decode("3|5|0|0|3:FROST").rankAt(3)==1);
        invalid("4|8|0|0|1:FROST:2");invalid("4|8|0|2|1:FROST:3");invalid("4|8|0|2|1:FROST:2,2:FROST:2");invalid("4|8|0|0|1:FROST");
        DefenseBudget electric=new DefenseBudget(6);check(electric.build(4,Kind.TESLA));check(electric.remaining()==2);check(electric.upgrade(4));check(electric.move(4,5));check(DefenseBudget.decode(electric.encode()).kindAt(5)==Kind.TESLA);check(DefenseBudget.decode(electric.encode()).rankAt(5)==2);check(electric.dismantle(5));check(electric.remaining()==2);
        System.out.println(n+" defense budget checks passed");
    }
}
