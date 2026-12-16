# SPDX-License-Identifier: GPL-3.0-or-later
"""Run the actual camp and dialog logic with in-memory storage and logical screen bounds."""
from pathlib import Path
import tempfile
import subprocess

root=Path(__file__).resolve().parents[3]/"core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"
title=(root/"scenes/TitleScene.java").read_text()
entry=title[title.index("btnSupport = new StyledButton"):title.index("add(btnSupport);")]
assert "new WndAbyssCamp()" in entry and "new WndOptions" not in entry,"Refuge still opens an intermediate menu"
def unit(path):
    t=(root/path).read_text()
    return "static "+t[t.index("public "):].replace("com.watabou.noosa.Group","Group")
src=r"""
import java.util.*;
import java.io.IOException;
class Test {
 static int n;
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);n++;}
 static class Bundle extends HashMap<String,Object>{
  int getInt(String k){return (Integer)get(k);}
  boolean getBoolean(String k){return (Boolean)get(k);}
  int[] getIntArray(String k){return (int[])get(k);}
  String[] getStringArray(String k){return (String[])get(k);}
 }
 static class FileUtils {
  static Map<String,Bundle> db=new HashMap<>();
  static Bundle bundleFromFile(String path){return db.get(path);}
  static void bundleToFile(String path,Bundle b){db.put(path,b);}
  static class Handle {String path;boolean exists(){return db.containsKey(path);}}
  static Handle getFileHandle(String path){Handle h=new Handle();h.path=path;return h;}
 }
 static class RectF{float left=2,right=2,top=3,bottom=3;}
 static class PlatformSupport{static int INSET_BLK;RectF getSafeInsets(int i){return new RectF();}}
 static class Game{static int width,height;static PlatformSupport platform=new PlatformSupport();}
 static class Chrome{enum Type{GREY_BUTTON,RED_BUTTON}int marginHor(){return 10;}int marginVer(){return 10;}}
 static class PixelScene {
  static int defaultZoom;
  static boolean landscape(){return Game.width>Game.height;}
  static RenderedTextBlock renderTextBlock(String s,int pt){return new RenderedTextBlock(s,pt);}
 }
 static class Group {
  List<Window> stack=new ArrayList<>();
  void add(Window w){stack.add(w);w.parent=this;}
  Window top(){return stack.get(stack.size()-1);}
  WndOptions dialog(){return (WndOptions)top();}
 }
 static class Window {
  Group parent;Chrome chrome=new Chrome();
  int w,h;List<Element> children=new ArrayList<>();
  void add(Element e){children.add(e);}
  void resize(int x,int y){w=x;h=y;}
  void hide(){parent.stack.remove(this);parent=null;}
  void click(String s){
   for(Element e:children)if(e instanceof StyledButton b&&b.label.startsWith(s)){b.onClick();return;}
   throw new AssertionError("button "+s);
  }
  void verify(){
   check(w<=((Game.width-4)/PixelScene.defaultZoom)-10&&h<=((Game.height-6)/PixelScene.defaultZoom)-10,"safe area");
   int buttons=0,images=0;
   for(Element e:children){
    check(e.x>=0&&e.y>=0&&e.x+e.width()<=w+.02f&&e.bottom()<=h+.02f,"overflow "+e.label);
    if(e instanceof Image){images++;continue;}
    if(e instanceof StyledButton b){
     check(b.reqWidth()<=b.width()&&b.height()>=15,"label "+b.label);buttons++;
    }
    for(Element other:children)if(other!=e)
     check(other.x+other.width()<=e.x+.01||e.x+e.width()<=other.x+.01||
           e.bottom()<=other.y+.01||other.bottom()<=e.y+.01,"overlap "+e.label+" / "+other.label);
   }
   check(buttons==6&&images>=1,"missing action or island");
  }
 }
 static class Element {
  String label="";float x,y,w,h;
  float width(){return w;}float height(){return h;}float bottom(){return y+height();}
  void setPos(float a,float b){x=a;y=b;}
  void setRect(float a,float b,float c,float d){x=a;y=b;w=c;h=d;}
 }
 static class Image extends Element{
  float s=1;
  class Scale{void set(float k){s=k;}}
  Scale scale=new Scale();
  Image(String name,int u,int v,int w,int h){this.w=w;this.h=h;label=name;}
  float width(){return w*s;}float height(){return h*s;}
 }
 static class RenderedTextBlock extends Element{
  RenderedTextBlock(String text,int size){label=text;w=text.length()*size*.6f;h=size+1;}
  void hardlight(int v){}
  void maxWidth(int max){h*=Math.ceil(w/max);w=Math.min(w,max);}
 }
 static class StyledButton extends Element{
  static final int WHITE=0xffffff;int size;boolean multiline;
  StyledButton(Chrome.Type type,String text,int pt){label=text;size=pt;}
  float reqWidth(){return label.length()*size*.61f+6;}
  void textColor(int color){}
  protected void onClick(){}
 }
 static class WndOptions extends Window{
  String[] labels;String message,title;
  WndOptions(String title,String message,String... labels){this.labels=labels;this.message=message;this.title=title;}
  protected boolean enabled(int i){return true;}
  protected void onSelect(int i){}
  void choose(int i){check(enabled(i),"disabled");hide();onSelect(i);}
 }
"""
for filename in ["BastionTalents","GuardianTalents","ScoutTalents","CampState","CampProfile"]:
    src+=unit("abyss/progression/"+filename+".java")
