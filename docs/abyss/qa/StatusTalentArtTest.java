import java.awt.image.BufferedImage;
import java.util.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
public class StatusTalentArtTest {
 static int checks;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 static BufferedImage fixture(int w,int h){var b=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);for(int y=0;y<h;y++)for(int x=0;x<w;x++)b.setRGB(x,y,x%8<3?0:0xff777878);return b;}
 public static void main(String[] args)throws Exception{
  Class.forName("StatusTalentArt");int frames=0;
  for(String p:List.of("interfaces/buffs.png","interfaces/large_buffs.png","interfaces/talent_icons.png","interfaces/hero_icons.png")){
   int w=p.endsWith("/buffs.png")||p.endsWith("/hero_icons.png")?128:p.endsWith("/large_buffs.png")?256:512,h=p.endsWith("/buffs.png")?64:p.endsWith("/hero_icons.png")?256:128;
   BufferedImage src=args.length>0?ImageIO.read(Paths.get(args[0],p).toFile()):fixture(w,h);
   int[] old=pixels(src);var a=StatusTalentArt.render(p,src);var b=StatusTalentArt.render(p,src);check(a.getWidth()==w*4&&a.getHeight()==h*4,"dimensions");check(Arrays.equals(pixels(a),pixels(b)),"determinism");check(Arrays.equals(old,pixels(src)),"source immutable");
   int s=StatusTalentArt.cell(p),cols=w/s;Set<Integer> signatures=new HashSet<>();
   for(int id=0;id<cols*(h/s);id++)if(StatusTalentArt.authored(p,id)){int[] v=a.getRGB(id%cols*s*4,id/cols*s*4,s*4,s*4,null,0,s*4);check(Arrays.stream(v).filter(c->c>>>24>0).count()>35,"visible frame");check(signatures.add(Arrays.hashCode(v)),"unique glyph "+p+":"+id);frames++;}
   for(int y=0;y<h*4;y++)for(int x=0;x<w*4;x++){int sx=x/4,sy=y/4,v=a.getRGB(x,y),c=src.getRGB(sx,sy);boolean owned=sx<cols*s&&sy<h/s*s&&StatusTalentArt.authored(p,sy/s*cols+sx/s);if(!owned){check(v>>>24==c>>>24,"unowned alpha");if(x%4==0||x%4==3||y%4==0||y%4==3||sx%s==0||sy%s==0||sx%s==s-1||sy%s==s-1)check(v==c,"native edge");}}
   if(args.length==0)ImageIO.write(a,"png",Paths.get(p.substring(11)).toFile());
  }
  check(frames==430,"172 buff versions, 166 talents and 92 hero frames");
  for(String p:ButtonFinishArt.PATHS){BufferedImage src=args.length>0?ImageIO.read(Paths.get(args[0],p).toFile()):fixture(64,32);var a=ButtonFinishArt.render(p,src);check(a.getWidth()==src.getWidth()*4&&a.getHeight()==src.getHeight()*4,"button size");check(Arrays.equals(pixels(a),pixels(ButtonFinishArt.render(p,src))),"button deterministic");int changed=0;for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++){int v=a.getRGB(x,y),c=src.getRGB(x/4,y/4),r=c>>>16&255,g=c>>>8&255,b=c&255;check(v>>>24==c>>>24,"button alpha");if(Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>25)check(v==c,"button color");if(v!=c)changed++;}check(changed>0,"button surface changed");}
  System.out.println("StatusTalentArtTest: "+checks+" checks; "+frames+" authored frames");
 }
}
