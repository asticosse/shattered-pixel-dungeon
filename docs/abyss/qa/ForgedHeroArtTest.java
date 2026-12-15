import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.Arrays;
import javax.imageio.ImageIO;
public final class ForgedHeroArtTest{
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args)throws Exception{
  BufferedImage atlas=ForgedHeroArt.atlas();
  check(atlas.getWidth()==1024&&atlas.getHeight()==512,"HD atlas size");
  for(int tier=0;tier<8;tier++){
   for(int slot=0;slot<21;slot++){
    BufferedImage frame=ForgedHeroArt.frame(slot,tier);
    check(Arrays.stream(pixels(frame)).filter(c->(c>>>24)>0).count()>150,"frame populated "+tier+":"+slot);
    for(int y=0;y<60;y++)check(frame.getRGB(0,y)==0&&frame.getRGB(47,y)==0,"transparent margin");
    int[] raw=pixels(frame), actual=atlas.getRGB(slot*48,tier*60,48,60,null,0,48);
    check(Arrays.equals(V4MaterialFinish.volume(raw,48,60,true),actual),"mapped finished slot");
    for(int i=0;i<raw.length;i++){
     check(raw[i]>>>24==actual[i]>>>24,"mapped alpha");
     if(raw[i]>>>24!=255)check(raw[i]==actual[i],"transparent or antialiased edge");
     for(int shift=0;shift<24;shift+=8)check(Math.abs((raw[i]>>>shift&255)-(actual[i]>>>shift&255))<=20,"bounded material finish");
    }
   }
   check(!Arrays.equals(pixels(ForgedHeroArt.frame(0,tier)),pixels(ForgedHeroArt.frame(2,tier))),"walk");
   check(!Arrays.equals(pixels(ForgedHeroArt.frame(13,tier)),pixels(ForgedHeroArt.frame(14,tier))),"attack");
   check(!Arrays.equals(pixels(ForgedHeroArt.frame(0,tier)),pixels(ForgedHeroArt.frame(12,tier))),"fall");
   if(tier>0)check(!Arrays.equals(pixels(ForgedHeroArt.frame(0,tier-1)),pixels(ForgedHeroArt.frame(0,tier))),"tier differs");
  }
  check(atlas.getRGB(1023,511)==0,"gutter");
  int min=60,max=-1;BufferedImage idle=ForgedHeroArt.frame(0,0);
  for(int y=0;y<60;y++)for(int x=0;x<48;x++)if((idle.getRGB(x,y)>>>24)>0){min=Math.min(min,y);max=Math.max(max,y);}
  check(max-min>=50&&max>=56,"full-sized hero");
  Path root=Files.createTempDirectory("abyss-forged-test"),source=root.resolve("source"),dest=root.resolve("output");
  Files.createDirectories(source.resolve("abyss_source"));Files.writeString(source.resolve("abyss_source/artificer.design"),"test");
  check(AbyssArt.generate(source,dest)==2,"two bespoke atlases");
  BufferedImage logical=ImageIO.read(dest.resolve("sprites/abyss_artificer.png").toFile());
  check(logical.getWidth()==256&&logical.getHeight()==128,"logical dimensions");
  check(Arrays.equals(pixels(atlas),pixels(ImageIO.read(dest.resolve("abyss_hd/sprites/abyss_artificer.png.png").toFile()))),"installed replacement");
  BufferedImage portrait=ImageIO.read(dest.resolve("splashes/abyss_artificer.png").toFile());
  check(portrait.getWidth()==800&&portrait.getHeight()==450,"selection portrait");
  check(Files.readString(dest.resolve("abyss-art-inventory.tsv")).contains("bespoke_pixel_raster"),"manifest");
  BufferedImage icons=ImageIO.read(dest.resolve("abyss_hd/interfaces/abyss_forge_icons.png.png").toFile());
  check(icons.getWidth()==192&&icons.getHeight()==160,"HD icon atlas");
  BufferedImage logicalIcons=ImageIO.read(dest.resolve("interfaces/abyss_forge_icons.png").toFile());
  check(logicalIcons.getWidth()==96&&logicalIcons.getHeight()==80,"logical icons");
  int[][] glyphs=new int[26][];
  for(int k=0;k<26;k++){
   glyphs[k]=icons.getRGB(k%6*32,k/6*32,32,32,null,0,32);
   check(Arrays.stream(glyphs[k]).anyMatch(c->(c>>>24)>0),"icon "+k);
   for(int j=0;j<k;j++)check(!Arrays.equals(glyphs[k],glyphs[j]),"unique icon "+k+":"+j);
  }
  System.out.println("ForgedHeroArtTest: "+n+" checks passed");
 }
}
