import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class DoorFrontArtTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 static int at(BufferedImage b,int t,int x,int y){return b.getRGB(t%16*64+x,t/16*64+y);}
 static boolean owned(int t){return t==56||t==58||t==112||t==114||t==224;}
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("DoorFrontArt");}catch(ClassNotFoundException e){throw new AssertionError("missing front door renderer");}
  var install=c.getDeclaredMethod("install",String.class,BufferedImage.class);
  var draw=c.getDeclaredMethod("draw",String.class,boolean.class);
  Set<Integer> designs=new HashSet<>();
  for(String name:new String[]{"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"}){
   String path="environment/tiles_"+name+".png";BufferedImage a=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
   if(args.length>0){BufferedImage src=ImageIO.read(Paths.get(args[0],path).toFile());for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)a.setRGB(x,y,src.getRGB(x/4,y/4));}
   else for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){int t=y/64*16+x/64,u=x%64,v=y%64;int col=0xff000000|((t*7919+u*5+v*7)&0xffffff);if(t==224&&v<48)col=0;a.setRGB(x,y,col);}
   int[] before=pixels(a);BufferedImage b=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);b.setRGB(0,0,1024,1024,before,0,1024);
   install.invoke(null,path,a);install.invoke(null,path,b);check(Arrays.equals(pixels(a),pixels(b)),"determinism");
   int[] changes=new int[256];
   for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){int t=y/64*16+x/64,p=a.getRGB(x,y),q=before[y*1024+x];check((p>>>24)==(q>>>24),"alpha invariant");if(!owned(t)||x%64<14||x%64>=50)check(p==q,"unowned pixel changed");if(p!=q)changes[t]++;}
   for(int t=0;t<256;t++)if(owned(t))check(changes[t]>20,"visible change "+name+":"+t);else check(changes[t]==0,"ownership");
   BufferedImage normal=(BufferedImage)draw.invoke(null,path,false),locked=(BufferedImage)draw.invoke(null,path,true);
   check(designs.add(Arrays.hashCode(pixels(normal))),"regional design distinct");check(!Arrays.equals(pixels(normal),pixels(locked)),"lock distinct");
   for(int y=8;y<60;y++)for(int x=14;x<50;x++){
    check((normal.getRGB(x,y)>>>24)==255,"opaque leaf");
    if(y<16){check(normal.getRGB(x,y)==locked.getRGB(x,y),"shared upper frame");if((at(a,224,x,y+48)>>>24)==255)check(at(a,224,x,y+48)==normal.getRGB(x,y),"upper split");}
    else for(int state=0;state<2;state++){int flat=56+2*state,raised=112+2*state;if((at(a,flat,x,y)>>>24)==255&&(at(a,raised,x,y-16)>>>24)==255)check(at(a,flat,x,y)==at(a,raised,x,y-16),"exact raised split");}
   }
   if(args.length>1){ImageIO.write(normal,"png",Paths.get(args[1],name+"_normal.png").toFile());ImageIO.write(locked,"png",Paths.get(args[1],name+"_locked.png").toFile());}
   else if(args.length==0){ImageIO.write(normal,"png",Paths.get(name+"_normal.png").toFile());ImageIO.write(locked,"png",Paths.get(name+"_locked.png").toFile());}
  }
  System.out.println("DoorFrontArtTest: seven regional front door pairs, 35 slots, exact visible splits, alpha and untouched pixels verified");
 }
}
