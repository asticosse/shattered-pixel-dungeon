# SPDX-License-Identifier: GPL-3.0-or-later
"""Test de la classe Tool avec entrées et primitives graphiques simulées."""
from pathlib import Path
import tempfile, subprocess

ui=Path("core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/ui")
frame=(ui/"PrisonFrame.java").read_text()
toolbar=(ui/"Toolbar.java").read_text()
source="""class Check {
 static class PrisonWash {static boolean ink; static boolean active(){return ink;}}
 static class Assets { static class Interfaces{static String TOOLBAR="t";}}
 static class PointerArea {static int ALWAYS_BLOCK=1; int blockLevel;}
 static class Image {
 float x,y,width,height,a=1,b=1; int u,v; String asset;
 Image(String s){asset=s;} void frame(int u,int v,int w,int h){this.u=u;this.v=v;width=w;height=h;}
 float width(){return width;}float height(){return height;}
 void updateVertices(){}void brightness(float f){b=f;}void alpha(float f){a=f;}void resetColor(){b=1;}void tint(int n,float f){}
 }
 static class Button {
 PointerArea hotArea=new PointerArea();boolean active=true;float x,y,width,height;
 Button(){ createChildren(); } void add(Image i){} protected void createChildren(){} protected void layout(){} protected void onPointerUp(){}protected void onPointerDown(){}
 float width(){return width;}float height(){return height;}
 }

 static """+frame[frame.index("public final class PrisonFrame"):]+toolbar[toolbar.index("private static class Tool extends Button"):toolbar.index("private static class QuickslotTool extends Tool")]+"""
 static class QuickslotTool extends Tool {QuickslotTool(){super(64,0,22,24);}}
 static class SlotSwapTool extends Tool {SlotSwapTool(){super(128,0,21,23);}}
 public static void main(String[] args) throws Exception {
 java.awt.image.BufferedImage atlas=javax.imageio.ImageIO.read(new java.io.File("core/src/main/assets/abyss/v4/actions.png"));
 assert atlas.getWidth()==512 && atlas.getHeight()==128;
 java.util.Set<Integer> masks=new java.util.HashSet<>();
 for(int cell=0;cell<4;cell++){
   int pixels=0,lit=0,hash=1;
   for(int y=0;y<128;y++)for(int x=0;x<128;x++){
     int argb=atlas.getRGB(cell*128+x,y);
     int alpha=argb>>>24;
     if(x==0||x==127||y==0||y==127)assert alpha==0:"cell bleed "+cell;
     if(alpha>180){pixels++; if(((argb>>16)&255)>210)lit++;}
     hash=31*hash+alpha;
   }
   assert pixels>2000 && pixels<13000 && lit>100 && masks.add(hash);
 }
 System.out.println("4 atlas cells OK");
 int count=0;
 for(boolean ink:new boolean[]{false,true}){
 PrisonWash.ink=ink;
 Tool q=new QuickslotTool();
 for(int[] r:new int[][]{{0,24,26,2},{24,20,26,2},{44,20,26,2},{128,21,23,3},{64,22,24,1},{106,19,24,1},{86,20,24,1},{88,18,24,1}}){
 int x=r[0],w=r[1],h=r[2],id=r[3];
 Tool t=x==128?new SlotSwapTool():x>=64?q:new Tool(x,0,w,h);
 if(t==q)t.frame(x,0,w,h);
 int glyph=x==0?160:x==24?176:192;
 if(x<64)t.icon(glyph,0,16,16);
 t.x=23.5f;t.y=7;t.layout();
 assert t.width==w&&t.height==h;
 assert t.hotArea.blockLevel==1;
 if (x<64){
   assert t.icon.asset.equals(ink?"abyss/v4/commands.png":"t");
   assert t.icon.u==(ink?(glyph==160?1:glyph==176?4:5)*128:glyph);
   assert t.icon.v==0 && t.icon.width==16 && t.icon.height==16;
   assert t.icon.x==t.x+(w-16)/2f && t.icon.y==t.y+(h-16)/2f;
 }
 if(ink && x<64){
   assert t.base.asset.equals("abyss/v4/commands.png") && t.base.u==0 && t.base.v==0;
   assert t.base.width==20 && t.base.height==20 && t.base.x==t.x+(w-20)/2f && t.base.y==t.y+3;
 }else{
 assert (t.base instanceof PrisonFrame)==ink:"ink="+ink+" x="+x;
 assert t.base.u==(ink?id%2*384+2:x)&&t.base.v==(ink?id/2*384+2:0);
 assert t.base.width==w&&t.base.height==h&&t.base.x==23.5f&&t.base.y==7;
 }
 t.onPointerDown();assert t.base.b==1.4f;t.onPointerUp();assert t.base.b==1;
 t.alpha(.5f);assert t.base.a==.5f;
 t.enable(false);assert !t.active;if(x<64)assert t.icon.a==.4f;t.enable(true);assert t.active;if(x<64)assert t.icon.a==1;
 count++;
 }} System.out.println(count+" cases OK");}
}
"""
with tempfile.TemporaryDirectory() as tmp:
    path=Path(tmp)/"Check.java"
    path.write_text(source)
    subprocess.run(["java","-ea",str(path)],check=True)