for branch,tree in [('Abyss','Bastion'),('Scout','Scout'),('Guardian','Guardian')]:
    src+=unit('windows/Wnd'+branch+'Talents.java').replace('Node',tree+'Talents.Node')
src+=unit("abyss/V4VisualState.java")+unit("windows/WndAbyssCamp.java")
src+=r"""
 public static void main(String[] args)throws Exception{
  for(int zoom:new int[]{1,3,7})for(int[] size:new int[][]{{135,225},{172,360},{240,160},{360,168},{360,200}}){
   Game.width=size[0]*zoom;Game.height=size[1]*zoom;PixelScene.defaultZoom=zoom;
   FileUtils.db.clear();
   Group scene=new Group();scene.add(new WndAbyssCamp());scene.top().verify();
   scene.top().click("Atelier");check(!scene.dialog().enabled(0),"no funds");scene.dialog().choose(1);
   scene.top().click("Tests");scene.dialog().choose(0);scene.dialog().choose(1);
   check(CampProfile.load().balance()==0,"cancel grant");
   scene.top().click("Tests");scene.dialog().choose(0);scene.dialog().choose(0);
   check(CampProfile.load().balance()==20,"grant");
   int token=CampProfile.load().revision();
   check(!CampProfile.changeTestFragments(token-1,false),"stale fragment credit");
   scene.top().verify();scene.top().click("Atelier");scene.dialog().choose(1);
   check(CampProfile.load().balance()==20,"cancelled payment");
   scene.top().click("Atelier");
   WndOptions receipt=scene.dialog();receipt.choose(0);receipt.onSelect(0);
   check(!CampProfile.buyIfCurrent(CampState.Building.WORKSHOP,token),"stale price");
   check(!CampProfile.changeTestFragments(token,true),"stale reset");
   check(CampProfile.load().balance()==17&&CampProfile.load().revision()==2,"duplicate payment");
   scene.top().verify();
   scene.top().click("Atelier");scene.dialog().choose(0);scene.top().click("Atelier");
   check(scene.dialog().labels.length==1&&CampProfile.load().balance()==12,"maximum");
   scene.dialog().choose(0);scene.top().verify();
   scene.top().click("Tests");scene.dialog().choose(1);
   check(scene.dialog().message.contains("réinitialisés"),"reset warning missing");
   scene.dialog().choose(1);
   check(CampProfile.load().balance()==12,"cancel reset");
   scene.top().click("Tests");scene.dialog().choose(1);scene.dialog().choose(0);
   check(CampProfile.load().balance()==0&&CampProfile.load().level(CampState.Building.WORKSHOP)==0,"test reset");
   check(scene.stack.size()==1,"stale window");
   scene.top().click("Fermer");
   for(int i=0;i<3;i++){
    FileUtils.db.clear();CampProfile.grantTestFragments();
    for(boolean stale:new boolean[]{true,false}){
     scene=new Group();
     scene.add(new WndAbyssCamp());scene.top().click("Talents");scene.dialog().choose(i);
     check(scene.dialog().title.equals(new String[]{"Bastion","Éclaireur","Gardien"}[i]),"tree");
     scene.dialog().choose(0);scene.dialog().choose(0);
     if(stale)CampProfile.grantTestFragments();
     int tokenBefore=CampProfile.load().revision();
     WndOptions detail=scene.dialog();detail.choose(0);detail.onSelect(0);
     check(CampProfile.load().revision()==tokenBefore+(stale?0:1),"talent receipt "+i+" stale="+stale);
     check(scene.stack.size()==1,"repeated confirmation for tree "+i);
    }
   }
  }
  FileUtils.db.clear();
  String run=UUID.randomUUID().toString();
  for(int d=2;d<=23;d++)CampProfile.claim(run,d);
  CampProfile.grantTestFragments();
  for(CampState.Building b:CampState.Building.values())CampProfile.buy(b);
  Group scene=new Group();scene.add(new WndAbyssCamp());
  scene.top().click("Tests");scene.dialog().choose(1);
  check(scene.dialog().message.contains("achats seront conservés"),"retained purchases warning");
  scene.dialog().choose(0);
  check(Arrays.equals(CampProfile.load().levels(),new int[]{1,1,1})&&CampProfile.load().balance()==14,"natural credits");
  System.out.println("OK "+n+" refuge assertions, simulated windows and isolated profiles");
 }
}
"""
with tempfile.TemporaryDirectory() as d:
    p=Path(d)/'Test.java'
    p.write_text(src)
    subprocess.run(['java',str(p)],check=True)
