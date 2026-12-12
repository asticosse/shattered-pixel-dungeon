/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.progression;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
public final class CampState {
    public static final int COST=3;
    private final Set<String> claims=new LinkedHashSet<>();
    private boolean reserve;
    public boolean reserve() { return reserve; }
    public int balance() { return claims.size()-(reserve?COST:0); }
    public int revision() { return claims.size()+(reserve?1:0); }
    public boolean claim(String run,int depth) {
        if (depth<2 || depth>26 || run==null || claims.size()>=100000) return false;
        try { return claims.add(UUID.fromString(run).toString()+":"+depth); }
        catch (IllegalArgumentException ex) { return false; }
    }
    public boolean buyReserve() { if (reserve || balance()<COST) return false; reserve=true; return true; }
    public String[] claims() { return claims.toArray(new String[0]); }
    public static CampState restore(String[] ids,boolean reserve) {
        if(ids==null || ids.length>100000) throw new IllegalArgumentException("invalid camp");
        CampState s=new CampState();
        for(String id:ids) {
            String[] parts=id.split(":",-1);
            if(parts.length!=2 || !s.claim(parts[0],Integer.parseInt(parts[1]))) throw new IllegalArgumentException("invalid claim");
        }
        if(reserve && !s.buyReserve()) throw new IllegalArgumentException("invalid purchase");
        return s;
    }
}
