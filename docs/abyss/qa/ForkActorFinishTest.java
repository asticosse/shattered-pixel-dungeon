/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class ForkActorFinishTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  Path root=Paths.get(args[0]),tmp=Files.createTempDirectory("abyss-fork-finish"),src=tmp.resolve("source"),dest=tmp.resolve("out");
  Files.createDirectories(src.resolve("sprites"));
  for(String name:new String[]{ForkActorFinish.ACTORS,ForkActorFinish.TOWERS,ForkActorFinish.CHAMPION}){
   Files.copy(root.resolve(name),src.resolve(name));
   BufferedImage old=ImageIO.read(root.resolve(name).toFile()),a=ForkActorFinish.render(name,old);
   int[] p=pixels(old),q=pixels(a);int w=old.getWidth(),h=old.getHeight(),changed=0;
   check(a.getWidth()==w&&a.getHeight()==h,"same native geometry");
   check(Arrays.equals(q,pixels(ForkActorFinish.render(name,old))),"determinism");check(Arrays.equals(p,pixels(old)),"source immutable");
   for(int y=0;y<h;y++)for(int x=0;x<w;x++){
    int i=y*w+x;
    check(p[i]>>>24==q[i]>>>24,"alpha");
    if(!ForkActorFinish.used(name,y/48,x/48)||x%48==0||x%48==47||y%48==0||y%48==47||ForkActorFinish.protect(name,p[i]))check(p[i]==q[i],"protected/reserved");
    if(p[i]!=q[i]){changed++;for(int sh:new int[]{16,8,0})check(Math.abs((p[i]>>sh&255)-(q[i]>>sh&255))<=9,"bounded material");}
   }
   check(changed>0,name+" visible changes");System.out.println(name+": "+changed+" native pixels finished");
  }
  check(AbyssArt.generate(src,dest)==3,"three alternate fork assets");
  for(String name:new String[]{ForkActorFinish.ACTORS,ForkActorFinish.TOWERS,ForkActorFinish.CHAMPION})check(Arrays.equals(pixels(ForkActorFinish.render(name,ImageIO.read(root.resolve(name).toFile()))),pixels(ImageIO.read(dest.resolve("abyss_hd").resolve(name+".png").toFile()))),"installed "+name);
  System.out.println("ForkActorFinishTest: "+n+" checks; source masks, state colors and range overlay preserved");
 }
}
