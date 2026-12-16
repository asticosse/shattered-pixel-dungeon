# SPDX-License-Identifier: GPL-3.0-or-later
"""Exercise the actual tap handler with stacked sprites and a 16-unit grid."""
from pathlib import Path
import tempfile
import subprocess

root = Path(__file__).resolve().parents[3] / 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
selector = (root / 'scenes/CellSelector.java').read_text()
game=(root / 'scenes/GameScene.java').read_text()
objects=game[game.index('private static ArrayList<Object> getObjectsAtCell'):game.index('private static ArrayList<String> getObjectNames')]
handler = selector[selector.index("protected void onClick( PointerEvent event )"):selector.index("float zoom( float value )")]
src = r"""
import java.util.*;
class Check {
 static class PointF {float x,y;PointF(float x,float y){this.x=x;this.y=y;}}
 static class Camera {
  static Camera main=new Camera();
  int zoom;
  PointF screenToCamera(int x,int y){return new PointF(x/(float)zoom,y/(float)zoom);}
 }
 static class PointerEvent {PointF current;int button=2;}
 static class DungeonTilemap {
  static PointF tileCenterToWorld(int i){return new PointF(8+i%5*16,8+i/5*16);}
  int screenToTile(int x,int y,boolean assist){
   PointF p=Camera.main.screenToCamera(x,y);
   int pos=(int)(p.x/16)+5*(int)(p.y/16);
   return assist&&wall?pos+5:pos;
  }
 }
 static class Sprite {
  boolean visible; int width,height;
  Sprite(int w,int h){width=w;height=h;}
  boolean overlapsPoint(float x,float y){return x>=40-width/2f&&x<40+width/2f&&y>=42-height&&y<42;}
 }
 static class Char {
  enum Property{OBJECT}
  static boolean hasProp(Char c,Property p){return false;}
  Sprite sprite;int pos=12;
 }
 static class Actor {static Char findChar(int i){return null;}}
 static class Plant {}
 static class Mob extends Char {}
 static class Heap extends Char {boolean seen,hidden;}
 static class Heaps extends HashMap<Integer,Heap>{Collection<Heap> valueList(){return values();}}
 static class Trap {boolean visible;}
 static class Level {
  Map<Integer,Plant> plants=new HashMap<>();
  Map<Integer,Trap> traps=new HashMap<>();
  List<Mob> mobs=new ArrayList<>(); Heaps heaps=new Heaps();
  boolean[] heroFOV=new boolean[25];int[] map=new int[25];
 }
 static class Terrain {static final int TRAP=18,INACTIVE_TRAP=19,SECRET_TRAP=20;}
 static class PrisonWash {static boolean active(){return true;}}
 static class Dungeon {static Level level=new Level();static Char hero=new Char();}
 boolean dragging;
 static boolean wall=false;
 Object target=new DungeonTilemap();
 int result,checks;
 void select(int cell,int button){if(button!=2)throw new AssertionError("button");result=cell;}
"""+objects+handler+r"""
 void tap(int expected,String label){
  PointerEvent event=new PointerEvent();
  // Inside the upper tile but also in the raised part of the lower sprite.
  event.current=new PointF(40*Camera.main.zoom,31*Camera.main.zoom);
  result=-1;onClick(event);
  if(result!=expected)throw new AssertionError(label+" expected "+expected+" got "+result);
  checks++;
 }
 void test(){
  for(int zoom:new int[]{2,4,6,9}){
   Camera.main.zoom=zoom;
   Level level=Dungeon.level=new Level();
   Dungeon.hero.sprite=null;
   Mob mob=new Mob();level.mobs.add(mob);
   Heap heap=new Heap();heap.sprite=new Sprite(12,14);level.heaps.put(12,heap);
   mob.sprite=new Sprite(16,15);
   tap(7,"hidden rat");
   mob.sprite.visible=true;tap(12,"visible rat");
   mob.sprite=new Sprite(12,11);mob.sprite.visible=true;
   tap(12,"snake edge");
   mob.sprite.visible=false;heap.sprite.visible=true;
   tap(7,"unseen chest");
   heap.seen=true;tap(12,"seen chest");
   if(!getObjectsAtCell(12).contains(heap))throw new AssertionError("visible heap missing");
   heap.hidden=true;tap(7,"concealed loot");
   if(getObjectsAtCell(12).contains(heap))throw new AssertionError("concealed heap inspected");
   Dungeon.hero.sprite=new Sprite(12,15);Dungeon.hero.sprite.visible=true;
   tap(12,"warrior");
   level.heroFOV[7]=true;
   level.map[7]=Terrain.SECRET_TRAP;tap(12,"secret trap indistinguishable");
   level.map[7]=Terrain.TRAP;tap(12,"missing trap");
   Trap trap=new Trap();level.traps.put(7,trap);
   tap(12,"trap not revealed");
   trap.visible=true;tap(7,"identified trap");
   level.heroFOV[7]=false;tap(12,"remembered trap");
   level.map[7]=0;level.heaps.clear();
   heap.pos=7;heap.hidden=false;level.heaps.put(7,heap);
   tap(7,"direct chest under hero overlap");
   heap.seen=false;tap(12,"unknown chest");
   mob.pos=7;mob.sprite.visible=true;tap(7,"direct small target");
   mob.sprite.visible=false;tap(12,"unseen target");
   Dungeon.hero.sprite=null;wall=true;tap(12,"wall assistance");wall=false;
  }
  System.out.println("OK "+checks+" tap cases");
 }
 public static void main(String[] args){new Check().test();}
}
"""
with tempfile.TemporaryDirectory() as d:
    p=Path(d)/'Check.java'
    p.write_text(src)
    subprocess.run(['java',str(p)],check=True)
