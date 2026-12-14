/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class RegionalSplashArtTest {
 static int checks;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  Set<Integer> hashes=new HashSet<>();
  for(int id=0;id<RegionalSplashArt.NAMES.length;id++){
   String p="splashes/"+RegionalSplashArt.NAMES[id]+".jpg";
   BufferedImage src=ImageIO.read(Paths.get(args[0],p).toFile());
   check(src!=null&&src.getWidth()==800&&src.getHeight()==450,"native source "+p);
   int[] original=pixels(src);BufferedImage a=RegionalSplashArt.render(p,src),b=RegionalSplashArt.render(p,new BufferedImage(800,450,BufferedImage.TYPE_INT_RGB));
   check(a.getWidth()==800&&a.getHeight()==450,"native output");check(Arrays.equals(original,pixels(src)),"source unchanged");
   check(Arrays.equals(pixels(a),pixels(b)),"deterministic and independent of original artwork");check(!Arrays.equals(original,pixels(a)),"new image");check(hashes.add(Arrays.hashCode(pixels(a))),"unique composition");
   for(int c:pixels(a))check((c>>>24)==255,"opaque");
   for(int center:RegionalSplashArt.CENTERS[id])for(int width:new int[]{180,225,300}){
    int left=Math.max(0,Math.min(800-width,center-width/2));Set<Integer> colors=new HashSet<>();int bright=0;
    for(int y=15;y<390;y++)for(int x=left;x<left+width;x++){int c=a.getRGB(x,y);colors.add(c);if(Math.max(c>>16&255,Math.max(c>>8&255,c&255))>=90)bright++;}
    check(colors.size()>12&&bright>150,"visible details in portrait crop "+p+" "+center+"/"+width);
   }
  }
  check(!RegionalSplashArt.supports("splashes/warrior.jpg"),"unrelated portrait");
  check(!RegionalSplashArt.supports("splashes/title/archs.png"),"unrelated title");
  boolean rejected=false;try{RegionalSplashArt.render("splashes/sewers.jpg",new BufferedImage(1,1,BufferedImage.TYPE_INT_RGB));}catch(IllegalArgumentException ex){rejected=true;}
  check(rejected,"bad dimensions rejected");System.out.println("RegionalSplashArtTest: "+checks+" checks; five native regional scenes");
 }
}
