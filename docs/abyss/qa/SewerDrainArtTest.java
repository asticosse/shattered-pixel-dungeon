import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class SewerDrainArtTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 static boolean owned(int t){return t==49||t==53||t>=84&&t<=87||t>=100&&t<=103;}
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("SewerDrainArt");}catch(ClassNotFoundException e){throw new AssertionError("missing drain renderer");}
  var install=c.getDeclaredMethod("install",BufferedImage.class);
  BufferedImage a=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
  if(args.length>0){BufferedImage src=ImageIO.read(Paths.get(args[0],"environment/tiles_sewers.png").toFile());for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)a.setRGB(x,y,src.getRGB(x/4,y/4));}
  else for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){int u=x%64,v=y%64,t=y/64*16+x/64;int col=(v%16<2||Math.floorMod(u+(v/16%2)*16,32)<2)?0x354840:0x718078;if(owned(t)&&u>=16&&u<48&&v>=16&&v<60)col=0x5c655d;a.setRGB(x,y,0xff000000|col);}
  int[] before=pixels(a);BufferedImage b=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);b.setRGB(0,0,1024,1024,before,0,1024);
  install.invoke(null,a);install.invoke(null,b);check(Arrays.equals(pixels(a),pixels(b)),"determinism");
  int[] changes=new int[256];
  for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){int t=y/64*16+x/64,u=x%64,v=y%64,p=a.getRGB(x,y),q=before[y*1024+x];check((p>>>24)==(q>>>24),"alpha invariant");if(!owned(t)||u<4||u>=60||v<4||v>=60)check(p==q,"stitch or unowned pixel changed");if(p!=q)changes[t]++;}
  int n=0;for(int t=0;t<256;t++)if(owned(t)){check(changes[t]>500,"visible change "+t);int cy=t<64?34:42;int center=a.getRGB(t%16*64+32,t/16*64+cy);check((center&0xffffff)<0x354840,"dark outlet "+t);n++;}else check(changes[t]==0,"ownership");
  check(n==10,"ten slots");if(args.length>1)ImageIO.write(a,"png",Paths.get(args[1]).toFile());if(args.length==0)ImageIO.write(a,"png",Paths.get("preview-atlas.png").toFile());
  System.out.println("SewerDrainArtTest: ten slots, alpha, protected edges, darkness, deterministic and unowned pixels verified");
 }
}
