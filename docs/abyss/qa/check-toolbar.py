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
 float x,y,width,height,a=1,b=1; int u,v;
 Image(String s){} void frame(int u,int v,int w,int h){this.u=u;this.v=v;width=w;height=h;}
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
 public static void main(String[] args) {
 int count=0;
 for(boolean ink:new boolean[]{false,true}){
 PrisonWash.ink=ink;
 Tool q=new QuickslotTool();
 for(int[] r:new int[][]{{0,24,26,2},{24,20,26,2},{44,20,26,2},{128,21,23,3},{64,22,24,1},{106,19,24,1},{86,20,24,1},{88,18,24,1}}){
 int x=r[0],w=r[1],h=r[2],id=r[3];
 Tool t=x==128?new SlotSwapTool():x>=64?q:new Tool(x,0,w,h);
 if(t==q)t.frame(x,0,w,h);
 if(x<64)t.icon(160,0,16,16);
 t.x=23.5f;t.y=7;t.layout();
 assert t.width==w&&t.height==h&&t.base.width==w&&t.base.height==h&&t.base.x==23.5f&&t.base.y==7;
 assert t.hotArea.blockLevel==1;
 assert (t.base instanceof PrisonFrame)==ink:"ink="+ink+" x="+x;
 assert t.base.u==(ink?id%2*384+2:x)&&t.base.v==(ink?id/2*384+2:0);
 t.onPointerDown();assert t.base.b==1.4f;t.onPointerUp();assert t.base.b==1;
 t.alpha(.5f);assert t.base.a==.5f;
 t.enable(false);assert !t.active;t.enable(true);assert t.active;
 count++;
 }} System.out.println(count+" cases OK");}
}
"""
with tempfile.TemporaryDirectory() as tmp:
    path=Path(tmp)/"Check.java"
    path.write_text(source)
    subprocess.run(["java","-ea",str(path)],check=True)
