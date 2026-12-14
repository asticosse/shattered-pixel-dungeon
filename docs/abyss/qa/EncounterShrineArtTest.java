import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;
import java.io.File;
public class EncounterShrineArtTest {
 public static void main(String[] args)throws Exception{
  Class<?> c=Class.forName("EncounterShrineArt");var render=c.getDeclaredMethod("render");
  BufferedImage a=(BufferedImage)render.invoke(null),b=(BufferedImage)render.invoke(null);
  if(a.getWidth()!=144||a.getHeight()!=96)throw new AssertionError("atlas size");
  if(!Arrays.equals(a.getRGB(0,0,144,96,null,0,144),b.getRGB(0,0,144,96,null,0,144)))throw new AssertionError("determinism");
  Set<Integer> hashes=new HashSet<>();int checks=2;
  for(int row=0;row<2;row++)for(int col=0;col<3;col++){
   int[] p=a.getRGB(col*48,row*48,48,48,null,0,48);int n=0;
   if(!hashes.add(Arrays.hashCode(p)))throw new AssertionError("unique state");checks++;
   for(int y=0;y<48;y++)for(int x=0;x<48;x++){int alpha=p[y*48+x]>>>24;if(alpha>0)n++;if(x==0||x==47||y==0||y==47){if(alpha!=0)throw new AssertionError("frame gutter");checks++;}}
   if(n<250||n>1700)throw new AssertionError("coverage "+n);checks++;
  }
  ImageIO.write(a,"png",new File("encounters.png"));System.out.println("EncounterShrineArtTest: "+checks+" checks passed");
 }
}
