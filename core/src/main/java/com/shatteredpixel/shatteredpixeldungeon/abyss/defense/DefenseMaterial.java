/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;
public class DefenseMaterial extends Item {
    { image=ItemSpriteSheet.SEAL_SHARD; }
    private int originDepth;
    public DefenseMaterial() {}
    public DefenseMaterial(int amount) { quantity(amount); originDepth=Dungeon.depth; }
    @Override public String name() { return "Matériaux de défense"; }
    @Override public String desc() { return "Réserve de construction de cet étage, sans place dans le sac."; }
    @Override public boolean isIdentified() { return true; }
    @Override public boolean isUpgradable() { return false; }
    @Override public ArrayList<String> actions(Hero hero) { return new ArrayList<>(); }
    @Override public void storeInBundle(com.watabou.utils.Bundle b) {
        super.storeInBundle(b); b.put("abyss_material_depth",originDepth);
    }
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b) {
        super.restoreFromBundle(b); originDepth=b.getInt("abyss_material_depth");
    }
    @Override public boolean doPickUp(Hero hero,int pos) {
        if(originDepth>0 && originDepth!=Dungeon.depth) {
            GLog.w("Matériaux d'un autre étage : inutilisables pour ce relais.");
            hero.spendAndNext(pickupDelay()); return true;
        }
        for(Mob mob:Dungeon.level.mobs) if(mob instanceof RelayLever) {
            boolean fresh=((RelayLever)mob).collectMaterial(quantity());
            GLog.i(fresh?"Matériaux ajoutés à la réserve du relais.":"Matériaux déjà enregistrés.");
            hero.spendAndNext(pickupDelay()); return true;
        }
        return false;
    }
}
