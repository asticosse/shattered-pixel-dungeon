import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.imageio.ImageIO;
import java.nio.file.*;
public final class EnvironmentDetailTest {
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("EnvironmentDetailArt");}catch(ClassNotFoundException e){throw new AssertionError("environment detail renderer missing");}
  var install=c.getDeclaredMethod("install",String.class,BufferedImage.class);
  boolean real=args.length>0;
  String[] names={"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"};
  int count=0;
  for(String name:names){
   BufferedImage base=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
   if(real){BufferedImage src=ImageIO.read(Paths.get(args[0],"environment/tiles_"+name+".png").toFile());for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)base.setRGB(x,y,src.getRGB(x/4,y/4));}
   else for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){int slot=y/64*16+x/64,u=x/4%16,v=y/4%16;int col=slot==32?0:slot>=33&&slot<48&&u+v>14?0:0xff536c64;base.setRGB(x,y,col);}
   BufferedImage out=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB),again=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
   int[] before=base.getRGB(0,0,1024,1024,null,0,1024);out.setRGB(0,0,1024,1024,before,0,1024);again.setRGB(0,0,1024,1024,before,0,1024);
   String p="environment/tiles_"+name+".png";install.invoke(null,p,out);install.invoke(null,p,again);
   if(!Arrays.equals(out.getRGB(0,0,1024,1024,null,0,1024),again.getRGB(0,0,1024,1024,null,0,1024)))throw new AssertionError("determinism");
   int changes=0,partial=0,objects=0;
   for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){
    int tile=y/64*16+x/64,px=x%64,py=y%64,a=out.getRGB(x,y),b=before[y*1024+x];
    boolean water=tile>=32&&tile<=47,prop=name.equals("sewers")&&(tile==4||tile==10||tile==65||tile==121||tile==233||tile==49||tile==53||tile>=84&&tile<=87||tile>=100&&tile<=103);
    if(!water&&!prop&&a!=b)throw new AssertionError("unowned tile "+tile);
    if(water&&(px<4||px>=60||py<4||py>=60)&&a!=b)throw new AssertionError("stitch edge changed");
    if(prop&&(a>>>24)!=(b>>>24))throw new AssertionError("prop alpha changed");
    if(a!=b){changes++;if(water&&(a>>>24)>0&&(a>>>24)<255)partial++;if(prop)objects++;}
   }
   if(changes<10||partial<10||name.equals("sewers")&&objects<100)throw new AssertionError("no visible detail "+name+" "+changes+" "+partial+" "+objects);
   if(name.equals("sewers")&&args.length>1)ImageIO.write(out,"png",Paths.get(args[1]).toFile());
   count++;
  }
  System.out.println("EnvironmentDetailTest: "+count+" atlases; deterministic, stitch boundaries, untouched slots and object masks verified");
 }
}
