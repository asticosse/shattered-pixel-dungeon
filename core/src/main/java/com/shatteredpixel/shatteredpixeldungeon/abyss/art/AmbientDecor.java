/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.art;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;

/** Decorative halos and drifting motes beneath actors and fog. Fixed render budget. */
public final class AmbientDecor extends Group {
    private final Level level;
    private final int depth;
    private final Source[] sources=new Source[AmbientRules.MAX_SOURCES];
    private float elapsed, refresh;
    public AmbientDecor(Level level,int depth){
        this.level=level;this.depth=depth;
        int color=AmbientRules.lightColor(depth);
        for(int i=0;i<sources.length;i++){sources[i]=new Source(color);add(sources[i]);}
    }
    private boolean eligible(int cell){
        if(!level.insideMap(cell))return false;
        int t=level.map[cell];
        if(depth<=5)return t==Terrain.WATER;
        if(depth<=15)return t==Terrain.WALL_DECO;
        if(depth<=20)return t==Terrain.REGION_DECO||t==Terrain.REGION_DECO_ALT;
        return t==Terrain.WATER;
    }
    private boolean seen(int cell){return cell>=0&&level.heroFOV!=null&&cell<level.heroFOV.length&&level.heroFOV[cell]&&eligible(cell);}
    @Override public synchronized void update(){
        if(Dungeon.level!=level||Dungeon.hero==null||level.heroFOV==null){for(Source s:sources)s.visible=false;return;}
        float dt=Emitter.freezeEmitters?0:Math.min(.1f,Math.max(0,Game.elapsed));
        elapsed=(elapsed+dt)%3600f;
        refresh-=dt;
        if(refresh<=0){
            refresh=.25f;
            int[] near=AmbientRules.nearest(level.width(),Dungeon.hero.pos,level.heroFOV,this::eligible,sources.length);
            for(int i=0;i<sources.length;i++)sources[i].cell=i<near.length?near[i]:-1;
        }
        for(Source s:sources){
            s.visible=seen(s.cell);
            if(!s.visible)continue;
            PointF p=DungeonTilemap.tileCenterToWorld(s.cell);
            float k=AmbientRules.flicker(s.cell,elapsed);
            float radius=depth<=5?10:14;
            s.halo.radius(radius+(k-.255f)*14);
            s.halo.point(p.x,p.y+(depth>=6&&depth<=15?1:0));
            s.halo.alpha(depth<=5?k*.35f:k);
            for(int i=0;i<s.motes.length;i++){
                float phase=(AmbientRules.phase(s.cell,i+1)+elapsed*(.19f+i*.045f))%1f;
                float drift=(float)Math.sin(phase*Math.PI*2+AmbientRules.phase(s.cell,i+2)*6.28)*3;
                ColorBlock b=s.motes[i];b.x=p.x+drift+(i-1)*1.5f;b.y=p.y+4-phase*11;
                b.alpha((float)Math.sin(phase*Math.PI)*(.38f+i*.08f));
            }
        }
        super.update();
    }
    private static final class Source extends Group {
        int cell=-1;
        final Halo halo;
        final ColorBlock[] motes=new ColorBlock[3];
        Source(int color){
            visible=false;halo=new Halo(12,color,.2f);add(halo);
            for(int i=0;i<motes.length;i++){motes[i]=new ColorBlock(i==1?1.1f:.7f,i==1?1.1f:.7f,0xff000000|color);add(motes[i]);}
        }
    }
}
