# Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
"""Run with python3 docs/abyss/qa/check-overhead.py and Java 17+.
Exercise production geometry without Android. Stub the world and rendering only.
"""
import re
import subprocess
import tempfile
from pathlib import Path

root = Path(__file__).resolve().parents[3] / 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
sprite = (root / 'sprites/CharSprite.java').read_text(encoding='utf8')
indicator = (root / 'ui/CharHealthIndicator.java').read_text(encoding='utf8')
geometry = '\n'.join(re.findall(r'private static final int\[\] INK_.*;', sprite))
geometry += '\n'.join(re.findall(r'(?:public|private) (?:static )?(?:float ink\w+|void drawInkRegion)\(.*?\n\t}', sprite, re.S))
status = sprite[sprite.index('public void showStatusWithIcon'):sprite.index('public void idle()')]
bar = indicator[indicator.index('width = sprite.width()'):indicator.index('enemyStyle(')]
source = """
class CharSprite {
    float x=17, y=41, width=12, height=15, dest=73;
    float[] vertices=new float[16];
    Object frame, ch=new Object();
    Object[] poses=new Object[9];
    boolean flipHorizontal, visible=true;
    int pose;
    record Point(float x, float y){}
    Point scale=new Point(1,1), origin=new Point(0,0);
    float width(){return width*scale.x;}
    float height(){return height*scale.y;}
    Point destinationCenter(){return new Point(x+width()/2, dest+height()/2);}
    void updateFrame(){}
    void drawNative(){}
    int inkPose(){return pose;}
    static class Messages {static String format(String t, Object... a){return t;}}
    static class Dungeon {static Dungeon level=new Dungeon(); int width(){return 30;}}
    static class DungeonTilemap {
        static int worldToTile(float x,float y,int width){return (int)(y/16)*width+(int)(x/16);}
    }
    static class FloatingText {
        static float bottom;
        static int key;
        static void show(float x,float y,int k,String t,int c,int i,boolean left){bottom=y;key=k;}
    }
""" + geometry + status + """
    float barY(){
        CharSprite sprite=this;
        float width,x,y;
""" + bar + """
        return y;
    }
    public static void main(String[] args){
        CharSprite s=new CharSprite();
        int checks=0;
        for(float z:new float[]{1f, 1.65f, 2f})for(boolean flip:new boolean[]{false,true}){
            s.scale=new Point(z,z);
            s.flipHorizontal=flip;
            float anchor=0;
            for(s.pose=-1;s.pose<8;s.pose++){
                s.showStatusWithIcon(0,"12",1);
                float bar=s.barY();
                int expected=DungeonTilemap.worldToTile(s.destinationCenter().x,s.dest+s.height(),30);
                if(FloatingText.key!=expected)throw new AssertionError("stack key");
                if(s.pose==-1){
                    if(bar!=s.y-2 || FloatingText.bottom!=s.dest)throw new AssertionError("native");
                }else{
                    s.drawInkRegion(s.pose,s.pose);
                    float top=s.y+s.vertices[1]*z;
                    if(bar+1.5f>top)throw new AssertionError("outline over pose "+s.pose);
                    if(s.pose%4==0)anchor=bar;
                    if(anchor!=bar)throw new AssertionError("bar jitter");
                    float limit=s.pose<4 ? top : bar-0.5f;
                    if(FloatingText.bottom-s.dest+s.y+1>limit)throw new AssertionError("damage overlap");
                }
                checks++;
            }
        }
        System.out.println("Overhead geometry OK: "+checks+" cases");
    }
}
"""
with tempfile.TemporaryDirectory() as tmp:
    path = Path(tmp) / 'CharSprite.java'
    path.write_text(source, encoding='utf8')
    subprocess.run(['java', str(path)], check=True)
