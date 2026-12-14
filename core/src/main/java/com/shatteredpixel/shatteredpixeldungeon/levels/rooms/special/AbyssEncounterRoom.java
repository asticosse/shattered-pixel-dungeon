/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

/** One optional, one-entrance encounter. Native rooms remain unaffected. */
public class AbyssEncounterRoom extends SpecialRoom {
 private EncounterRules.Room kind=EncounterRules.Room.RUNES;
 public AbyssEncounterRoom(){}
 public AbyssEncounterRoom(EncounterRules.Room kind){if(kind==EncounterRules.Room.ARENA)throw new IllegalArgumentException();this.kind=kind;}
 @Override public int minWidth(){return 7;}
 @Override public int minHeight(){return 7;}
 @Override public int maxWidth(){return 9;}
 @Override public int maxHeight(){return 9;}
 @Override public boolean canPlaceCharacter(Point p,Level l){return false;}
 @Override public boolean canMerge(Level l,com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room other,Point p,int terrain){return false;}
 @Override public boolean canPlaceWater(Point p){return false;}
 @Override public boolean canPlaceGrass(Point p){return false;}
 @Override public boolean canPlaceTrap(Point p){return false;}
 @Override public boolean canPlaceItem(Point p,Level l){return false;}
 @Override public void paint(Level l){
  Painter.fill(l,this,Terrain.WALL);
  Door door=entrance();door.set(Door.Type.REGULAR);
  boolean vertical=door.y==top||door.y==bottom;
  boolean reverse=door.y==bottom||door.x==right;
  int length=(vertical?height():width())-2, breadth=(vertical?width():height())-2;
  int mid=breadth/2;
  int altar=cell(l,vertical,reverse,length-1,mid,length);
  long seed=Random.Long();EncounterAltar npc=new EncounterAltar();npc.pos=altar;npc.configure(kind,seed,Dungeon.depth);
  if(kind==EncounterRules.Room.CRYPT){
   for(int d=0;d<length;d++)for(int lane=0;lane<breadth;lane++){
    if(d==0||d==length-1||Math.abs(lane-mid)<=1){
     int c=cell(l,vertical,reverse,d,lane,length);
     Painter.set(l,c,Terrain.EMPTY_SP);
     if(d>0&&d<length-1){
      CycleTrap trap=new CycleTrap();trap.configure(altar,d-1,lane-mid+1);
      trap.active=EncounterRules.trapArmed(d-1,lane-mid+1,0);trap.visible=true;
      Painter.set(l,c,trap.active?Terrain.TRAP:Terrain.INACTIVE_TRAP);
      l.setTrap(trap,c);
     }
    }
   }
  }else{
   Painter.fill(l,this,1,Terrain.EMPTY_SP);
   if(kind==EncounterRules.Room.RUNES){
    npc.enablePhysicalRunes();
    int count=EncounterRules.runes(Dungeon.depth,seed).length;
    int[] locations=RunePlacement.cells(breadth,length,count,seed);
    for(int i=0;i<count;i++){
     int c=cell(l,vertical,reverse,locations[i]/breadth,locations[i]%breadth,length);
     Painter.set(l,c,Terrain.PEDESTAL);
     EncounterRune rune=new EncounterRune();rune.pos=c;rune.configure(altar,i);l.mobs.add(rune);
    }
   }
  }
  Painter.set(l,altar,Terrain.PEDESTAL);l.mobs.add(npc);
 }
 private int cell(Level l,boolean vertical,boolean reverse,int d,int lane,int length){
  int v=reverse?length-1-d:d;
  return l.pointToCell(new Point(left+1+(vertical?lane:v),top+1+(vertical?v:lane)));
 }
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("abyss_kind",kind.name());}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);try{kind=EncounterRules.Room.valueOf(b.getString("abyss_kind"));}catch(Exception e){kind=EncounterRules.Room.RUNES;}}
}
