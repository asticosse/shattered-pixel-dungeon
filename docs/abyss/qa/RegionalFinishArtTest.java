import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public class RegionalFinishArtTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int[] pixels(BufferedImage a){return a.getRGB(0,0,a.getWidth(),a.getHeight(),null,0,a.getWidth());}
 public static void main(String[] args)throws Exception{
  int n=0;Set<Integer> signatures=new HashSet<>();
  for(int r=0;r<7;r++){
   String name=RegionalFinishArt.NAMES[r],path="environment/tiles_"+name+".png";BufferedImage a=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
   if(args.length>0){var src=ImageIO.read(Paths.get(args[0],path).toFile());for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)a.setRGB(x,y,src.getRGB(x/4,y/4));}
   else for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)a.setRGB(x,y,0xff000000|((x*217+y*113)&0xffffff));
   int[] before=pixels(a);var b=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);b.setRGB(0,0,1024,1024,before,0,1024);RegionalFinishArt.install(path,a);RegionalFinishArt.install(path,b);check(Arrays.equals(pixels(a),pixels(b)),"determinism");n++;
   for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){int t=y/64*16+x/64,p=a.getRGB(x,y),q=before[y*1024+x];if(!RegionalFinishArt.owned(r,t))check(p==q,"unowned slot "+t);if(RegionalFinishArt.lateral(t)||RegionalFinishArt.propSlot(r,t)&&(r==2||r>=5)){check(p>>>24==q>>>24,"native mask");if(x%64<4||x%64>=60||y%64<4||y%64>=60)check(p==q,"native seam");}n++;}
   for(int v=0;v<2;v++)for(int state=0;state<3;state++){var sprite=RegionalFinishArt.vegetation(r,v,state);check(signatures.add(Arrays.hashCode(pixels(sprite))),"distinct vegetation");n++;if(state>0){int slot=234+3*v+state-1;for(int y=0;y<16;y++)for(int x=0;x<64;x++){check(a.getRGB(slot%16*64+x,slot/16*64+48+y)==sprite.getRGB(x,y),"upper split");n++;}}if(args.length==0)ImageIO.write(sprite,"png",Paths.get(name+"_plant_"+v+"_"+state+".png").toFile());}
   if(args.length==0&&(r==1||r==3||r==4))for(int v=0;v<(r==1?1:2);v++)ImageIO.write(RegionalFinishArt.prop(r,v),"png",Paths.get(name+"_prop_"+v+".png").toFile());
  }
  System.out.println("RegionalFinishArtTest: "+n+" checks; "+signatures.size()+" vegetation designs");
 }
}
