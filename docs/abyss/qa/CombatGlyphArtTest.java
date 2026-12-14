import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
public class CombatGlyphArtTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  int n=0,frames=0;
  for(String p:new String[]{"effects/effects.png","effects/specks.png","effects/spell_icons.png","interfaces/icons.png"}){
   String name=p.substring(p.indexOf('/')+1);BufferedImage src;
   if(args.length>0)src=ImageIO.read(Paths.get(args[0],p).toFile());else if(p.equals("interfaces/icons.png")){src=new BufferedImage(256,128,BufferedImage.TYPE_INT_ARGB);for(int y=0;y<128;y++)for(int x=0;x<256;x++)src.setRGB(x,y,0xff000000|((x*217+y*111)&0xffffff));}else src=ImageIO.read(Paths.get("native_"+name).toFile());
   int[] original=pixels(src);BufferedImage a=CombatGlyphArt.render(p,src),b=CombatGlyphArt.render(p,src);check(a.getWidth()==src.getWidth()*4&&a.getHeight()==src.getHeight()*4,"HD UV");check(Arrays.equals(pixels(a),pixels(b)),"determinism");check(Arrays.equals(original,pixels(src)),"source unchanged");n+=3;
   int[][] rect=CombatGlyphArt.rects(p);Set<Integer> signatures=new HashSet<>();boolean[] owned=new boolean[a.getWidth()*a.getHeight()];
   for(int[] r:rect){int[] colors=a.getRGB(r[0]*4,r[1]*4,r[2]*4,r[3]*4,null,0,r[2]*4);check(Arrays.stream(colors).filter(c->c>>>24>0).count()>30,"visible glyph "+p);check(signatures.add(Arrays.hashCode(colors)),"distinct glyph "+p);for(int y=r[1]*4;y<(r[1]+r[3])*4;y++)for(int x=r[0]*4;x<(r[0]+r[2])*4;x++)owned[y*a.getWidth()+x]=true;frames++;n+=2;}
   for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(!owned[y*a.getWidth()+x]){check(a.getRGB(x,y)==src.getRGB(x/4,y/4),"unused pixel changed");n++;}
   if(args.length==0)ImageIO.write(a,"png",Paths.get("hd_"+name).toFile());
  }
  System.out.println("CombatGlyphArtTest: "+n+" checks; "+frames+" authored frames");
 }
}
