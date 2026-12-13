/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.items.remains;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.TrapItem;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.TrapRules;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public final class BrokenMechanism extends RemainsItem {
    {image=ItemSpriteSheet.ABYSS_REMAINS;}
    @Override protected void doEffect(Hero hero){TrapItem item=new TrapItem(0,TrapRules.hp(0)/2);item.identify();if(!item.collect())Dungeon.level.drop(item,hero.pos);}
}
