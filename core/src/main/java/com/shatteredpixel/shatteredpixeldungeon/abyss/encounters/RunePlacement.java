/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.encounters;
import java.util.*;
/** Coordinates are lane + depth * breadth in the interior, away from entrance and altar. */
public final class RunePlacement {
 private RunePlacement(){}
 public static int[] cells(int breadth,int length,int count,long seed){
  if(breadth<5||length<5||count<4||count>6)throw new IllegalArgumentException("rune layout");
  ArrayList<Integer> side=new ArrayList<>();
  for(int d=1;d<length-1;d++){side.add(d*breadth);side.add(d*breadth+breadth-1);}
  Collections.shuffle(side,new Random(seed^0x524E45534C41594FL));
  int[] out=new int[count];for(int i=0;i<count;i++)out[i]=side.get(i);return out;
 }
}
