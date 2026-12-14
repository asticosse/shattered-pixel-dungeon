/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class RegionalStructureArtTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int[] pixels(BufferedImage a){return a.getRGB(0,0,a.getWidth(),a.getHeight(),null,0,a.getWidth());}
 static BufferedImage from(BufferedImage src){BufferedImage out=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);for(int y=0;y<1024;y++)for(int x=0;x<1024;x++)out.setRGB(x,y,src.getRGB(x/4,y/4));return out;}
 public static void main(String[] args)throws Exception{
  Set<Integer> designs=new HashSet<>();
  for(int r=0;r<7;r++){
   String path="environment/tiles_"+RegionalFinishArt.NAMES[r]+".png";BufferedImage src=ImageIO.read(Paths.get(args[0],path).toFile());
   BufferedImage a=from(src),b=from(src);int[] before=pixels(a);
   RegionalStructureArt.install(path,a);RegionalStructureArt.install(path,b);
   check(Arrays.equals(pixels(a),pixels(b)),"determinism "+path);
   int[] changes=new int[256];for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){
    int t=y/64*16+x/64,c=a.getRGB(x,y),old=before[y*1024+x];check(c>>>24==old>>>24,"alpha "+t);
    if(c!=old)changes[t]++;
    if(!RegionalStructureArt.owns(r,t))check(c==old,"unrelated tile "+t);
    if(RegionalStructureArt.door(t)){
     if(x%64<12||x%64>=52||t<224&&y%64>=32||t>=227&&y%64<28)check(c==old,"wall and join protected "+t);
     if(t>=208&&t<=211&&y%64<20)check(c==old,"open doorway");
    }
    if(RegionalStructureArt.metal(r,t)&&(x%64<4||x%64>=60||y%64<4||y%64>=60))check(c==old,"metal boundary");
   }
   for(int t=0;t<256;t++)if(RegionalStructureArt.owns(r,t))check(changes[t]>0,"authored cell "+path+" "+t);
   for(int state=1;state<=3;state++){
    BufferedImage p=RegionalStructureArt.leaf(r,state);check(designs.add(Arrays.hashCode(pixels(p))),"distinct leaf");
    // All four wall neighbours reuse the exact same panel where native pixels are present.
    for(int t=208+4*state;t<212+4*state;t++)for(int y=0;y<20;y++)for(int x=12;x<52;x++){int c=a.getRGB(t%16*64+x,t/16*64+y);if(c>>>24!=0)check((c&0xffffff)==(p.getRGB(x,y+36)&0xffffff),"lower leaf split");}
    int t=226+state;for(int y=28;y<64;y++)for(int x=12;x<52;x++){int c=a.getRGB(t%16*64+x,t/16*64+y);if(c>>>24!=0)check((c&0xffffff)==(p.getRGB(x,y-28)&0xffffff),"upper leaf split");}
   }
  }
  // Existing water renderer: exact inherited edge samples, periodic detail only inside.
  for(int r=0;r<5;r++){
   String path="environment/water"+r+".png";BufferedImage src=ImageIO.read(Paths.get(args[0],path).toFile());
   BufferedImage prev=AbyssArt.transform(src,path),out=RegionalTerrainArt.render(path,src);int w=out.getWidth(),h=out.getHeight();
   check(w==4*src.getWidth()&&h==4*src.getHeight(),"water size");
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(x<4||x>=w-4||y<4||y>=h-4)check(out.getRGB(x,y)==prev.getRGB(x*prev.getWidth()/w,y*prev.getHeight()/h),"water edge");
  }
  check(designs.size()==21,"21 regional closed/locked/crystal designs");
  System.out.println("RegionalStructureArtTest: "+n+" checks, 21 side leaves, cage, mining structures and five water borders");
 }
}
