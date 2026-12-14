/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class PanelMaterialArtTest{
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int[] px(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  for(int k=0;k<PanelMaterialArt.NAMES.length;k++){
   String p="interfaces/"+PanelMaterialArt.NAMES[k]+".png";
   BufferedImage src=ImageIO.read(Paths.get(args[0],p).toFile());int[] before=px(src);
   boolean buttons=k>=5;BufferedImage a=PanelMaterialArt.render(p,src,buttons);
   check(a.getWidth()==4*src.getWidth()&&a.getHeight()==4*src.getHeight(),"native dimensions");
   check(Arrays.equals(px(a),px(PanelMaterialArt.render(p,src,buttons))),"determinism");check(Arrays.equals(before,px(src)),"source unchanged");
   int changed=0;
   for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++){
    int c=src.getRGB(x/4,y/4),v=a.getRGB(x,y);
    check(c>>>24==v>>>24,"alpha "+p);
    if(PanelMaterialArt.rect(k,x/4,y/4)==null||PanelMaterialArt.protect(c,buttons))check(c==v,"native semantic pixels "+p);
    if(c!=v)changed++;
    // all untouched regions include the HP, shield and XP bars, icons and reserved pixels.
   }
   check(changed>0,"visible change "+p);
  }
  System.out.println("PanelMaterialArtTest: "+n+" checks; eight UI material designs, native geometry and semantic colors retained");
 }
}
