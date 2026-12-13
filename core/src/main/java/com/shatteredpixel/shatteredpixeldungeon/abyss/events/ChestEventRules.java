/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;

/** Stable independent roll per run/depth/chest; no gameplay RNG consumed. */
public final class ChestEventRules {
    private ChestEventRules(){}
    public enum Kind { NONE, MIMIC, CHOICE, ELITE, CACHE, CURSED, MAP, SACRIFICE, SHRINE, ALCHEMIST, DESTINY }
    public static final int CHANCE=6, MAX_EVENTS=3, MIN_GAP=3;
    private static final int VALID_MASK=0x1fffffe;
    public static boolean validDepth(int d){return d>=2&&d<=24&&d%5!=0;}
    public static int sanitize(int mask){
        int clean=0;
        for(int d=2;d<=24;d++)if((mask&(1<<d))!=0&&available(clean,d))clean|=1<<d;
        return clean;
    }
    public static boolean available(int mask,int depth){
        if(!validDepth(depth)||Integer.bitCount(mask&VALID_MASK)>=MAX_EVENTS)return false;
        int region=(depth-1)/5;
        for(int d=2;d<=24;d++)if((mask&(1<<d))!=0&&(Math.abs(depth-d)<MIN_GAP||(d-1)/5==region))return false;
        return true;
    }
    public static int record(int mask,int depth){return available(mask,depth)?mask|1<<depth:mask;}
    static long mix(long x){x^=x>>>33;x*=0xff51afd7ed558ccdL;x^=x>>>33;x*=0xc4ceb9fe1a85ec53L;return x^(x>>>33);}
    public static Kind roll(String run,int depth,int pos,int mask){
        if(run==null||run.isEmpty()||pos<0||!available(mask,depth))return Kind.NONE;
        long seed=mix(((long)run.hashCode()<<32)^((long)depth<<20)^pos);
        if(Math.floorMod(seed,100L)>=CHANCE)return Kind.NONE;
        int kind=(int)Math.floorMod(mix(seed),100L);
        return kind<18?Kind.MIMIC:kind<28?Kind.CHOICE:kind<48?Kind.ELITE:kind<55?Kind.CACHE:
            kind<63?Kind.CURSED:kind<70?Kind.MAP:kind<78?Kind.SACRIFICE:kind<86?Kind.SHRINE:kind<93?Kind.ALCHEMIST:Kind.DESTINY;
    }
    public static int eliteHealth(int depth){return 18+3*Math.max(0,Math.min(24,depth));}
    public static int eliteDamageMin(int depth){return 2+Math.max(0,Math.min(24,depth))/3;}
    public static int eliteDamageMax(int depth){return 5+Math.max(0,Math.min(24,depth))/2;}
    public static int sacrificeCost(int maxHp){return Math.max(1,(Math.max(1,maxHp)+4)/5);}
    public static boolean canSacrifice(int hp,int maxHp){return hp>sacrificeCost(maxHp);}
    public static int blessingTurns(int depth){return 8+Math.max(0,Math.min(24,depth))/3;}
    public static int gold(int depth){return 25+5*Math.max(0,Math.min(24,depth));}
}
