import java.awt.image.BufferedImage;
import java.util.*;
import javax.imageio.ImageIO;
import java.io.File;
public class TreasureMarkerArtTest {
 public static void main(String[] args)throws Exception{
  var method=Class.forName("TreasureMarkerArt").getDeclaredMethod("render");
  BufferedImage a=(BufferedImage)method.invoke(null),b=(BufferedImage)method.invoke(null);
  if(a.getWidth()!=144||a.getHeight()!=48||!Arrays.equals(a.getRGB(0,0,144,48,null,0,144),b.getRGB(0,0,144,48,null,0,144)))throw new AssertionError("atlas or determinism");
  int n=1;Set<Integer> signatures=new HashSet<>();
  for(int f=0;f<3;f++){int[] p=a.getRGB(f*48,0,48,48,null,0,48);int coverage=0;for(int y=0;y<48;y++)for(int x=0;x<48;x++){int alpha=p[y*48+x]>>>24;if(alpha>0)coverage++;if(x==0||x==47||y==0||y==47){if(alpha!=0)throw new AssertionError("gutter");n++;}}if(coverage<250||coverage>1700||!signatures.add(Arrays.hashCode(p)))throw new AssertionError("coverage or distinct frame");n++;}
  ImageIO.write(a,"png",new File("treasure.png"));System.out.println("TreasureMarkerArtTest: "+n+" checks passed");
 }
}
