/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;
import java.util.*;
public final class MerchantStock {
 private final int depth;private final int[] offers=new int[3];private int remaining=30;private boolean closed;
 public MerchantStock(int depth,long seed){this.depth=Math.max(1,Math.min(24,depth));List<Integer> ids=new ArrayList<>(Arrays.asList(0,1,2,3,4,5));Collections.shuffle(ids,new Random(seed));for(int i=0;i<3;i++)offers[i]=ids.get(i);}
 public int[] offers(){return offers.clone();}public int remaining(){return remaining;}public boolean closed(){return closed||remaining<=0;}
 public void tick(){if(!closed())remaining--;}
 public void restore(int time,boolean done){remaining=Math.max(0,Math.min(30,time));closed=done;}
 public int price(int slot){if(slot<0||slot>=3)return -1;int id=offers[slot];return new int[]{40+depth*2,30+depth*2,90+depth*4,35+depth*2,25+depth*2,20+depth}[id];}
 public int buy(int slot,int gold,boolean permitted){int p=price(slot);if(closed()||!permitted||p<0||gold<p)return -1;closed=true;return p;}
 public static int spawnCell(int w,int h,int hero,boolean[] open,boolean[] candidate){if(w<3||h<3||hero<0||hero>=w*h||open.length!=w*h||candidate.length!=w*h)return -1;
  int hx=hero%w,hy=hero/w;for(int d=1;d<=4;d++)for(int y=Math.max(1,hy-d);y<=Math.min(h-2,hy+d);y++)for(int x=Math.max(1,hx-d);x<=Math.min(w-2,hx+d);x++){int p=y*w+x;if(Math.max(Math.abs(x-hx),Math.abs(y-hy))!=d||!candidate[p])continue;boolean clear=true;for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++)if(!open[(y+dy)*w+x+dx])clear=false;if(clear)return p;}return -1;}
}
