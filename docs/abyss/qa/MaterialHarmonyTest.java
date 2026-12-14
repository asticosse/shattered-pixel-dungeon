/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.util.*;
public final class MaterialHarmonyTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int delta(int a,int b){return Math.max(Math.abs((a>>16&255)-(b>>16&255)),Math.max(Math.abs((a>>8&255)-(b>>8&255)),Math.abs((a&255)-(b&255))));}
 public static void main(String[] args){
  check(AbyssMaterialPalette.STONE.length==5&&AbyssMaterialPalette.DOOR.length==7,"regional material roles");
  Set<Integer> designs=new HashSet<>();
  int old=0xff606060;
  for(int r=0;r<5;r++){
   int[] floor=new int[64*64],wall=floor.clone();long f=0,w=0;
   for(int y=0;y<64;y++)for(int x=0;x<64;x++){
    int a=MasonryArt.pixel(r,0,x,y,old,100),b=MasonryArt.pixel(r,80,x,y,old,100);
    check(a>>>24==255&&b>>>24==255,"opaque material");
    check(delta(old,a)<=58&&delta(old,b)<=86,"bounded relief");
    check(MasonryArt.pixel(r,0,x,y,old,0)==old,"zero weight exact");
    floor[y*64+x]=a;wall[y*64+x]=b;f+=RegionalTerrainArt.luminance(a);w+=RegionalTerrainArt.luminance(b);
   }
   check(w>f,"vertical face is brighter than walkable floor "+r);
   check(designs.add(Arrays.hashCode(floor)),"distinct regional floor");
   check(designs.add(Arrays.hashCode(wall)),"distinct regional wall");
  }
  for(int r=0;r<7;r++){int[] p=AbyssMaterialPalette.DOOR[r];check(RegionalTerrainArt.luminance(p[0])>RegionalTerrainArt.luminance(p[1]),"wood vs seam");}
  System.out.println("MaterialHarmonyTest: "+n+" checks; five floor/wall pairs and seven door palettes");
 }
}
