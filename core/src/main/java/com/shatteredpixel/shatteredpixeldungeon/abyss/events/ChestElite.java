/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AbyssInvaderSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** Ordinary independent mob, not a wave participant. Reward is stored with the actor. */
public class ChestElite extends Mob {
    private int depth=2;
    private Item equipment;
    private boolean paid;
    {
        spriteClass=AbyssInvaderSprite.ChestChampion.class;
        EXP=0;maxLvl=0;state=HUNTING;alignment=Alignment.ENEMY;
        HP=HT=ChestEventRules.eliteHealth(depth);
    }
    public void configure(int d,Item reward){
        depth=Math.max(2,Math.min(24,d));equipment=reward;paid=false;
        HP=HT=ChestEventRules.eliteHealth(depth);defenseSkill=3+depth/2;
    }
    public Item reward(){return equipment;}
    @Override public String name(){return "Champion du coffre";}
    @Override public String description(){return "Un gardien de trésor indépendant de l’arène. Sa défaite laisse un équipement et une potion de soin. Vous pouvez fuir.";}
    @Override public int attackSkill(Char target){return 8+depth;}
    @Override public int damageRoll(){return Random.NormalIntRange(ChestEventRules.eliteDamageMin(depth),ChestEventRules.eliteDamageMax(depth));}
    @Override public int drRoll(){return Random.NormalIntRange(0,1+depth/4);}
    @Override public float spawningWeight(){return 0;}
    @Override public void rollToDropLoot(){
        if(paid)return;
        paid=true;
        if(equipment!=null){Dungeon.level.drop(equipment,pos).sprite.drop();equipment=null;}
        Dungeon.level.drop(new PotionOfHealing(),pos).sprite.drop();
    }
    @Override public void storeInBundle(Bundle b){
        super.storeInBundle(b);b.put("chest_depth",depth);b.put("chest_paid",paid);
        if(equipment!=null)b.put("chest_equipment",equipment);
    }
    @Override public void restoreFromBundle(Bundle b){
        super.restoreFromBundle(b);depth=Math.max(2,Math.min(24,b.getInt("chest_depth")));
        defenseSkill=3+depth/2;paid=b.getBoolean("chest_paid");
        equipment=paid?null:(Item)b.get("chest_equipment");
    }
}
