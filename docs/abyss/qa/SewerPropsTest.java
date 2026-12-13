import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.nio.file.*;
import javax.imageio.ImageIO;
public final class SewerPropsTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int[] slot(BufferedImage b,int t){return b.getRGB(t%16*64,t/16*64,64,64,null,0,64);}
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("SewerPropsArt");}catch(ClassNotFoundException e){throw new AssertionError("native barrel renderer missing");}
  var install=c.getDeclaredMethod("install",BufferedImage.class);
  var sprite=c.getDeclaredMethod("barrel",boolean.class);
  BufferedImage a=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
  if(args.length>0){BufferedImage src=ImageIO.read(Paths.get(args[0],"environment/tiles_sewers.png").toFile());for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)a.setRGB(x,y,src.getRGB(x/4,y/4));}
  else for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)a.setRGB(x,y,0xff000000|((y/64*16+x/64)*7919&0xffffff));
  int[] before=a.getRGB(0,0,1024,1024,null,0,1024);
  BufferedImage b=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);b.setRGB(0,0,1024,1024,before,0,1024);
  install.invoke(null,a);install.invoke(null,b);
  check(Arrays.equals(a.getRGB(0,0,1024,1024,null,0,1024),b.getRGB(0,0,1024,1024,null,0,1024)),"deterministic");
  for(int t=0;t<256;t++){int[] old=new int[4096];for(int y=0;y<64;y++)System.arraycopy(before,(t/16*64+y)*1024+t%16*64,old,y*64,64);boolean owns=t==74||t==75||t==130||t==131||t==242||t==243;check(Arrays.equals(old,slot(a,t))!=owns,"ownership "+t);}
  for(int v=0;v<2;v++){
   BufferedImage im=(BufferedImage)sprite.invoke(null,v==1);check(im.getWidth()==64&&im.getHeight()==64,"size");
   int[] overhang=slot(a,242+v);int visible=0;for(int y=0;y<64;y++)for(int x=0;x<64;x++){int p=im.getRGB(x,y);if((p>>>24)>0)visible++;if(x==0||x==63||y==0||y==63)check((p>>>24)==0,"sprite margin");int top=overhang[y*64+x];if(y<48)check(top==0,"overhang upper clear");else check(top==im.getRGB(x,y-48),"upper split exact");}
   check(visible>1200&&visible<2700,"coverage");
   int[] flat=slot(a,74+v),raised=slot(a,130+v);int[] ground=slot(a,v==0?0:4);
   for(int y=0;y<64;y++)for(int x=0;x<64;x++){
    check((flat[y*64+x]>>>24)==255&&(raised[y*64+x]>>>24)==255,"ground opaque");
    if((im.getRGB(x,y)>>>24)==0)check(flat[y*64+x]==ground[y*64+x],"flat ground restored");
    if(y>=48)check(raised[y*64+x]==ground[y*64+x],"raised ground restored");
   }
  }
  if(args.length>1)ImageIO.write(a,"png",Paths.get(args[1]).toFile());
  System.out.println("SewerPropsTest: six native barrel slots, exact overhang split, unchanged unrelated tiles, deterministic rendering");
 }
}
