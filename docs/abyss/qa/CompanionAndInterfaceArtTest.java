import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
public class CompanionAndInterfaceArtTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int[] pixels(BufferedImage im){return im.getRGB(0,0,im.getWidth(),im.getHeight(),null,0,im.getWidth());}
 public static void main(String[] args)throws Exception{
  var pet=ImageIO.read(Paths.get(args.length==0?"native_pet.png":args[0]+"/sprites/pet.png").toFile());int[] original=pixels(pet);var out=CompanionArt.render(pet);check(out.getWidth()==512&&out.getHeight()==64,"UV dimensions");check(Arrays.equals(pixels(out),pixels(CompanionArt.render(pet))),"determinism");check(Arrays.equals(original,pixels(pet)),"source unchanged");Set<Integer> signatures=new HashSet<>();int n=3;
  for(int f=0;f<8;f++){
   int x0=16,y0=16,x1=-1,y1=-1;for(int y=0;y<16;y++)for(int x=0;x<16;x++)if(pet.getRGB(f*16+x,y)>>>24!=0){x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);}
   int count=0;for(int y=0;y<64;y++)for(int x=0;x<64;x++){int a=out.getRGB(f*64+x,y)>>>24;if(a>0){check(x>=4*x0&&x<4*(x1+1)&&y>=4*y0&&y<4*(y1+1),"pose within native bounds");count++;}n++;}
   if(f<7){check(count>200,"pose coverage");check(signatures.add(Arrays.hashCode(out.getRGB(f*64,0,64,64,null,0,64))),"distinct pose");}else check(count==0,"unused pose");n++;
  }
  for(String name:new String[]{"chrome","status_pane","menu_pane","toolbar","boss_hp"}){
   String path="interfaces/"+name+".png";BufferedImage src;
   if(args.length>0)src=ImageIO.read(Paths.get(args[0],path).toFile());else{src=new BufferedImage(32,16,BufferedImage.TYPE_INT_ARGB);for(int y=0;y<16;y++)for(int x=0;x<32;x++)src.setRGB(x,y,x<8?0:x<16?0xff777878:x<24?0xffc72b35:0xffeaeaea);}
   var ui=InterfaceSurfaceArt.render(path,src);check(ui.getWidth()==src.getWidth()*4&&ui.getHeight()==src.getHeight()*4,"UI dimensions");check(Arrays.equals(pixels(ui),pixels(InterfaceSurfaceArt.render(path,src))),"UI deterministic");int changed=0;
   for(int y=0;y<ui.getHeight();y++)for(int x=0;x<ui.getWidth();x++){int a=ui.getRGB(x,y),b=src.getRGB(x/4,y/4);check(a>>>24==b>>>24,"UI alpha");if(name.equals("chrome")&&x>=152&&x<176&&y<24){if(b>>>24==0)check(a==b,"transparent button");}else if(InterfaceSurfaceArt.protectedColor(b))check(a==b,"semantic colors");if(a!=b)changed++;n++;}check(changed>0,"visible UI material");n++;
  }
  if(args.length==0)ImageIO.write(out,"png",Paths.get("pet_hd.png").toFile());System.out.println("CompanionAndInterfaceArtTest: "+n+" checks, seven poses and five UI surfaces");
 }
}
