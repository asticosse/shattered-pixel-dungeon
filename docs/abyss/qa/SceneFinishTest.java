/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.util.*;
public final class SceneFinishTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 public static void main(String[] args){
  Set<Integer> hashes=new HashSet<>();
  for(int id=0;id<5;id++){
   BufferedImage a=AbyssSceneFinish.render(id),b=AbyssSceneFinish.render(id);int[] p=pixels(a);
   check(a.getWidth()==400&&a.getHeight()==225,"logical frame");
   check(Arrays.equals(p,pixels(b)),"deterministic scene "+id);
   check(hashes.add(Arrays.hashCode(p)),"distinct biome");
   Set<Integer> colors=new HashSet<>();int edge=0,detail=0;
   for(int y=0;y<225;y++)for(int x=0;x<400;x++){int c=a.getRGB(x,y);colors.add(c);check(c>>>24==255,"opaque");if(x>0&&c!=a.getRGB(x-1,y))edge++;if(x>20&&x<380&&y>20&&y<200&&Math.max(c>>16&255,Math.max(c>>8&255,c&255))>=100)detail++;}
   check(colors.size()>90&&edge>6000&&detail>120,"material and readable detail "+id+" "+colors.size()+"/"+edge+"/"+detail);
  }
  System.out.println("SceneFinishTest: "+n+" checks; five deterministic material/perspective scenes");
 }
}
