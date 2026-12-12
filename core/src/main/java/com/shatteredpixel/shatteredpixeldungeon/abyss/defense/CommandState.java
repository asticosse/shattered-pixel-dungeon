/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
/** Shared cooldown in relay ticks. No command is consumed for an invalid target. */
public final class CommandState {
    public static final int COOLDOWN=4;
    private int remaining;
    public int remaining(){return remaining;}
    public boolean available(boolean active,boolean intact){return active&&intact&&remaining==0;}
    public boolean use(boolean active,boolean intact,int eligible){
        return use(active,intact,eligible,COOLDOWN);
    }
    public boolean use(boolean active,boolean intact,int eligible,int cooldown){
        if(!available(active,intact)||eligible<=0||cooldown<2||cooldown>COOLDOWN)return false;
        remaining=cooldown;return true;
    }
    public void tick(){if(remaining>0)remaining--;}
    public static CommandState restore(int value){
        if(value<0||value>COOLDOWN)throw new IllegalArgumentException("invalid command cooldown");
        CommandState s=new CommandState();s.remaining=value;return s;
    }
    public static int focusedDamage(int base){return Math.max(1,base);}
    public static int surgeRadius(int base){return base+1;}
    public static int surgeDuration(int base){return base+1;}
}
