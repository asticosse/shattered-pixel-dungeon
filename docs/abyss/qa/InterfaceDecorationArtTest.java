/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class InterfaceDecorationArtTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int[] px(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 static boolean rect(int x,int y,int a,int b,int w,int h){return x>=a&&x<a+w&&y>=b&&y<b+h;}
 static boolean used(String p,int x,int y){
  if(p.endsWith("/badges.png"))return InterfaceDecorationArt.BADGES.containsKey(y/16*8+x/16);
  if(p.endsWith("/surface.png"))return rect(x,y,0,0,88,125)||rect(x,y,88,0,49,20)||rect(x,y,88,20,49,22)||rect(x,y,88,42,50,18)||rect(x,y,88,60,64,14)||rect(x,y,88,74,16,22);
  if(p.endsWith("/banners.png"))return rect(x,y,0,157,127,68)||rect(x,y,128,157,128,35);
  return true;
 }
 public static void main(String[] args)throws Exception{
  Path root=Paths.get(args[0]);Set<Integer> signatures=new HashSet<>();
  check(InterfaceDecorationArt.BADGES.size()==98,"declared badges");
  String badges=Files.readString(root.getParent().resolve("java/com/shatteredpixel/shatteredpixeldungeon/Badges.java"));
  String part=badges.substring(badges.indexOf("public enum Badge {"),badges.indexOf("public boolean meta;"));
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("[A-Z][A-Z0-9_]+\\s*\\(\\s*(\\d+)").matcher(part);
  Set<Integer> declared=new HashSet<>();while(m.find())declared.add(Integer.parseInt(m.group(1)));check(declared.equals(InterfaceDecorationArt.BADGES.keySet()),"all native badge declarations");
  for(String p:InterfaceDecorationArt.PATHS){
   BufferedImage src=ImageIO.read(root.resolve(p).toFile());int[] before=px(src);
   BufferedImage a=InterfaceDecorationArt.render(p,src),b=InterfaceDecorationArt.render(p,src);
   check(a.getWidth()==src.getWidth()*4&&a.getHeight()==src.getHeight()*4,"native dimensions "+p);
   check(Arrays.equals(px(a),px(b)),"deterministic "+p);check(Arrays.equals(before,px(src)),"source immutable");
   for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++){int old=src.getRGB(x/4,y/4),v=a.getRGB(x,y);if(!used(p,x/4,y/4))check(old==v,"unused pixels "+p);if(p.contains("/arcs"))check(old>>>24==v>>>24,"arc alpha");}
   if(p.endsWith("/badges.png"))for(int id:declared){int[] cell=a.getRGB(id%8*64,id/8*64,64,64,null,0,64);check(Arrays.stream(cell).filter(q->q>>>24>0).count()>1500,"visible badge "+id);check(signatures.add(Arrays.hashCode(cell)),"unique badge "+id);}
   if(p.endsWith("/surface.png"))check(a.getRGB(44*4,62*4)>>>24==0,"frame center transparent");
   if(p.endsWith("/banners.png")){BufferedImage fr=InterfaceDecorationArt.result(src,true);check(!Arrays.equals(px(fr),px(a)),"localized images");for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(!used(p,x/4,y/4))check(fr.getRGB(x,y)==a.getRGB(x,y),"language only result rectangles");
    Path dir=Files.createTempDirectory("abyss-fr");try{InterfaceDecorationArt.installFrench(dir,src);BufferedImage lo=ImageIO.read(dir.resolve(InterfaceDecorationArt.FR).toFile());check(lo.getWidth()==512&&lo.getHeight()==256,"logical FR");check(Arrays.equals(px(fr),px(ImageIO.read(dir.resolve("abyss_hd").resolve(InterfaceDecorationArt.FR+".png").toFile()))),"installed HD FR");}finally{try(var files=Files.walk(dir)){for(Path f:files.sorted(Comparator.reverseOrder()).collect(java.util.stream.Collectors.toList()))Files.deleteIfExists(f);}}
   }
  }
  System.out.println("InterfaceDecorationArtTest: "+n+" checks; 98 badges and six native UI atlases, French result banner");
 }
}
