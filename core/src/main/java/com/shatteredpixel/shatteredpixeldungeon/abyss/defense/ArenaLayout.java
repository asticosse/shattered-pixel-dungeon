/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import java.util.ArrayList;
import java.util.Random;

/** Seeded interior layout; the exterior room rectangle and four spawn corners are retained. */
public final class ArenaLayout {
 public enum Tile {
  FLOOR(true), WALL(false), PROP(false), GRASS(true), WATER(true), ALTAR(false);
  public final boolean walkable;
  Tile(boolean walkable){this.walkable=walkable;}
 }
 public final int width,height,altarX,altarY,profile;
 private final Tile[] cells;
 private final boolean[] reserved;
 private final int entry;
 private ArenaLayout(int w,int h,int ex,int ey,Random rng){
  width=w;height=h;entry=ey*w+ex;profile=rng.nextInt(4);
  cells=new Tile[w*h];java.util.Arrays.fill(cells,Tile.FLOOR);reserved=new boolean[cells.length];
  for(int x:new int[]{0,w-1})for(int y:new int[]{0,h-1})reserved[y*w+x]=true;
  reserved[entry]=true;reserved[(h-2)*w+(w-1)/2]=true;
  ArrayList<Integer> choices=new ArrayList<>();
  for(int y=0;y<h;y++)for(int x=0;x<w;x++)if((x==0||x==w-1||y==0||y==h-1)&&!reserved[y*w+x]&&Math.abs(x-ex)+Math.abs(y-ey)>=3)choices.add(y*w+x);
  int altar=choices.get(rng.nextInt(choices.size()));altarX=altar%w;altarY=altar/w;
  cells[altar]=Tile.ALTAR;reserved[altar]=true;
  for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(Math.abs(x-altarX)+Math.abs(y-altarY)<=1||Math.abs(x-ex)+Math.abs(y-ey)<=1)reserved[y*w+x]=true;
 }
 public Tile tile(int x,int y){return cells[y*width+x];}
 public Tile[] tiles(){return cells.clone();}
 public static ArenaLayout generate(int w,int h,int ex,int ey,long seed){
  if(w<7||w>11||h<7||h>11||ex<0||ex>=w||ey<0||ey>=h||(ex!=0&&ex!=w-1&&ey!=0&&ey!=h-1))throw new IllegalArgumentException("arena dimensions or entrance");
  Random rng=new Random(seed);ArenaLayout a=new ArenaLayout(w,h,ex,ey,rng);
  // Recesses from a side, twin short walls or central pillars; a fourth profile stays open.
  if(a.profile==1){int x=rng.nextBoolean()?0:w-1,y=2+rng.nextInt(h-4);int dx=x==0?1:-1;for(int j=0;j<2;j++)for(int i=0;i<2;i++)a.block(x+i*dx,y+j,Tile.WALL);}
  else if(a.profile==2){for(int x:new int[]{2,w-3})for(int y:new int[]{2,h-3})a.block(x,y,Tile.WALL);}
  else if(a.profile==3){int x=2+rng.nextInt(w-4),y=rng.nextBoolean()?0:h-1,dy=y==0?1:-1;for(int i=0;i<3;i++)a.block(x,y+i*dy,Tile.WALL);for(int i=0;i<2;i++)a.block(x+1,y+i*dy,Tile.WALL);}
  int props=rng.nextInt(4);for(int i=0;i<props;i++)for(int tries=0;tries<12;tries++)if(a.block(rng.nextInt(w),rng.nextInt(h),Tile.PROP))break;
  for(Tile material:new Tile[]{Tile.WATER,Tile.GRASS})if(rng.nextInt(4)!=0){int x=rng.nextInt(w),y=rng.nextInt(h);for(int j=-1;j<=1;j++)for(int i=-1;i<=1;i++)if(rng.nextBoolean())a.decorate(x+i,y+j,material);}
  return a;
 }
 private boolean valid(int x,int y){return x>=0&&x<width&&y>=0&&y<height;}
 private void decorate(int x,int y,Tile t){if(valid(x,y)&&!reserved[y*width+x]&&tile(x,y)==Tile.FLOOR)cells[y*width+x]=t;}
 private boolean block(int x,int y,Tile t){
  if(!valid(x,y)||reserved[y*width+x]||tile(x,y)!=Tile.FLOOR)return false;
  int c=y*width+x;cells[c]=t;if(connected())return true;cells[c]=Tile.FLOOR;return false;
 }
 private boolean connected(){
  boolean[] seen=new boolean[cells.length];int[] queue=new int[cells.length];int head=0,tail=0;queue[tail++]=entry;seen[entry]=true;
  while(head<tail){int q=queue[head++],x=q%width,y=q/width;for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int nx=x+d[0],ny=y+d[1],n=ny*width+nx;if(valid(nx,ny)&&!seen[n]&&cells[n].walkable){seen[n]=true;queue[tail++]=n;}}}
  int count=0;for(int i=0;i<cells.length;i++)if(cells[i].walkable){if(!seen[i])return false;count++;}
  return count*10>=cells.length*7;
 }
}
