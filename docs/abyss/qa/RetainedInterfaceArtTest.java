/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.Arrays;
import javax.imageio.ImageIO;
public final class RetainedInterfaceArtTest {
 public static void main(String[] args)throws Exception{
  for(String name:new String[]{"abyss_banners","change_icons"}){
   String p="interfaces/"+name+".png";BufferedImage original=ImageIO.read(Paths.get(args[0],p).toFile()),out=RetainedInterfaceArt.render(p,original);
   int w=original.getWidth(),h=original.getHeight();
   if(out.getWidth()!=w||out.getHeight()!=h||!Arrays.equals(original.getRGB(0,0,w,h,null,0,w),out.getRGB(0,0,w,h,null,0,w)))throw new AssertionError(p);
  }
  System.out.println("RetainedInterfaceArtTest: title identity and historical changelog preserved exactly");
 }
}
