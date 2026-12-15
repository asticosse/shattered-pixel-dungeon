// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.util.*;
public final class V4BossArtTest {
 static int checks;
 static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
 static BufferedImage draw(String n,int f,int v)throws Exception{
  Class<?> c;try{c=Class.forName("V4BossArt");}catch(ClassNotFoundException e){throw new AssertionError("missing new boss silhouettes");}
  return (BufferedImage)c.getDeclaredMethod("render",String.class,int.class,int.class).invoke(null,n,f,v);
 }
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,64,64,null,0,64);}
 static int count(BufferedImage b,int a,int z){int n=0;for(int y=a;y<z;y++)for(int x=0;x<64;x++)if(b.getRGB(x,y)>>>24>100)n++;return n;}
 static int warm(BufferedImage b){int n=0;for(int y=15;y<45;y++)for(int x=12;x<52;x++){int p=b.getRGB(x,y);if((p>>>24)>200&&(p>>16&255)>210&&(p>>8&255)>135&&(p&255)<150)n++;}return n;}
 public static void main(String[] args)throws Exception{
  Set<Integer> shapes=new HashSet<>();int slots=0;
  for(String name:new String[]{"eye","yog","yog_fists"})for(int v=0;v<(name.equals("yog_fists")?6:1);v++){
   int frames=name.equals("yog_fists")?7:10;Set<Integer> poses=new HashSet<>();
   for(int f=0;f<frames;f++){
    BufferedImage a=draw(name,f,v);require(a.getWidth()==64&&a.getHeight()==64,"size");
    require(Arrays.equals(pixels(a),pixels(draw(name,f,v))),"determinism");
    require(count(a,0,64)>35,"empty pose "+name+" "+f+" "+v);
    for(int y=0;y<64;y++)for(int x=0;x<64;x++)if(x<2||x>=62||y<2||y>=62)require(a.getRGB(x,y)>>>24==0,"unsafe gutter");
    require(poses.add(Arrays.hashCode(pixels(a))),"identical pose "+name+" "+f+" "+v);slots++;
   }
   require(count(draw(name,name.equals("yog_fists")?4:9,v),0,32)<count(draw(name,0,v),0,32)/4,"no collapse");
   if(name.equals("yog_fists")){int[] mask=pixels(draw(name,0,v));for(int i=0;i<mask.length;i++)mask[i]=mask[i]>>>24>100?1:0;require(shapes.add(Arrays.hashCode(mask)),"variant has same silhouette");}
  }
  require(count(draw("yog",0,0),0,64)>count(draw("eye",0,0),0,64)*1.15,"boss not monumental");
  require(warm(draw("eye",3,0))>warm(draw("eye",0,0))+20,"charge cue missing");
  require(slots==62&&shapes.size()==6,"coverage");
  System.out.println("OK "+checks+" boss assertions; "+slots+" poses");
 }
}
