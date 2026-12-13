/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.art;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;

/** Decorative additive halos and drifting motes, above walls but below fog. Fixed render budget. */
public final class AmbientDecor extends Group {
    private final Level level;
    private final int depth;
    private final Source[] sources=new Source[AmbientRules.MAX_SOURCES];
    private float elapsed, refresh;
    public AmbientDecor(Level level,int depth){
        this.level=level;this.depth=depth;
        int color=AmbientRules.lightColor(depth);
        for(int i=0;i<sources.length;i++){sources[i]=new Source(color,AmbientRules.moteColor(depth));add(sources[i]);}
    }
    private boolean eligible(int cell){
        if(!level.insideMap(cell))return false;
        int t=level.map[cell];
        if(depth<=5)return t==Terrain.WATER;
        if(depth<=15)return t==Terrain.WALL_DECO;
        if(depth<=20)return t==Terrain.REGION_DECO||t==Terrain.REGION_DECO_ALT;
        return t==Terrain.WATER;
    }
    private boolean floor(int cell){
        if(!level.insideMap(cell))return false;
        int t=level.map[cell];
        return t==Terrain.EMPTY||t==Terrain.EMPTY_DECO||t==Terrain.EMPTY_SP||t==Terrain.GRASS||t==Terrain.EMBERS;
    }
    private boolean seen(int cell){return cell>=0&&level.heroFOV!=null&&cell<level.heroFOV.length&&level.heroFOV[cell]&&(eligible(cell)||floor(cell));}
    @Override public synchronized void update(){
        if(Dungeon.level!=level||Dungeon.hero==null||level.heroFOV==null){for(Source s:sources)s.visible=false;return;}
        float dt=Emitter.freezeEmitters?0:Math.min(.1f,Math.max(0,Game.elapsed));
        elapsed=(elapsed+dt)%3600f;
        refresh-=dt;
        if(refresh<=0){
            refresh=.25f;
            int[] near=AmbientRules.select(level.width(),Dungeon.hero.pos,level.heroFOV,this::eligible,this::floor);
            for(int i=0;i<sources.length;i++)sources[i].cell=i<near.length?near[i]:-1;
        }
        for(Source s:sources){
            s.visible=seen(s.cell);
            if(!s.visible)continue;
            PointF p=DungeonTilemap.tileCenterToWorld(s.cell);
            boolean primary=eligible(s.cell);
            float k=AmbientRules.intensity(s.cell,elapsed,primary);
            float radius=AmbientRules.radius(depth,primary);
            s.halo.radius(radius+(k-(primary?.73f:.40f))*8);
            s.halo.point(p.x,p.y+(primary&&depth>=6&&depth<=15?1:0));
            s.halo.alpha(k);
            for(int i=0;i<s.motes.length;i++){
                float phase=(AmbientRules.phase(s.cell,i+1)+elapsed*(.19f+i*.045f))%1f;
                float drift=(float)Math.sin(phase*Math.PI*2+AmbientRules.phase(s.cell,i+2)*6.28)*5;
                ColorBlock b=s.motes[i];b.x=p.x+drift+(i-2)*1.8f;b.y=p.y+5-phase*16;
                b.alpha((float)Math.sin(phase*Math.PI)*(primary?1f:.82f));
            }
        }
        super.update();
    }
    private static final class Source extends Group {
        int cell=-1;
        final Halo halo;
        final ColorBlock[] motes=new ColorBlock[AmbientRules.MOTES_PER_SOURCE];
        Source(int color,int moteColor){
            visible=false;halo=new Halo(23,color,.73f);add(halo);
            for(int i=0;i<motes.length;i++){float size=i==1?2.2f:i==3?1.8f:1.4f;motes[i]=new ColorBlock(size,size,0xff000000|moteColor);add(motes[i]);}
        }
        @Override public synchronized void draw(){
            // Light adds to scene instead of washing it out with a translucent color.
            Blending.setLightMode();
            try{if(halo.isVisible())halo.draw();}
            finally{Blending.setNormalMode();}
            for(ColorBlock b:motes)if(b.isVisible())b.draw();
        }
    }
}
