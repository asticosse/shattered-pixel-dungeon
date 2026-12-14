import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public class DoorVariantArtTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 static boolean owned(int t){return t==57||t==59||t==113||t==115||t==225||t==226;}
 static int at(BufferedImage b,int t,int x,int y){return b.getRGB(t%16*64+x,t/16*64+y);}
 public static void main(String[] args)throws Exception{
  Class<?> c=Class.forName("DoorVariantArt");var install=c.getDeclaredMethod("install",String.class,BufferedImage.class);var draw=c.getDeclaredMethod("draw",String.class,boolean.class);
  Set<Integer> designs=new HashSet<>();int checks=0;
  for(String name:new String[]{"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"}){
   String path="environment/tiles_"+name+".png";BufferedImage a=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
   if(args.length>0){BufferedImage src=ImageIO.read(Paths.get(args[0],path).toFile());for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)a.setRGB(x,y,src.getRGB(x/4,y/4));}
   else for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){int t=y/64*16+x/64,u=x%64,v=y%64;int col=0xff000000|((t*7919+u*5+v*7)&0xffffff);if((t==225||t==226)&&v<48||t==225&&u>=8&&u<56)col=0;a.setRGB(x,y,col);}
   int[] before=pixels(a);BufferedImage b=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);b.setRGB(0,0,1024,1024,before,0,1024);
   install.invoke(null,path,a);install.invoke(null,path,b);check(Arrays.equals(pixels(a),pixels(b)),"determinism");checks++;
   int[] changes=new int[256];for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){int t=y/64*16+x/64,p=a.getRGB(x,y),q=before[y*1024+x];check((p>>>24)==(q>>>24),"alpha invariant");boolean post=t==225&&y%64>=50&&y%64<62&&(x%64>=2&&x%64<8||x%64>=56&&x%64<62);if(!owned(t)||!post&&(x%64<14||x%64>=50))check(p==q,"ownership");if(p!=q)changes[t]++;checks++;}
   for(int t=0;t<256;t++)if(owned(t))check(changes[t]>0,"changed slot "+name+":"+t);else check(changes[t]==0,"unchanged slot");
   for(int state=0;state<2;state++){boolean crystal=state==1;BufferedImage panel=(BufferedImage)draw.invoke(null,path,crystal);check(designs.add(Arrays.hashCode(pixels(panel))),"distinct design");checks++;
    int flat=57+state*2,raised=113+state*2,upper=225+state;
    for(int y=8;y<(crystal?60:52);y++)for(int x=14;x<50;x++){
     int color=panel.getRGB(x,y);if((color>>>24)==0)continue;
     if((at(a,flat,x,y)>>>24)==255)check(at(a,flat,x,y)==color,"flat panel");
     int layer=y<16?at(a,upper,x,y+48):at(a,raised,x,y-16);
     if((layer>>>24)==255)check(layer==color,"layer split");checks++;
    }
    if(!crystal){check((panel.getRGB(32,45)>>>24)==0,"open aperture retained");checks++;}
    if(args.length==0)ImageIO.write(panel,"png",Paths.get(name+(crystal?"_crystal":"_open")+".png").toFile());
   }
  }
  System.out.println("DoorVariantArtTest: "+checks+" checks; seven regions and 42 owned slots");
 }
}
