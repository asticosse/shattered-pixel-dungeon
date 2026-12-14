/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.encounters;
public final class CryptTrapRules {
 private CryptTrapRules(){}
 public static int damage(int depth,int hp,boolean artificer){int normal=2+Math.max(1,Math.min(24,depth))/4;return Math.min(Math.max(0,hp-1),artificer?(normal+1)/2:normal);}
 public static int crippleTurns(boolean artificer){return artificer?1:3;}
}
