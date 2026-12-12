/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import java.util.LinkedHashMap;
import java.util.Map;

/** Floor-local construction ledger. Prices are provisional; no refund on retry. */
public final class DefenseBudget {
    public enum Kind {
        BALLISTA(5,true), FROST(3,false), TESLA(4,true);
        public final int cost;
        public final boolean blocks;
        Kind(int cost, boolean blocks) { this.cost=cost; this.blocks=blocks; }
    }
    public static final int INITIAL = 8;
    private final Map<Integer,Kind> builds = new LinkedHashMap<>();
    private final java.util.Set<Integer> upgraded=new java.util.HashSet<>();
    public static final int UPGRADE_COST=2;
    private final int base;
    private int collected;
    private int spent; // irreversible repair and dismantling losses
    public DefenseBudget() { this(INITIAL); }
    public DefenseBudget(int base) {
        if (base != 5 && base != 6 && base != 7 && base != 8) throw new IllegalArgumentException("invalid reserve");
        this.base=base;
    }
    public int total() { return base + ((collected & 1)!=0 ? 1:0) + ((collected & 2)!=0 ? 2:0); }
    public boolean collect(int amount) {
        if (base==8 || (amount!=1 && amount!=2) || (collected & amount)!=0) return false;
        collected |= amount; return true;
    }
    public int remaining() {
        int n=total()-spent;
        for (Kind k:builds.values()) n-=k.cost;
        return n;
    }
    public Kind kindAt(int cell) { return builds.get(cell); }
    public int rankAt(int cell){return kindAt(cell)==null?0:upgraded.contains(cell)?2:1;}
    public boolean canUpgrade(int cell){return rankAt(cell)==1&&remaining()>=UPGRADE_COST;}
    public boolean upgrade(int cell){
        if(!canUpgrade(cell))return false;
        spent+=UPGRADE_COST;upgraded.add(cell);return true;
    }
    public boolean move(int from,int to){
        if(from==to||to<0||kindAt(from)==null||kindAt(to)!=null)return false;
        Kind kind=builds.remove(from);
        builds.put(to,kind);
        if(upgraded.remove(from))upgraded.add(to);
        return true;
    }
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
    public boolean spend(int amount) {
        if (amount<=0 || amount>remaining()) return false;
        spent+=amount; return true;
    }
    public int refundAt(int cell) {
        Kind k=kindAt(cell); return k==null?0:k.cost/2;
    }
    public boolean dismantle(int cell) {
        Kind k=builds.remove(cell);
        if(k==null) return false;
        upgraded.remove(cell);
        spent+=k.cost-k.cost/2; return true;
    }
    public String encode() {
        StringBuilder s=new StringBuilder("4|").append(base).append('|').append(collected).append('|').append(spent).append('|');
        int prefix=s.length();
        for (Map.Entry<Integer,Kind> e:builds.entrySet()) {
            if (s.length()>prefix) s.append(',');
            s.append(e.getKey()).append(':').append(e.getValue().name()).append(':').append(rankAt(e.getKey()));
        }
        return s.toString();
    }
    public static DefenseBudget decode(String data) {
        if (data==null || data.length()>128) throw new IllegalArgumentException("invalid defense ledger");
        DefenseBudget b;
        String items;
        boolean v4=false;
        if (data.startsWith("1|")) { b=new DefenseBudget(); items=data.substring(2); }
        else {
            String[] parts=data.split("\\|",-1);
            boolean v2=parts.length==4 && "2".equals(parts[0]);
            boolean v3=parts.length==5 && "3".equals(parts[0]);
            v4=parts.length==5 && "4".equals(parts[0]);
            if (!v2 && !v3 && !v4) throw new IllegalArgumentException("invalid defense schema");
            b=new DefenseBudget(Integer.parseInt(parts[1]));
            int mask=Integer.parseInt(parts[2]);
            if (mask<0 || mask>3 || (b.base==8 && mask!=0)) throw new IllegalArgumentException("invalid material mask");
            b.collected=mask;
            if(v3||v4) {
                b.spent=Integer.parseInt(parts[3]);
                if(b.spent<0 || b.spent>b.total()) throw new IllegalArgumentException("invalid spending");
            }
            items=parts[(v3||v4)?4:3];
        }
        if (items.isEmpty()) return b;
        for (String item:items.split(",",-1)) {
            String[] parts=item.split(":",-1);
            if(parts.length!=(v4?3:2))throw new IllegalArgumentException("invalid construction");
            int cell=Integer.parseInt(parts[0]);
            if(!b.build(cell,Kind.valueOf(parts[1])))throw new IllegalArgumentException("invalid construction");
            if(v4){
                int rank=Integer.parseInt(parts[2]);
                if(rank<1||rank>2)throw new IllegalArgumentException("invalid rank");
                if(rank==2)b.upgraded.add(cell);
            }
        }
        if((long)b.upgraded.size()*UPGRADE_COST>b.spent)throw new IllegalArgumentException("unpaid upgrades");
        return b;
    }
}
