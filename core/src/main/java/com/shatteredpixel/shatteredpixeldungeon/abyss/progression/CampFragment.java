/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.progression;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.io.IOException;
import java.util.ArrayList;
public class CampFragment extends Item {
    { image=ItemSpriteSheet.ENERGY; }
    @Override public String name() { return "Fragment du camp"; }
    @Override public String desc() { return "Ressource permanente, transférée directement au camp."; }
    @Override public boolean isIdentified() { return true; }
    @Override public boolean isUpgradable() { return false; }
    @Override public ArrayList<String> actions(Hero hero) { return new ArrayList<>(); }
    @Override public boolean doPickUp(Hero hero,int pos) {
        if(Dungeon.daily || Dungeon.dailyReplay || Dungeon.branch!=0 || hero.abyssRunId.isEmpty()) return false;
        try {
            boolean fresh=CampProfile.claim(hero.abyssRunId,Dungeon.depth);
            GLog.i(fresh?"Fragment envoyé au camp (+1).":"Fragment déjà enregistré.");
            hero.spendAndNext(pickupDelay()); return true;
        } catch(IOException ex) { GLog.w("Camp inaccessible : fragment non consommé."); return false; }
    }
}
