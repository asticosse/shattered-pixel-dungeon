import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.imageio.ImageIO;
import java.io.File;
public class MerchantArtTest {
 public static void main(String[] args)throws Exception{
  var method=Class.forName("SpectralMerchantArt").getDeclaredMethod("render");
  BufferedImage a=(BufferedImage)method.invoke(null),b=(BufferedImage)method.invoke(null);
  if(a.getWidth()!=96||a.getHeight()!=48||!Arrays.equals(a.getRGB(0,0,96,48,null,0,96),b.getRGB(0,0,96,48,null,0,96)))throw new AssertionError("atlas size or determinism");
  int checks=1;int[] first=null;
  for(int f=0;f<2;f++){int[] p=a.getRGB(f*48,0,48,48,null,0,48);int n=0;for(int y=0;y<48;y++)for(int x=0;x<48;x++){int alpha=p[y*48+x]>>>24;if(alpha>0)n++;if(x==0||x==47||y==0||y==47){if(alpha!=0)throw new AssertionError("frame gutter");checks++;}}if(n<350||n>1800)throw new AssertionError("coverage");checks++;if(first==null)first=p;else if(Arrays.equals(first,p))throw new AssertionError("animation");}
  ImageIO.write(a,"png",new File("merchant.png"));System.out.println("MerchantArtTest: "+checks+" checks passed");
 }
}
