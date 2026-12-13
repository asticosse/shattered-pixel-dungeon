import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public class MineRaidersTest {
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("MineRaidersArt");}catch(ClassNotFoundException e){throw new AssertionError("missing mine raider art");}
  var render=c.getDeclaredMethod("render",String.class,BufferedImage.class);
  String[] names={"gnoll_guard","gnoll_sapper","gnoll_geomancer","larva"};
  int[][] specs={{256,16,12,16,11,1},{256,16,12,15,11,1},{256,32,12,16,11,2},{128,8,12,8,9,1}};
  int count=0;
  for(int k=0;k<names.length;k++){
   String p="sprites/"+names[k]+".png"; int[] s=specs[k];int w=s[2]*4,h=s[3]*4,cols=s[0]/s[2];
   BufferedImage src=ImageIO.read(Paths.get(args[0],p).toFile());int[] before=src.getRGB(0,0,s[0],s[1],null,0,s[0]);
   BufferedImage a=(BufferedImage)render.invoke(null,p,src),b=(BufferedImage)render.invoke(null,p,src);
   if(a.getWidth()!=s[0]*4||a.getHeight()!=s[1]*4)throw new AssertionError("dimensions "+p);
   if(!Arrays.equals(before,src.getRGB(0,0,s[0],s[1],null,0,s[0])))throw new AssertionError("source changed");
   if(!Arrays.equals(a.getRGB(0,0,a.getWidth(),a.getHeight(),null,0,a.getWidth()),b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth())))throw new AssertionError("nondeterministic");
   boolean[][] owned=new boolean[a.getHeight()][a.getWidth()];Set<Integer> hashes=new HashSet<>();
   for(int v=0;v<s[5];v++)for(int f=0;f<s[4];f++){
    int x=f%cols*w,y=v*h;int[] px=a.getRGB(x,y,w,h,null,0,w);
    if(Arrays.stream(px).noneMatch(i->(i>>>24)>0)||!hashes.add(Arrays.hashCode(px)))throw new AssertionError("empty or duplicate "+p+":"+v+":"+f);
    for(int i=0;i<w;i++)if((px[i]>>>24)!=0||(px[(h-1)*w+i]>>>24)!=0)throw new AssertionError("vertical border "+p+":"+f);
    for(int i=0;i<h;i++)if((px[i*w]>>>24)!=0||(px[i*w+w-1]>>>24)!=0)throw new AssertionError("horizontal border "+p+":"+f);
    for(int yy=y;yy<y+h;yy++)for(int xx=x;xx<x+w;xx++)owned[yy][xx]=true;count++;
   }
   for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(!owned[y][x]&&a.getRGB(x,y)!=src.getRGB(x/4,y/4))throw new AssertionError("unowned pixel changed");
   if(args.length>1)ImageIO.write(a,"png",Paths.get(args[1],names[k]+"_render.png").toFile());
  }
  if(count!=53)throw new AssertionError("frame count "+count);
  System.out.println("MineRaidersTest: four atlases, "+count+" distinct frames; dimensions, determinism and unused pixels verified");
 }
}
