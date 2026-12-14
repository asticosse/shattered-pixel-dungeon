/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.encounters;
import java.util.Random;
public final class EncounterRules {
 private EncounterRules(){}
 public enum Room { ARENA, RUNES, CRYPT, PACT }
 public enum Event {
  MERCHANT(false), RELIC(false), TREASURE(false), ECHO(false),
  RIFT(true), DOUBLE(true), FORGE(true), DEBT(true);
  public final boolean legendary;
  Event(boolean legendary){this.legendary=legendary;}
 }
 public static Room room(int roll){if(roll<0||roll>=4)throw new IllegalArgumentException("room roll");return Room.values()[roll];}
 public static Event event(int roll,int choice){if(roll<0||roll>=100000)throw new IllegalArgumentException("event roll");return roll==0?Event.values()[4+Math.floorMod(choice,4)]:roll<=10?Event.values()[Math.floorMod(choice,4)]:null;}
 public static int[] runes(int depth,long seed){return shuffled(4+Math.min(2,Math.max(0,depth-1)/8),seed);}
 public static int advance(int[] sequence,int step,int rune){if(step>=sequence.length)return sequence.length;return step>=0&&sequence[step]==rune?step+1:0;}
 public static int[] contracts(long seed){return java.util.Arrays.copyOf(shuffled(5,seed^0x9E3779B97F4A7C15L),3);}
 private static int[] shuffled(int size,long seed){int[] a=new int[size];for(int i=0;i<size;i++)a[i]=i;Random rng=new Random(seed);for(int i=size-1;i>0;i--){int j=rng.nextInt(i+1),t=a[i];a[i]=a[j];a[j]=t;}return a;}
 public static boolean trapArmed(int row,int lane,long tick){return lane!=Math.floorMod(Math.floorDiv(tick,3)+row,3);}
}
