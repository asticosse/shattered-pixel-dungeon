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
    public int remaining() {
        int n=INITIAL;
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
        StringBuilder s=new StringBuilder("1|");
        for (Map.Entry<Integer,Kind> e:builds.entrySet()) {
            if (s.length()>2) s.append(',');
            s.append(e.getKey()).append(':').append(e.getValue().name());
        }
        return s.toString();
    }
    public static DefenseBudget decode(String data) {
        if (data==null || data.length()>128 || !data.startsWith("1|")) throw new IllegalArgumentException("invalid defense ledger");
        DefenseBudget b=new DefenseBudget();
        if (data.length()==2) return b;
        for (String item:data.substring(2).split(",",-1)) {
            String[] parts=item.split(":",-1);
            if (parts.length!=2 || !b.build(Integer.parseInt(parts[0]),Kind.valueOf(parts[1]))) throw new IllegalArgumentException("invalid construction");
        }
        return b;
    }
}
