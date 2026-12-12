/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Actual world sprites on ordinary floor, below characters and fog. No statue art. */
public final class TowerSpriteLayer extends Group {
    private static final class Tower extends Image {
        final int terrain;
        Tower(int terrain){
            super(TowerArt.ATLAS,TowerArt.frame(terrain)*TowerArt.FRAME,0,TowerArt.FRAME,TowerArt.FRAME);
            this.terrain=terrain;
            scale.set(1f/3f);
        }
    }
    private final Map<Integer,Tower> sprites=new HashMap<>();
    @Override public void update(){
        super.update();
        if(Dungeon.level==null||Dungeon.level.abyssRelay==null)return;
        int[] map=Dungeon.level.map;
        Iterator<Map.Entry<Integer,Tower>> it=sprites.entrySet().iterator();
        while(it.hasNext()){
            Map.Entry<Integer,Tower> e=it.next();
            if(e.getKey()>=map.length||map[e.getKey()]!=e.getValue().terrain){
                e.getValue().killAndErase();e.getValue().destroy();it.remove();
            }
        }
        for(int cell=0;cell<map.length;cell++){
            if(!TowerArt.isTower(map[cell])||sprites.containsKey(cell))continue;
            Tower tower=new Tower(map[cell]);PointF p=DungeonTilemap.tileToWorld(cell);
            tower.x=p.x;tower.y=p.y;add(tower);sprites.put(cell,tower);
        }
    }
}
