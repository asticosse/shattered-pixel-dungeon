import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.nio.file.*;
import javax.imageio.ImageIO;
public final class BarricadeArtTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int[] slot(BufferedImage b,int t){return b.getRGB(t%16*64,t/16*64,64,64,null,0,64);}
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("BarricadeArt");}catch(ClassNotFoundException e){throw new AssertionError("missing original barricade renderer");}
  var install=c.getDeclaredMethod("install",String.class,BufferedImage.class);
  var render=c.getDeclaredMethod("draw",String.class);
  String[] names={"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"};
  HashSet<Integer> signatures=new HashSet<>();
  for(String name:names){
   String path="environment/tiles_"+name+".png";
   BufferedImage a=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
   if(args.length>0){BufferedImage src=ImageIO.read(Paths.get(args[0],path).toFile());for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)a.setRGB(x,y,src.getRGB(x/4,y/4));}
   else for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)a.setRGB(x,y,0xff000000|((y/64*16+x/64)*7919&0xffffff));
   int[] before=a.getRGB(0,0,1024,1024,null,0,1024);
   BufferedImage b=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);b.setRGB(0,0,1024,1024,before,0,1024);
   install.invoke(null,path,a);install.invoke(null,path,b);
   check(Arrays.equals(a.getRGB(0,0,1024,1024,null,0,1024),b.getRGB(0,0,1024,1024,null,0,1024)),"deterministic");
   for(int t=0;t<256;t++){int[] old=new int[4096];for(int y=0;y<64;y++)System.arraycopy(before,(t/16*64+y)*1024+t%16*64,old,y*64,64);boolean owns=t==65||t==121||t==233;check(Arrays.equals(old,slot(a,t))!=owns,"ownership "+name+":"+t);}
   BufferedImage im=(BufferedImage)render.invoke(null,path);check(im.getWidth()==64&&im.getHeight()==64,"size");
   check(signatures.add(Arrays.hashCode(im.getRGB(0,0,64,64,null,0,64))),"regional design distinct");
   int[] over=slot(a,233),flat=slot(a,65),raised=slot(a,121),ground=slot(a,0);int visible=0;
   for(int y=0;y<64;y++)for(int x=0;x<64;x++){
    int p=im.getRGB(x,y);if((p>>>24)>0)visible++;
    if(x==0||x==63||y==0||y==63)check((p>>>24)==0,"sprite margin");
    if(y<48)check(over[y*64+x]==0,"overhang upper clear");else check(over[y*64+x]==im.getRGB(x,y-48),"upper split exact");
    if((p>>>24)==0)check(flat[y*64+x]==ground[y*64+x],"flat ground restored");
    if(y>=48)check(raised[y*64+x]==ground[y*64+x],"raised ground restored");
   }
   check(visible>1400&&visible<3500,"coverage");
   if(args.length>1)ImageIO.write(im,"png",Paths.get(args[1],name+".png").toFile());
  }
  System.out.println("BarricadeArtTest: 7 regional designs, 21 slots, deterministic, exact split, unrelated pixels preserved");
 }
}
