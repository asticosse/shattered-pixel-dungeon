import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.nio.file.*;
import javax.imageio.ImageIO;
public class RiftTerrainArtTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  BufferedImage mask=new BufferedImage(256,256,BufferedImage.TYPE_INT_ARGB);
  if(args.length>0)mask=ImageIO.read(Paths.get(args[0],"environment/tiles_caves_crystal.png").toFile());
  else for(int y=0;y<256;y++)for(int x=0;x<256;x++){int t=y/16*16+x/16;int a=t>=32&&t<=47&&x%16>5?0:t>=144&&y%16<4?0:255;mask.setRGB(x,y,a<<24|0x67696b);}
  var a=RiftTerrainArt.terrain(mask);var b=RiftTerrainArt.terrain(mask);var water=RiftTerrainArt.water();var small=RiftTerrainArt.logical(a);
  check(a.getWidth()==1024&&a.getHeight()==1024&&small.getWidth()==256&&small.getHeight()==256,"logical and HD dimensions");
  check(Arrays.equals(pixels(a),pixels(b)),"determinism");
  int n=2;for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){check(a.getRGB(x,y)>>>24==mask.getRGB(x/4,y/4)>>>24,"native coverage");n++;}
  for(int y=0;y<64;y++)for(int x=0;x<64;x++)if((a.getRGB(x,y)>>>24)==255&&(a.getRGB(x,y+128)>>>24)==255){check(a.getRGB(x,y)==a.getRGB(x,y+128),"water stitch material");n++;}
  check(!Arrays.equals(a.getRGB(0,0,64,64,null,0,64),a.getRGB(64,0,64,64,null,0,64)),"decor distinct");n++;
  check(water.getWidth()==128&&water.getHeight()==128&&RiftTerrainArt.logical(water).getWidth()==32,"water dimensions");n++;
  check(Arrays.equals(pixels(water),pixels(RiftTerrainArt.water())),"water deterministic");n++;
  for(int y=0;y<128;y++){int p=water.getRGB(0,y),q=water.getRGB(127,y);check(Math.abs((p&255)-(q&255))<=3,"horizontal periodic seam");n++;}
  for(int x=0;x<128;x++){int p=water.getRGB(x,0),q=water.getRGB(x,127);check(Math.abs((p&255)-(q&255))<=3,"vertical periodic seam");n++;}
  if(args.length==0){ImageIO.write(a,"png",Paths.get("rift_synthetic.png").toFile());ImageIO.write(water,"png",Paths.get("rift_water.png").toFile());}
  System.out.println("RiftTerrainArtTest: "+n+" checks passed");
 }
}
