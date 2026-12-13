import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public class InvocationArtTest {
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("InvocationArt");}catch(ClassNotFoundException e){throw new AssertionError("missing invocation renderer");}
  var render=c.getDeclaredMethod("render",String.class,BufferedImage.class);
  String[] names={"wards","spirit_hawk","ninja_log"};int total=0;
  for(String name:names){
   String p="sprites/"+name+".png";BufferedImage src=ImageIO.read(Paths.get(args[0],p).toFile());int sw=src.getWidth(),sh=src.getHeight();int[] before=src.getRGB(0,0,sw,sh,null,0,sw);
   BufferedImage a=(BufferedImage)render.invoke(null,p,src),b=(BufferedImage)render.invoke(null,p,src);
   if(a.getWidth()!=sw*4||a.getHeight()!=sh*4)throw new AssertionError("dimensions");
   if(!Arrays.equals(before,src.getRGB(0,0,sw,sh,null,0,sw)))throw new AssertionError("source changed");
   if(!Arrays.equals(a.getRGB(0,0,sw*4,sh*4,null,0,sw*4),b.getRGB(0,0,sw*4,sh*4,null,0,sw*4)))throw new AssertionError("nondeterministic");
   int[][] rects=name.equals("wards")?new int[][]{{0,0,9,10},{10,0,11,12},{22,0,15,16},{38,0,6,13},{45,0,6,15},{52,0,8,15}}:new int[name.equals("spirit_hawk")?7:5][4];
   if(!name.equals("wards")){int w=name.equals("spirit_hawk")?15:11,h=name.equals("spirit_hawk")?15:12;for(int f=0;f<rects.length;f++)rects[f]=new int[]{f*w,0,w,h};}
   boolean[][] owned=new boolean[sh*4][sw*4];Set<Integer> hashes=new HashSet<>();
   for(int[] r:rects){int x=r[0]*4,y=r[1]*4,w=r[2]*4,h=r[3]*4;int[] px=a.getRGB(x,y,w,h,null,0,w);
    if(Arrays.stream(px).filter(i->(i>>>24)>0).count()<8||!hashes.add(Arrays.hashCode(px)))throw new AssertionError("empty or duplicate "+p);
    for(int i=0;i<w;i++)if((px[i]>>>24)!=0||(px[(h-1)*w+i]>>>24)!=0)throw new AssertionError("vertical border "+p);
    for(int i=0;i<h;i++)if((px[i*w]>>>24)!=0||(px[i*w+w-1]>>>24)!=0)throw new AssertionError("horizontal border "+p);
    for(int yy=y;yy<y+h;yy++)for(int xx=x;xx<x+w;xx++)owned[yy][xx]=true;total++;
   }
   for(int y=0;y<sh*4;y++)for(int x=0;x<sw*4;x++)if(!owned[y][x]&&a.getRGB(x,y)!=src.getRGB(x/4,y/4))throw new AssertionError("unowned pixel changed");
   if(args.length>1)ImageIO.write(a,"png",Paths.get(args[1],name+"_render.png").toFile());
  }
  if(total!=18)throw new AssertionError("frame count");System.out.println("InvocationArtTest: 18 distinct frames, three atlases, boundaries and source preservation verified");
 }
}
