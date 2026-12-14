/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.util.*;
public final class EncounterHarmonyTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 static int lum(int c){return RegionalTerrainArt.luminance(c);}
 static void atlas(BufferedImage a,BufferedImage b,int cols,int rows,String name){
  check(a.getWidth()==48*cols&&a.getHeight()==48*rows,name+" dimensions");
  check(Arrays.equals(pixels(a),pixels(b)),name+" deterministic");
  Set<Integer> ids=new HashSet<>();
  for(int y=0;y<rows;y++)for(int x=0;x<cols;x++){
   int[] p=a.getRGB(x*48,y*48,48,48,null,0,48);
   check(ids.add(Arrays.hashCode(p)),name+" distinct cell");
   int visible=0;for(int i=0;i<p.length;i++){if(p[i]>>>24>0)visible++;if(i/48==0||i/48==47||i%48==0||i%48==47)check(p[i]>>>24==0,name+" gutter");}
   check(visible>250&&visible<1700,name+" visible coverage");
  }
 }
 public static void main(String[] args){
  atlas(EncounterShrineArt.render(),EncounterShrineArt.render(),3,2,"shrines");
  atlas(PhysicalRuneArt.render(),PhysicalRuneArt.render(),6,2,"runes");
  atlas(SpectralMerchantArt.render(),SpectralMerchantArt.render(),2,1,"merchant");
  atlas(TreasureMarkerArt.render(),TreasureMarkerArt.render(),3,1,"treasure");
  BufferedImage runes=PhysicalRuneArt.render();
  // Active center glyph remains more chromatic than the inactive center glyph, regardless of hue.
  for(int col=0;col<6;col++){
   int active=0,passive=0;
   for(int y=10;y<=32;y++)for(int x=13;x<=35;x++){
    int a=runes.getRGB(col*48+x,48+y),b=runes.getRGB(col*48+x,y);
    int ra=a>>16&255,ga=a>>8&255,ba=a&255,rb=b>>16&255,gb=b>>8&255,bb=b&255;
    active+=Math.max(ra,Math.max(ga,ba))-Math.min(ra,Math.min(ga,ba));
    passive+=Math.max(rb,Math.max(gb,bb))-Math.min(rb,Math.min(gb,bb));
   }
   check(active>passive,"rune activation distinguishable "+col);
  }
  BufferedImage stage=new BufferedImage(800,450,BufferedImage.TYPE_INT_RGB);
  java.awt.Graphics2D g=stage.createGraphics();PortraitStageArt.draw(g,0x967555);g.dispose();
  for(int y=0;y<450;y++)for(int x=0;x<800;x++){int c=stage.getRGB(x,y);check(c>>>24==255,"opaque stage");if(x<260||x>=540)check(Math.max(c>>16&255,Math.max(c>>8&255,c&255))<95,"quiet portrait margins");}
  System.out.println("EncounterHarmonyTest: "+n+" checks; 23 encounter frames, six rune activation pairs and shared portrait stage");
 }
}
