import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public class DepthCreatureTest {
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("DepthCreatureArt");}catch(ClassNotFoundException e){throw new AssertionError("missing depth creature renderer");}
  var render=c.getDeclaredMethod("render",String.class,BufferedImage.class);
  int total=0;
  for(String name:new String[]{"piranha","undead"}){
   boolean fish=name.equals("piranha");String p="sprites/"+name+".png";
   BufferedImage src=ImageIO.read(Paths.get(args[0],p).toFile());int sw=src.getWidth(),sh=src.getHeight();int[] before=src.getRGB(0,0,sw,sh,null,0,sw);
   BufferedImage a=(BufferedImage)render.invoke(null,p,src),b=(BufferedImage)render.invoke(null,p,src);
   if(a.getWidth()!=sw*4||a.getHeight()!=sh*4)throw new AssertionError("dimensions");
   if(!Arrays.equals(before,src.getRGB(0,0,sw,sh,null,0,sw)))throw new AssertionError("source changed");
   if(!Arrays.equals(a.getRGB(0,0,sw*4,sh*4,null,0,sw*4),b.getRGB(0,0,sw*4,sh*4,null,0,sw*4)))throw new AssertionError("nondeterministic");
   boolean[][] owned=new boolean[sh*4][sw*4];Set<Integer> hashes=new HashSet<>();
   for(int v=0;v<(fish?2:1);v++)for(int f=0;f<(fish?15:17);f++){
    int x=f*48,y=v*64,w=48,h=64;int[] px=a.getRGB(x,y,w,h,null,0,w);
    if(Arrays.stream(px).filter(i->(i>>>24)>0).count()<8||!hashes.add(Arrays.hashCode(px)))throw new AssertionError("empty or duplicate "+p+":"+v+":"+f);
    for(int i=0;i<w;i++)if((px[i]>>>24)!=0||(px[(h-1)*w+i]>>>24)!=0)throw new AssertionError("vertical border "+p+":"+f);
    for(int i=0;i<h;i++)if((px[i*w]>>>24)!=0||(px[i*w+w-1]>>>24)!=0)throw new AssertionError("horizontal border "+p+":"+f);
    for(int yy=y;yy<y+h;yy++)for(int xx=x;xx<x+w;xx++)owned[yy][xx]=true;total++;
   }
   for(int y=0;y<sh*4;y++)for(int x=0;x<sw*4;x++)if(!owned[y][x]&&a.getRGB(x,y)!=src.getRGB(x/4,y/4))throw new AssertionError("unowned pixel changed");
   if(args.length>1)ImageIO.write(a,"png",Paths.get(args[1],name+"_render.png").toFile());
  }
  if(total!=47)throw new AssertionError("frame count");System.out.println("DepthCreatureTest: 47 distinct frames, two atlases, boundaries and source preservation verified");
 }
}
