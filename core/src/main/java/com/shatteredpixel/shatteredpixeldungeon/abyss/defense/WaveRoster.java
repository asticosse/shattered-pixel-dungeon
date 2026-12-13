/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
/** Deterministic roster, indexed by the next spawn ordinal. */
public final class WaveRoster {
    public enum Kind { BASIC, SWIFT, GUARD, SABOTEUR, CHARGER, PROTECTOR }
    private WaveRoster() {}
    // Smaller waves retain distinct roles without the obsolete tower saboteur.
    public static Kind arenaKind(int depth,int wave,int ordinal){
        if(depth<1||wave<1||wave>3||ordinal<0)return Kind.BASIC;
        if(wave==3&&ordinal==2&&depth>=3)return Kind.CHARGER;
        if(wave==3&&ordinal==3&&depth>=2)return Kind.GUARD;
        if(wave>=2&&ordinal==1&&depth>=2)return Kind.SWIFT;
        return Kind.BASIC;
    }
    public static Kind kind(int depth,int wave,int ordinal) {
        if(depth<1||wave<1||wave>3||ordinal<0)return Kind.BASIC;
        if(wave==3&&ordinal==5)return Kind.SABOTEUR;
        if(depth>=2&&wave>=2&&ordinal==3)return Kind.CHARGER;
        if(depth>=3&&wave==3&&ordinal==4)return Kind.PROTECTOR;
        if(depth<2)return Kind.BASIC;
        if(wave==3 && ordinal%3==2)return Kind.GUARD;
        if((depth>=3 || wave>=2) && ordinal%3==1)return Kind.SWIFT;
        if(depth>=4 && wave==3 && ordinal==0)return Kind.GUARD;
        return Kind.BASIC;
    }
}
