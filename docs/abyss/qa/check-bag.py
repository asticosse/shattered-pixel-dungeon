# SPDX-License-Identifier: GPL-3.0-or-later
"""Run the production atlas selection with isolated scene and heap state."""
from pathlib import Path
import tempfile, subprocess
source = Path('core/src/main/java/com/shatteredpixel/shatteredpixeldungeon')
text = (source/'sprites/ItemSprite.java').read_text()
method = text[text.index('private int prisonRelic'):text.index('public void frame( int image')]
test = """
class Check {
 static class PrisonWash {static boolean enabled; static boolean active(){return enabled;}}
 static class ItemSpriteSheet {
   static final int POTION_CRIMSON=352,POTION_IVORY=363,SCROLL_KAUNAN=304,
     SCROLL_TIWAZ=315,IRON_KEY=55,WORN_KEY=58,
     RING_GARNET=224,ARMOR_CLOTH=176,ARTIFACT_SANDALS=256;
 }
 Object heap;
 boolean inSlot;
 """+method+"""
 public static void main(String[] args) {
    Check c = new Check();
    for(int bits=0;bits<8;bits++){
      PrisonWash.enabled=(bits&1)!=0;
      c.heap=(bits&2)==0?null:new Object();
      c.inSlot=(bits&4)!=0;
      int count=0;
      for(int i=0;i<512;i++){
         int expected=i>=352&&i<364?i-352:i>=304&&i<316?i-292:i>=55&&i<59?i-31:
           i>=224&&i<236?28+i-224:i>=176&&i<187?40+i-176:i>=256&&i<260?51+i-256:-1;
         if(!PrisonWash.enabled || (bits&6)==0) expected=-1;
         int actual=c.prisonRelic(i);
         assert actual==expected : bits+" / "+i+" got "+actual+" expected "+expected;
         if(actual>=0) count++;
      }
      assert count==((bits&1)!=0 && (bits&6)!=0?55:0);
    }
    System.out.println("OK 4096 scene, slot, heap and icon checks");
 }
}
"""
with tempfile.TemporaryDirectory() as tmp:
    path=Path(tmp)/'Check.java'
    path.write_text(test)
    visual=Path(tmp)/'V4VisualState.java'
    visual.write_text((source/'abyss/V4VisualState.java').read_text().replace('package com.shatteredpixel.shatteredpixeldungeon.abyss;',''))
    subprocess.run(['javac','-d',tmp,str(path),str(visual)],check=True)
    subprocess.run(['java','-ea','-cp',tmp,'Check'],check=True)
assert 'sprite.forItemSlot();' in (source/'ui/ItemSlot.java').read_text()
