/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import java.util.LinkedHashMap;
import java.util.Map;

/** Floor-local construction ledger. Prices are provisional; no refund on retry. */
public final class DefenseBudget {
    public enum Kind {
        BALLISTA(5,true), FROST(3,false);
        public final int cost;
        public final boolean blocks;
        Kind(int cost, boolean blocks) { this.cost=cost; this.blocks=blocks; }
    }
    public static final int INITIAL = 8;
    private final Map<Integer,Kind> builds = new LinkedHashMap<>();
    private final int base;
    private int collected;
    public DefenseBudget() { this(INITIAL); }
    public DefenseBudget(int base) {
        if (base != 5 && base != 6 && base != 8) throw new IllegalArgumentException("invalid reserve");
        this.base=base;
    }
    public int total() { return base + ((collected & 1)!=0 ? 1:0) + ((collected & 2)!=0 ? 2:0); }
    public boolean collect(int amount) {
        if (base==8 || (amount!=1 && amount!=2) || (collected & amount)!=0) return false;
        collected |= amount; return true;
    }
    public int remaining() {
        int n=total();
        for (Kind k:builds.values()) n-=k.cost;
        return n;
    }
    public Kind kindAt(int cell) { return builds.get(cell); }
    public int[] cells() {
        int[] result=new int[builds.size()]; int i=0;
        for (int c:builds.keySet()) result[i++]=c;
        return result;
    }
    public boolean canBuild(int cell, Kind kind) {
        return cell>=0 && kind!=null && !builds.containsKey(cell) && remaining()>=kind.cost;
    }
    public boolean build(int cell, Kind kind) {
        if (!canBuild(cell,kind)) return false;
        builds.put(cell,kind); return true;
    }
    public String encode() {
        StringBuilder s=new StringBuilder("2|").append(base).append('|').append(collected).append('|');
        int prefix=s.length();
        for (Map.Entry<Integer,Kind> e:builds.entrySet()) {
            if (s.length()>prefix) s.append(',');
            s.append(e.getKey()).append(':').append(e.getValue().name());
        }
        return s.toString();
    }
    public static DefenseBudget decode(String data) {
        if (data==null || data.length()>128) throw new IllegalArgumentException("invalid defense ledger");
        DefenseBudget b;
        String items;
        if (data.startsWith("1|")) { b=new DefenseBudget(); items=data.substring(2); }
        else {
            String[] parts=data.split("\\|",-1);
            if (parts.length!=4 || !"2".equals(parts[0])) throw new IllegalArgumentException("invalid defense schema");
            b=new DefenseBudget(Integer.parseInt(parts[1]));
            int mask=Integer.parseInt(parts[2]);
            if (mask<0 || mask>3 || (b.base==8 && mask!=0)) throw new IllegalArgumentException("invalid material mask");
            b.collected=mask; items=parts[3];
        }
        if (items.isEmpty()) return b;
        for (String item:items.split(",",-1)) {
            String[] parts=item.split(":",-1);
            if (parts.length!=2 || !b.build(Integer.parseInt(parts[0]),Kind.valueOf(parts[1]))) throw new IllegalArgumentException("invalid construction");
        }
        return b;
    }
}
