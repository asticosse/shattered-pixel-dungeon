import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;
import java.io.File;
public class RuneArtTest {
 public static void main(String[] args)throws Exception{
  var method=Class.forName("PhysicalRuneArt").getDeclaredMethod("render");
  BufferedImage a=(BufferedImage)method.invoke(null),b=(BufferedImage)method.invoke(null);
  if(a.getWidth()!=288||a.getHeight()!=96||!Arrays.equals(a.getRGB(0,0,288,96,null,0,288),b.getRGB(0,0,288,96,null,0,288)))throw new AssertionError("atlas or determinism");
  Set<Integer> hashes=new HashSet<>();int n=1;
  for(int row=0;row<2;row++)for(int col=0;col<6;col++){
   int[] p=a.getRGB(col*48,row*48,48,48,null,0,48);if(!hashes.add(Arrays.hashCode(p)))throw new AssertionError("unique frame");n++;
   int visible=0;for(int y=0;y<48;y++)for(int x=0;x<48;x++){int alpha=p[y*48+x]>>>24;if(alpha>0)visible++;if(x==0||x==47||y==0||y==47){if(alpha!=0)throw new AssertionError("gutter");n++;}}
   if(visible<250||visible>1700)throw new AssertionError("coverage");n++;
  }
  ImageIO.write(a,"png",new File("runes.png"));System.out.println("RuneArtTest: "+n+" checks passed");
 }
}
