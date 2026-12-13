/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
public final class TrapItem extends Item {
    public static final String PLACE="PLACE_TRAP";
    private int kind=0,integrity=TrapRules.hp(0);
    private boolean recovered;
    TrapItem markRecovered(){recovered=true;return this;}
    { image=ItemSpriteSheet.SEAL_SHARD;defaultAction=PLACE;stackable=false; }
    public TrapItem(){}
    public TrapItem(int kind,int integrity){this.kind=kind;this.integrity=TrapRules.durability(kind,integrity);}
    public static TrapItem randomDevice(){int k=com.watabou.utils.Random.Int(TrapRules.COUNT);return new TrapItem(k,TrapRules.hp(k));}
    @Override public boolean isIdentified(){return levelKnown||(Dungeon.hero!=null&&(Dungeon.hero.abyssKnownTraps&(1<<kind))!=0);}
    @Override public Item identify(boolean byHero){
        levelKnown=true;cursedKnown=true;
        if(Dungeon.hero!=null)Dungeon.hero.abyssKnownTraps|=1<<kind;
        updateQuickslot();return this;
    }
    @Override public int image(){
        return isIdentified()?ItemSpriteSheet.ABYSS_TRAP_IDENTIFIED+kind
            :ItemSpriteSheet.ABYSS_TRAP_UNKNOWN+TrapRules.appearanceIndex(kind,Dungeon.hero==null?null:Dungeon.hero.abyssRunId);
    }
    @Override public String name(){return isIdentified()?TrapRules.name(kind):TrapRules.unknown(kind,Dungeon.hero==null?null:Dungeon.hero.abyssRunId);}
    @Override public String desc(){if(!isIdentified())return "Mécanisme inconnu. Sa fonction et son intégrité seront révélées lors de son identification ou de sa pose.";
        return (kind==0?"Tire sur une cible proche.":kind==1?"Ralentit et blesse légèrement une cible.":"Frappe jusqu’à deux cibles proches.")+" Intégrité : "+integrity+"/"+TrapRules.hp(kind)+". Chaque déclenchement consomme un PV. Seul l’Artificier peut le récupérer après déploiement.";}
    @Override public boolean isUpgradable(){return false;}
    @Override public ArrayList<String> actions(Hero hero){ArrayList<String> a=super.actions(hero);a.add(0,PLACE);return a;}
    @Override public String actionName(String action,Hero hero){return PLACE.equals(action)?TrapRules.deploymentLabel(recovered):AC_DROP.equals(action)?"Déposer au sol":super.actionName(action,hero);}
    private boolean valid(Hero hero,int cell){
        Level l=Dungeon.level;
        if(l==null||hero!=Dungeon.hero||!hero.isAlive()||!hero.ready||!hero.belongings.backpack.contains(this)||integrity<=0||!l.insideMap(cell)
            ||!l.adjacent(hero.pos,cell)||!l.heroFOV[cell]||!l.passable[cell]||l.solid[cell]||l.pit[cell]||l.avoid[cell]
            ||l.traps.get(cell)!=null||l.plants.get(cell)!=null||l.heaps.get(cell)!=null||Actor.findChar(cell)!=null||RelayLever.reservedArenaCell(cell))return false;
        int terrain=l.map[cell];if(terrain!=Terrain.EMPTY&&terrain!=Terrain.EMPTY_SP&&terrain!=Terrain.EMPTY_DECO)return false;
        int count=0;for(Mob m:l.mobs)if(m instanceof TrapDevice)count++;
        return count<ArtificerTraits.capacity();
    }
    @Override public void execute(final Hero hero,String action){
        if(!PLACE.equals(action)){super.execute(hero,action);return;}
        if(!hero.belongings.backpack.contains(this))return;
        GameScene.selectCell(new CellSelector.Listener(){
            @Override public String prompt(){return "Choisissez une case libre adjacente ("+ArtificerTraits.capacity()+" pièges maximum par étage).";}
            @Override public void onSelect(Integer cell){
                if(cell==null)return;
                if(!valid(hero,cell)){GLog.w("Placement du mécanisme impossible.");return;}
                TrapDevice device=new TrapDevice();device.configure(kind,integrity);device.pos=cell;
                identify();
                if(detach(hero.belongings.backpack)==null)return;
                GameScene.add(device,1f);
                GLog.i("Mécanisme identifié : "+TrapRules.name(kind)+".");
                hero.spendAndNext(ArtificerTraits.placement());
            }
        });
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("trap_kind",kind);b.put("trap_integrity",integrity);b.put("trap_recovered",recovered);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=Math.max(0,Math.min(TrapRules.COUNT-1,b.getInt("trap_kind")));integrity=TrapRules.durability(kind,b.getInt("trap_integrity"));recovered=b.getBoolean("trap_recovered");}
}
