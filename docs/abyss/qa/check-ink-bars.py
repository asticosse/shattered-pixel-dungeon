# SPDX-License-Identifier: GPL-3.0-or-later
import pathlib, subprocess, tempfile
p=pathlib.Path('core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/ui/StatusPane.java').read_text()
start=p.index('if (hpBarMaxWidth < 82)')
end=p.index('hp.x = shieldHP.x',start)
source="""
class Bars {
  static class PrisonWash { static boolean active(){return true;} }
  static class Bar {
    int width=50;
    float x,y;
    boolean visible;
    void frame(int u,int v,int w,int h){ width=w; }
  }
  public static void main(String[] args) {
    for(int hpBarMaxWidth=21;hpBarMaxWidth<=50;hpBarMaxWidth++) {
       Bar hp=new Bar(), shieldHP=new Bar(), Dot=new Bar(), hpCutout=new Bar();
       float hpleft=0, y=0;
       """+p[start:end]+"""
       assert hpleft+hp.width==hpBarMaxWidth : hpBarMaxWidth;
       assert hp.width==shieldHP.width && hp.width==Dot.width;
    }
  }
}
"""
with tempfile.TemporaryDirectory() as tmp:
    f=pathlib.Path(tmp)/'Bars.java'
    f.write_text(source)
    subprocess.run(['java','-ea',str(f)],check=True)
