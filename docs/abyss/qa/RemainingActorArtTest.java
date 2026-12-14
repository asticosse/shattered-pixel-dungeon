/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class RemainingActorArtTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int[] px(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  Path root=Paths.get(args[0]);int frames=0;
  for(int k=0;k<RemainingActorArt.NAMES.length;k++){
   String p="sprites/"+RemainingActorArt.NAMES[k]+".png";int[] s=RemainingActorArt.SPEC[k];BufferedImage src=ImageIO.read(root.resolve(p).toFile());int[] old=px(src);
   BufferedImage a=RemainingActorArt.render(root,p,src),b=RemainingActorArt.render(root,p,src);
   check(a.getWidth()==s[0]*4&&a.getHeight()==s[1]*4,"dimensions "+p);check(Arrays.equals(px(a),px(b)),"deterministic");check(Arrays.equals(old,px(src)),"source immutable");
   int cols=s[0]/s[2],rows=s[1]/s[3],w=s[2]*4,h=s[3]*4;
   Set<Integer> signatures=new HashSet<>();
   for(int id=0;id<cols*rows;id++)if(RemainingActorArt.used(k,id)){
    int[] cell=a.getRGB(id%cols*w,id/cols*h,w,h,null,0,w);
    check(Arrays.equals(cell,px(RemainingActorArt.frame(root,k,id))),"native frame placement "+p+":"+id);
    check(Arrays.stream(cell).filter(c->c>>>24>0).count()>0,"nonempty active frame "+p+":"+id);
    signatures.add(Arrays.hashCode(cell));frames++;
   }
   if(k==1||k==3)check(signatures.size()==s[4],"unique avatars or pylon states");
   if(k==2)check(signatures.size()>=12,"guardian poses");
   if(k==4)check(signatures.size()>=36,"elemental poses");
   for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(x>=cols*w||y>=rows*h||!RemainingActorArt.used(k,y/h*cols+x/w))check(a.getRGB(x,y)==src.getRGB(x/4,y/4),"unowned pixels "+p);
  }
  check(frames==70,"six atlas frame count");
  System.out.println("RemainingActorArtTest: "+n+" checks; "+frames+" frames across six atlases, seven avatars");
 }
}
