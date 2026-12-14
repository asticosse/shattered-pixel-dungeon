/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;

import java.util.Random;

/** Independent room layout; no hazards may block the way back. */
public final class RiftRules {
 public static final int BRANCH=2,SIZE=9,ENTRY=7*SIZE+4,REWARD=SIZE+4;
 public static final int WALL=0,FLOOR=1,WATER=2,DECO=3;
 private RiftRules(){}
 public static boolean canEnter(int depth,int branch,boolean generated){return branch==0&&depth>=1&&depth<=24&&depth%5!=0&&!generated;}
 public static final class Layout {
  private final int[] tiles;
  public final boolean guardian;
  private Layout(int[] tiles,boolean guardian){this.tiles=tiles;this.guardian=guardian;}
  public int[] tiles(){return tiles.clone();}
 }
 public static Layout layout(long seed){
  Random rng=new Random(seed);boolean guardian=rng.nextBoolean();int[] map=new int[SIZE*SIZE];
  for(int y=1;y<SIZE-1;y++)for(int x=1;x<SIZE-1;x++){
   int tile=FLOOR;
   if(x==1||x==SIZE-2){int roll=rng.nextInt(5);tile=roll==0?WALL:roll==1?WATER:roll==2?DECO:FLOOR;}
   else if(x==2||x==SIZE-3){int roll=rng.nextInt(5);tile=roll==0?WATER:roll==1?DECO:FLOOR;}
   else if(x!=4&&rng.nextInt(6)==0)tile=DECO;
   map[y*SIZE+x]=tile;
  }
  map[ENTRY]=map[REWARD]=FLOOR;
  return new Layout(map,guardian);
 }
}
