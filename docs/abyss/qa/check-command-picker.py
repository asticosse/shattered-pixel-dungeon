# SPDX-License-Identifier: GPL-3.0-or-later
"""Run the toolbar's actual selector against fake bags, player state and windows."""
from pathlib import Path
import tempfile, subprocess

toolbar = Path("core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/ui/Toolbar.java").read_text()
start = toolbar.index("private Tool category(")
body = toolbar[start:toolbar.index("\n\t@Override", start)]
src = """
class Pick {
 static class Tool {
  int icon;
  Tool(int a,int b,int c,int d){}
  void glyph(int i){icon=i;}
  protected void onClick(){}
 }
 static class Item {boolean kept;boolean keptThroughLostInventory(){return kept;}}
 static class Potion extends Item {}
 static class TrapItem extends Item {}
 static class Bag extends Item {}
 static class PotionBandolier extends Bag {}
 static class Belongings {
  static class Backpack extends Bag {}
  boolean lost;
  boolean lostInventory(){return lost;}
 }
 static class Hero {
  boolean ready=true,alive=true;
  boolean isAlive(){return alive;}
  Belongings belongings=new Belongings();
 }
 static class Dungeon {static Hero hero=new Hero();}
 static class WndBag {
  static abstract class ItemSelector {
   abstract String textPrompt();
   abstract Class<? extends Bag> preferredBag();
   abstract boolean itemSelectable(Item i);
   abstract void onSelect(Item i);
  }
 }
 static class WndUseItem {
  Item selected;
  WndUseItem(Object o, Item i){selected=i;}
 }
 static class GameScene {
  static boolean cancelled;
  static WndBag.ItemSelector picker;
  static WndUseItem sheet;
  static boolean cancel(){return cancelled;}
  static void selectItem(WndBag.ItemSelector p){picker=p;}
  static void show(WndUseItem w){sheet=w;}
 }
""" + body + """
 public static void main(String[] args) {
  Hero hero=Dungeon.hero;
  for(boolean potions:new boolean[]{false,true}){
   Tool tool=new Pick().category(potions);
   assert tool.icon==(potions?2:3);
   GameScene.picker=null;
   hero.ready=false;tool.onClick();assert GameScene.picker==null;
   hero.ready=true;hero.alive=false;tool.onClick();assert GameScene.picker==null;
   hero.alive=true;GameScene.cancelled=true;tool.onClick();assert GameScene.picker==null;
   GameScene.cancelled=false;tool.onClick();
   var picker=GameScene.picker;
   assert picker.preferredBag()==(potions?PotionBandolier.class:Belongings.Backpack.class);
   assert picker.textPrompt().contains(potions?"potion":"piège");
   Item target=potions?new Potion():new TrapItem();
   Item other=potions?new TrapItem():new Potion();
   GameScene.sheet=null;
   for(Item i:new Item[]{null,other,new Item()}){
    assert !picker.itemSelectable(i);
    picker.onSelect(i);assert GameScene.sheet==null;
   }
   assert picker.itemSelectable(target);
   hero.belongings.lost=true;
   picker.onSelect(target);assert GameScene.sheet==null;
   target.kept=true;picker.onSelect(target);assert GameScene.sheet.selected==target;
   hero.belongings.lost=false;
  }
  System.out.println("OK potion and trap selectors, cancellation, lost inventory and action sheet");
 }
}
"""
with tempfile.TemporaryDirectory() as d:
    p = Path(d)/"Pick.java"
    p.write_text(src)
    subprocess.run(["java", "-ea", str(p)], check=True)
