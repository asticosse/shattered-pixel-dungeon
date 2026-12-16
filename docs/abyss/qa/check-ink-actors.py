# SPDX-License-Identifier: GPL-3.0-or-later
import tempfile
import sys,pathlib,subprocess,re
p=pathlib.Path(sys.argv[1])/'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/sprites/'
def extract(n,a,b):
 s=(p/(n+'Sprite.java')).read_text();return s[s.index(a):s.index(b,s.index(a))].replace('@Override','')
body=extract('Char','private float[] shadowMatrix', 'private void drawNative()')
body=body[body.index('private static final int[] INK_LEFT' if 'INK_LEFT' in body else 'public synchronized void draw()'):]
hero=extract('Hero','protected int inkPose()', 'public HeroSprite()')
skel=extract('Skeleton','protected int inkPose()', 'public SkeletonSprite()')
raw=(p/'CharSprite.java').read_text()
shadow='\n'.join(re.findall(r'protected float shadow(?:Width|Height|Offset)\s*=.*?;',raw))
matrix=extract('Char','Matrix.translate(shadowMatrix,','// Prison V4, actors.png.')
s="""import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
class Check {
 static class Axis {float y; Axis(float y){this.y=y;}}
 Axis origin=new Axis(0),scale=new Axis(1);
 float y;
 static class RectF{int l,t,r,b;RectF(int l,int t,int r,int b){this.l=l;this.t=t;this.r=r;this.b=b;}}
 static class SmartTexture{RectF uvRect(int l,int t,int r,int b){return new RectF(l,t,r,b);}}
 static class TextureCache{static SmartTexture get(String name){return new SmartTexture();}}
 static class Dungeon{static Object hero=new Object();}
 Object ch=Dungeon.hero,idle="idle",run="run",operate="operate",read="read",fly="fly",die="die",attack="attack",zap="zap",curAnim;
 boolean allowed=true;
 boolean inkWarrior(){return allowed;}
 int curFrame;
 float width=12,height=15;
 boolean flipHorizontal;
 SmartTexture texture=new SmartTexture();
 RectF frame=new RectF(0,0,1,1);
 float[] vertices=new float[16];
 void updateFrame(){}
 void updateVertices(){}
 static int failed;
 static void check(boolean ok,String msg){if(!ok){failed++; System.out.println(msg);}}
 static BufferedImage img;
 int i;
 int[] feet={184,170,181,167,377,364,373,358};
 int[] anchors={96,288,480,672,96,288,480,672};
 static int owner(int x,int y){return (y<192?0:4)+(x<192?0:x<384?1:x<(y<192?590:y<260?591:578)?2:3);}
 """+shadow+"""
 static class Matrix {
  static void translate(float[] m,float x,float y){m[0]=x;m[1]=y;}
  static void scale(float[] m,float x,float y){m[2]=x;m[3]=y;}
 }
 float[] shadowMatrix=new float[4];
 void shadow(){
 """+matrix+"""
 int pixels;
 void drawNative(){
 float dx=(vertices[4]-vertices[0])/(frame.r-frame.l),dy=(vertices[9]-vertices[1])/(frame.b-frame.t);
 check(Math.abs(dx-dy)<.00001,"distortion "+i);
 check(Math.abs(vertices[1]+dy*(feet[i]-frame.t)-height)<.001,"baseline "+i);
 check(Math.abs(vertices[0]+dx*(flipHorizontal?frame.r-anchors[i]:anchors[i]-frame.l)-width/2)<.001,"mirror "+i);
 if(i<4){
  shadow();
  float base=vertices[1]+dy*(feet[i]-frame.t);
  float contact=shadowMatrix[1]+shadowMatrix[3]*base;
  check(Math.abs(contact-base)<=.26f,"shadow detached "+i);
  check(Math.abs(shadowMatrix[0]+width/2*shadowMatrix[2]-width/2)<.001f,"shadow pivot");
  int lo=frame.r,hi=frame.l;
  for(int y=frame.t;y<frame.b;y++)for(int x=frame.l;x<frame.r;x++)if(img.getRGB(x,y)>>>24>=8){
   lo=Math.min(lo,x);hi=Math.max(hi,x+1);
  }
  float l=vertices[0]+dx*(flipHorizontal?frame.r-hi:lo-frame.l)-width/2;
  float r=vertices[0]+dx*(flipHorizontal?frame.r-lo:hi-frame.l)-width/2;
  float limit=i==2?8.61f:8f;
  check(l>=-limit&&r<=limit,"passage width "+i);
  if(i==2)check(flipHorizontal?r<=8:l>=-8,"attack crosses trailing edge");
 }
 int foreign=0;
 for(int y=frame.t;y<frame.b;y++)for(int x=frame.l;x<frame.r;x++)if(img.getRGB(x,y)>>>24>=8){pixels++; if(owner(x,y)!=i)foreign++;}
 check(foreign==0,"foreign pixels "+i+" "+foreign);
 }
 """+body.replace('int pose = inkPose();','int pose = i;')+"""
 static class HeroSprite extends Check {"""+hero+"""}
 static class SkeletonSprite extends Check {"""+skel.replace('com.shatteredpixel.shatteredpixeldungeon.tiles.PrisonWash.active()','allowed')+"""}
 public static void main(String[] args)throws Exception{
 img=ImageIO.read(new File("core/src/main/assets/abyss/v4/actors.png"));
 int[] expected=new int[8];
 for(int y=0;y<384;y++)for(int x=0;x<768;x++)if(img.getRGB(x,y)>>>24>=8)expected[owner(x,y)]++;
 Check a=new Check();
 for(int pose=0;pose<8;pose++){
   float expectedScale=pose<4?1.10f:1.29f;
   check(Math.abs(a.inkUnit(pose)*190/a.height-expectedScale)<.00001f,"XIII scale "+pose);
 }
 for(a.i=0;a.i<8;a.i++)for(boolean flip:new boolean[]{false,true}){
 a.flipHorizontal=flip;a.pixels=0;SmartTexture t=a.texture;RectF f=a.frame;a.draw();
 check(t==a.texture&&f==a.frame,"restore");
 check(a.pixels==expected[a.i],"coverage "+a.i+" "+(a.pixels-expected[a.i]));
 }
 for(Check c:new Check[]{new HeroSprite(),new SkeletonSprite()}){
 c.curAnim=c.run;int steps=0;for(c.curFrame=0;c.curFrame<6;c.curFrame++)steps+=c.inkPose()%4;
 check(steps==3,"unbalanced run");
 if(c instanceof HeroSprite){c.curAnim=c.fly;check(c.inkPose()==1,"fly"); c.curAnim=c.die;c.curFrame=5;check(c.inkPose()==3,"fall");}
 c.allowed=false;check(c.inkPose()==-1,"fallback");
 }
 check(new SkeletonSprite(){}.inkPose()==-1,"vault");
 if(failed>0)throw new AssertionError(failed);
 System.out.println("OK");
 }
}
"""
with tempfile.TemporaryDirectory() as tmp:
    source=pathlib.Path(tmp)/'Check.java'
    source.write_text(s)
    subprocess.run(['java',str(source)],check=True)
