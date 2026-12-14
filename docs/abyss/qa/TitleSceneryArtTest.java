/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class TitleSceneryArtTest {
 static int checks;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  int frames=0;Set<Integer> hashes=new HashSet<>();Path tmp=Files.createTempDirectory("abyss-title-test");
  try{
   Path srcRoot=tmp.resolve("src"),dst=tmp.resolve("dst");
   for(int k=0;k<TitleSceneryArt.NAMES.length;k++){
    String p="splashes/title/"+TitleSceneryArt.NAMES[k]+".png";int[] s=TitleSceneryArt.SPEC[k];
    BufferedImage src=ImageIO.read(Paths.get(args[0],p).toFile());int[] original=pixels(src);
    BufferedImage a=TitleSceneryArt.render(p,src),b=TitleSceneryArt.render(p,src);
    check(a.getWidth()==s[0]&&a.getHeight()==s[1],"native dimensions "+p);
    check(Arrays.equals(original,pixels(src)),"source unchanged");check(Arrays.equals(pixels(a),pixels(b)),"determinism");
    int cols=s[0]/s[2],rows=s[1]/s[3];
    for(int y=0;y<s[1];y++)for(int x=0;x<s[0];x++)if(x>=cols*s[2]||y>=rows*s[3]||y/s[3]*cols+x/s[2]>=s[4])check(a.getRGB(x,y)==src.getRGB(x,y),"unused pixels");
    for(int id=0;id<s[4];id++){
     int ox=id%cols*s[2],oy=id/cols*s[3];BufferedImage f=TitleSceneryArt.frame(k,id);int[] pp=pixels(f);
     check(Arrays.equals(pp,a.getRGB(ox,oy,s[2],s[3],null,0,s[2])),"frame placement");
     check(!Arrays.equals(pp,src.getRGB(ox,oy,s[2],s[3],null,0,s[2])),"original frame replaced");
     int opaque=0,clear=0;for(int c:pp){if((c>>>24)==255)opaque++;if((c>>>24)==0)clear++;}
     check(opaque>100&&clear>100,"visible and transparent "+p+" "+id);check(hashes.add(Arrays.hashCode(pp)),"distinct composition");frames++;
     if(k==0){BufferedImage first=TitleSceneryArt.frame(0,0);for(int y=0;y<s[3];y++)for(int x=0;x<s[2];x++)if(x<9||x>=s[2]-9||y<9||y>=s[3]-9)check(f.getRGB(x,y)==first.getRGB(x,y),"arch overlap boundary");}
    }
    Path copied=srcRoot.resolve(p);Files.createDirectories(copied.getParent());Files.copy(Paths.get(args[0],p),copied);
   }
   check(AbyssArt.generate(srcRoot,dst)==4,"generator count");
   check(Files.readAllLines(dst.resolve("abyss-art-inventory.tsv")).stream().filter(l->l.endsWith("\tauthored_title_scenery")).count()==4,"manifest status");
   check(frames==52,"all active frames");
  }finally{try(var files=Files.walk(tmp)){for(Path p:files.sorted(Comparator.reverseOrder()).collect(java.util.stream.Collectors.toList()))Files.deleteIfExists(p);}}
  System.out.println("TitleSceneryArtTest: "+checks+" checks; "+frames+" title frames");
 }
}
