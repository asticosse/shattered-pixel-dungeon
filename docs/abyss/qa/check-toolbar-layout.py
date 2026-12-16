# SPDX-License-Identifier: GPL-3.0-or-later
"""Check the real mobile toolbar layout with logical UI bounds."""
from pathlib import Path
import tempfile,subprocess
s=Path("core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/ui/Toolbar.java").read_text()
fn=s[s.index("protected void layout() {",s.index("add(pickedUp =")):s.index("public static void updateLayout()")]
src="""import java.util.*;
class Toolbar {
    enum Mode {SPLIT,CENTER,GROUP}
    static class PrisonWash {static boolean active(){return true;}}
    static class Game {static void reportException(Exception e){throw new AssertionError(e);}}
    static class Camera{int width,height=225;}
    static class PixelScene {static Camera uiCamera=new Camera();static boolean landscape(){return false;}}
    static class SPDSettings {
      static int interfaceSize(){return 0;}
      static String mode;static boolean swap,flip;
      static boolean quickSwapper(){return swap;}
      static boolean flipToolbar(){return flip;}
      static String toolbarMode(){return mode;}
    }
    static class Button {
      boolean visible=true,active=true;float w,x;int margins;
      Button(float value){w=value;}
      void setPos(float val,float y){x=val;}
      float top(){return 2;}float left(){return x;}float width(){return w;}float right(){return x+w;}
      void enable(boolean b){active=b;}
      void border(int l,int r){margins=l+r;}
      void frame(int u,int v,int ww,int hh){w=ww;}
    }
    static class QuickSlotButton {static int lastVisible;}
    float x=0,y=0,width;boolean lastEnabled=true,swappedQuickslots;
    Button btnSwap=new Button(21),btnWait=new Button(20),btnSearch=new Button(20),btnInventory=new Button(24);
    Button[] btnQuick=new Button[6];
    Toolbar(){for(int i=0;i<6;i++)btnQuick[i]=new Button(22);}
""" + fn + """
 public static void main(String[] args){
  int failing=0,total=0;
  for(Mode mode:Mode.values())for(boolean flip:new boolean[]{false,true})for(boolean swap:new boolean[]{false,true}){
    SPDSettings.mode=mode.name();SPDSettings.flip=flip;SPDSettings.swap=swap;
    for(int w=135;w<=260;w++)for(int pad:new int[]{0,3,13})for(boolean swapped:new boolean[]{false,true}){
     Toolbar t=new Toolbar();
     // GameScene sets x to the left inset and width to the right limit.
     PixelScene.uiCamera.width=w+2*pad;t.x=pad;t.width=w+pad;
     t.swappedQuickslots=swapped;
     t.layout();total++;
     int slots=w>170?6:w>152?5:4;
     if(swap&&slots<6)slots=3;
     int start=slots==3&&swapped?3:0;
     if(t.btnSwap.visible!=(slots==3))throw new AssertionError("swap state");
     List<Button> all=new ArrayList<>(Arrays.asList(t.btnInventory,t.btnWait,t.btnSearch));
     if(t.btnSwap.visible)all.add(t.btnSwap);
     for(int i=0;i<6;i++){
      Button slot=t.btnQuick[i];
      if(slot.visible!=(i>=start&&i<start+slots))throw new AssertionError("slot page");
      if(slot.visible){
       if(slot.width()-slot.margins<16)throw new AssertionError("cropped item");
       all.add(slot);
      }
     }
     all.sort(Comparator.comparingDouble(Button::left));
     float end=pad;
     for(Button b:all){
      if(b.left()<end || b.right()>pad+w || b.width()<16){
       if(failing++==0)System.out.println("first collision "+mode+" width "+w+" pad "+pad+" swap "+swap);
       break;
      }
      end=b.right();
     }
    }
  }
  if(failing>0)throw new AssertionError("overlaps or overflows "+failing+" / "+total);
  System.out.println("OK "+total+" mobile toolbar layouts");
 }
}
"""
with tempfile.TemporaryDirectory() as d:
 p=Path(d)/'Toolbar.java';p.write_text(src);subprocess.run(['java',str(p)],check=True)
