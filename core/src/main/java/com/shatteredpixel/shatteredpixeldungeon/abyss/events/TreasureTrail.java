/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;
import java.util.*;
/** Plans a short chain of distinct, reachable clue sites; no partial route is issued. */
public final class TreasureTrail {
 private TreasureTrail(){}
 public static int[] plan(int w,int h,int origin,boolean[] walk,boolean[] candidate,long seed,int[] visited,int count){
  if(w<3||h<3||origin<0||origin>=w*h||walk.length!=w*h||candidate.length!=w*h||!walk[origin]||count<1||count>3)return new int[0];
  Set<Integer> used=new HashSet<>();used.add(origin);for(int c:visited)used.add(c);
  Random rng=new Random(seed);int[] result=new int[count];int from=origin;
  for(int step=0;step<count;step++){
   int[] dist=distances(w,h,from,walk);ArrayList<Integer> choices=new ArrayList<>();
   for(int c=0;c<walk.length;c++)if(candidate[c]&&!used.contains(c)&&dist[c]>=3&&Math.abs(c%w-from%w)+Math.abs(c/w-from/w)>=3)choices.add(c);
   if(choices.isEmpty())return new int[0];
   // Prefer nearby clues, but allow longer paths when necessary.
   ArrayList<Integer> near=new ArrayList<>();for(int c:choices)if(dist[c]<=18)near.add(c);
   if(!near.isEmpty())choices=near;
   int c=choices.get(rng.nextInt(choices.size()));result[step]=c;used.add(c);from=c;
  }
  return result;
 }
 private static int[] distances(int w,int h,int start,boolean[] walk){
  int[] dist=new int[walk.length],queue=new int[walk.length];Arrays.fill(dist,-1);int head=0,tail=0;dist[start]=0;queue[tail++]=start;
  while(head<tail){int c=queue[head++];for(int p:new int[]{c-w,c+w,c-1,c+1})if(p>=0&&p<walk.length&&walk[p]&&dist[p]<0&&Math.abs(p%w-c%w)+Math.abs(p/w-c/w)==1){dist[p]=dist[c]+1;queue[tail++]=p;}}
  return dist;
 }
}
