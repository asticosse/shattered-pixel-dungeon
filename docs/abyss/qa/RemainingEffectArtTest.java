/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class RemainingEffectArtTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int[] px(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  Path root=Paths.get(args[0]);int frames=0;
  check(RemainingEffectArt.DIMS.length==60,"native item rectangles");
  check(RemainingEffectArt.TEXT_MOTIFS.length()==RemainingEffectArt.TEXT_IDS.length,"text motif mapping");
  for(int k=0;k<4;k++){
   String p=RemainingEffectArt.PATHS[k];int[] s=RemainingEffectArt.SPEC[k];BufferedImage src=ImageIO.read(root.resolve(p).toFile());int[] old=px(src);
   BufferedImage a=RemainingEffectArt.render(p,src),b=RemainingEffectArt.render(p,src);
   check(a.getWidth()==s[0]*4&&a.getHeight()==s[1]*4,"dimensions "+p);check(Arrays.equals(px(a),px(b)),"deterministic");check(Arrays.equals(old,px(src)),"source immutable");
   int cols=s[0]/s[2],rows=s[1]/s[3],w=s[2]*4,h=s[3]*4,count=0;Set<Integer> signatures=new HashSet<>();
   for(int id=0;id<cols*rows;id++)if(RemainingEffectArt.used(k,id)){
    int[] cell=a.getRGB(id%cols*w,id/cols*h,w,h,null,0,w);
    check(Arrays.stream(cell).anyMatch(c->c>>>24>0),"nonempty "+p+":"+id);signatures.add(Arrays.hashCode(cell));count++;
    if(k==0){int[] d=RemainingEffectArt.DIMS[RemainingEffectArt.item(id)];for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(x>=d[0]*4||y>=d[1]*4)check(cell[y*w+x]>>>24==0,"native UV padding");}
   }
   check(count==s[4],"active frame count "+p);check(signatures.size()>=count*0.6,"distinct states "+p);frames+=count;
   for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(x>=cols*w||y>=rows*h||!RemainingEffectArt.used(k,y/h*cols+x/w))check(a.getRGB(x,y)==src.getRGB(x/4,y/4),"unowned pixels "+p);
  }
  check(frames==166,"total active frames");
  System.out.println("RemainingEffectArtTest: "+n+" checks; "+frames+" frames across four atlases");
 }
}
