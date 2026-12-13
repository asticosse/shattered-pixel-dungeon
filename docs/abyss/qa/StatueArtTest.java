import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public class StatueArtTest {
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("StatueArt");}catch(ClassNotFoundException e){throw new AssertionError("missing statue renderer");}
  var render=c.getDeclaredMethod("render",String.class,BufferedImage.class);
  BufferedImage src=ImageIO.read(Paths.get(args[0],"sprites/statue.png").toFile());
  int sw=src.getWidth(),sh=src.getHeight();int[] before=src.getRGB(0,0,sw,sh,null,0,sw);
  BufferedImage a=(BufferedImage)render.invoke(null,"sprites/statue.png",src),b=(BufferedImage)render.invoke(null,"sprites/statue.png",src);
  if(a.getWidth()!=sw*4||a.getHeight()!=sh*4)throw new AssertionError("dimensions");
  if(!Arrays.equals(before,src.getRGB(0,0,sw,sh,null,0,sw)))throw new AssertionError("source changed");
  if(!Arrays.equals(a.getRGB(0,0,sw*4,sh*4,null,0,sw*4),b.getRGB(0,0,sw*4,sh*4,null,0,sw*4)))throw new AssertionError("nondeterministic");
  boolean[][] owned=new boolean[sh*4][sw*4];Set<Integer> hashes=new HashSet<>();int total=0;
  for(int start:new int[]{0,21,32,43,54,65})for(int f=0;f<(start==0?16:11);f++){
   int slot=start+f,x=slot%21*48,y=slot/21*60,w=48,h=60;int[] px=a.getRGB(x,y,w,h,null,0,w);
   if(Arrays.stream(px).filter(i->(i>>>24)>0).count()<8||!hashes.add(Arrays.hashCode(px)))throw new AssertionError("empty or duplicate "+slot);
   for(int i=0;i<w;i++)if((px[i]>>>24)!=0||(px[(h-1)*w+i]>>>24)!=0)throw new AssertionError("vertical border "+slot);
   for(int i=0;i<h;i++)if((px[i*w]>>>24)!=0||(px[i*w+w-1]>>>24)!=0)throw new AssertionError("horizontal border "+slot);
   for(int yy=y;yy<y+h;yy++)for(int xx=x;xx<x+w;xx++)owned[yy][xx]=true;total++;
  }
  for(int y=0;y<sh*4;y++)for(int x=0;x<sw*4;x++)if(!owned[y][x]&&a.getRGB(x,y)!=src.getRGB(x/4,y/4))throw new AssertionError("unowned pixel changed");
  if(total!=71)throw new AssertionError("frame count");
  if(args.length>1)ImageIO.write(a,"png",Paths.get(args[1],"statue_render.png").toFile());
  System.out.println("StatueArtTest: 71 distinct frames, six armor tiers, boundaries and source preservation verified");
 }
}
