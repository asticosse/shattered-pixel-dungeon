import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public class HeroPortraitArtTest {
 static int checks;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  Class.forName("HeroPortraitArt");Set<Integer> signatures=new HashSet<>();
  for(String name:HeroPortraitArt.NAMES){String p="splashes/"+name+".jpg";
   BufferedImage src=args.length>0?ImageIO.read(Paths.get(args[0],p).toFile()):new BufferedImage(800,450,BufferedImage.TYPE_INT_RGB);
   int[] original=pixels(src);var a=HeroPortraitArt.render(p,src);var b=HeroPortraitArt.render(p,src);
   check(a.getWidth()==800&&a.getHeight()==450,"native portrait size");check(Arrays.equals(pixels(a),pixels(b)),"deterministic");check(Arrays.equals(original,pixels(src)),"source unchanged");check(signatures.add(Arrays.hashCode(pixels(a))),"distinct class");
   int n=0,center=0;Set<Integer> colors=new HashSet<>();for(int y=0;y<450;y++)for(int x=0;x<800;x++){int c=a.getRGB(x,y);check(c>>>24==255,"opaque");if(x>=310&&x<490&&y>=22&&y<378){int r=c>>>16&255,g=c>>>8&255,bl=c&255;colors.add(c);if(Math.max(r,Math.max(g,bl))>=95)center++;}else if(x<260||x>=540){if(Math.max(c>>>16&255,Math.max(c>>>8&255,c&255))>=95)n++;}}
   check(center>2000&&colors.size()>100,"centered detailed subject "+name);check(n==0,"quiet outer margins "+name);if(args.length==0)ImageIO.write(a,"png",Paths.get(name+".png").toFile());
  }check(signatures.size()==6,"six portraits");System.out.println("HeroPortraitArtTest: "+checks+" checks; six native 800x450 portraits");
 }
}
