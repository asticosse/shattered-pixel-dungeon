/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class UiHarmonyTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args)throws Exception{
  Path root=Paths.get(args[0]);String p="interfaces/radial_menu.png";
  BufferedImage src=ImageIO.read(root.resolve(p).toFile()),a=PanelMaterialArt.render(p,src,true);
  int[] changed=new int[4];
  for(int k=0;k<4;k++){
   int[] r=PanelMaterialArt.RADIAL[k];
   for(int y=r[1]*4;y<(r[1]+r[3])*4;y++)for(int x=r[0]*4;x<(r[0]+r[2])*4;x++){
    int c=src.getRGB(x/4,y/4),q=a.getRGB(x,y);
    check(c>>>24==q>>>24,"radial alpha");
    if(PanelMaterialArt.protect(c,true))check(c==q,"radial functional pixels");
    if(c!=q)changed[k]++;
   }
   check(changed[k]>0,"radial size "+k+" changed");System.out.println("Radial "+r[2]+": "+changed[k]+" pixels finished");
  }
  for(int k=0;k<6;k++){
   BufferedImage b=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);var g=b.createGraphics();StatusTalentArt.talentFrame(g,StatusTalentArt.CLASS[k]);g.dispose();
   check(b.getRGB(0,0)>>>24==0&&b.getRGB(63,63)>>>24==0,"frame gutter");
   check(b.getRGB(32,32)>>>24==255,"solid readable talent background");
   check(RegionalTerrainArt.luminance(b.getRGB(32,32))<90,"quiet background");
  }
  System.out.println("UiHarmonyTest: "+n+" checks; all four radial sizes and six class frames");
 }
}
