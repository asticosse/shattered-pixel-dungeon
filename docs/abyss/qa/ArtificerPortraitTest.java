import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.imageio.ImageIO;
import java.nio.file.*;
public final class ArtificerPortraitTest {
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("ArtificerPortrait");}catch(ClassNotFoundException e){throw new AssertionError("independent selection portrait missing");}
  var method=c.getDeclaredMethod("render");
  BufferedImage im=(BufferedImage)method.invoke(null),second=(BufferedImage)method.invoke(null);
  if(im.getWidth()!=800||im.getHeight()!=450)throw new AssertionError("native splash dimensions");
  int[] px=im.getRGB(0,0,800,450,null,0,800);
  if(!Arrays.equals(px,second.getRGB(0,0,800,450,null,0,800)))throw new AssertionError("deterministic portrait");
  int min=800,max=-1,top=450,bottom=-1,rich=0;java.util.HashSet<Integer> colors=new java.util.HashSet<>();
  for(int y=0;y<450;y++)for(int x=0;x<800;x++){
   int p=im.getRGB(x,y),r=p>>16&255,g=p>>8&255,b=p&255;
   if((p>>>24)!=255)throw new AssertionError("opaque scene");
   if(Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>25){min=Math.min(min,x);max=Math.max(max,x);top=Math.min(top,y);bottom=Math.max(bottom,y);rich++;colors.add(p);}
  }
  if(min<310||max>490||max-min<100||top<20||bottom>410||bottom-top<200||rich<4000||colors.size()<150)throw new AssertionError("portrait does not fit central portrait viewport: "+min+","+max+","+top+","+bottom+" colors="+colors.size());
  if(args.length>0)ImageIO.write(im,"png",Paths.get(args[0]).toFile());
  System.out.println("ArtificerPortraitTest: native 800x450, centred subject, opaque deterministic render, "+colors.size()+" chromatic colours");
 }
}
