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
        if(depth==6)return t==Terrain.WALL_DECO;
        if(depth<=15)return t==Terrain.WALL_DECO || t==Terrain.WATER;
        if(depth<=20)return t==Terrain.REGION_DECO||t==Terrain.REGION_DECO_ALT;
        return t==Terrain.WATER || t==Terrain.WALL_DECO;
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
            // A change in distance order does not restart a visible light.
            for(Source s:sources){
                boolean keep=false;
                for(int i=0;i<near.length;i++)if(near[i]>=0 && near[i]==s.cell){
                    keep=true;near[i]=-1;break;
                }
                if(!keep)s.cell=-1;
            }
            int next=0;
            for(Source s:sources)if(s.cell<0){
                while(next<near.length && near[next]<0)next++;
                if(next<near.length){s.cell=near[next++];s.age=0;}
            }
        }
        for(Source s:sources){
            s.visible=seen(s.cell);
            if(!s.visible){s.age=0;continue;}
            s.age=Math.min(1,s.age+dt);
            float fade=AmbientRules.fade(s.age);
            int w=level.width();
            float x=(s.cell%w+.5f)*DungeonTilemap.SIZE;
            float y=(s.cell/w+.5f)*DungeonTilemap.SIZE;
            boolean primary=eligible(s.cell),wet=level.map[s.cell]==Terrain.WATER;
            float k=AmbientRules.intensity(s.cell,elapsed,primary);
            float radius=AmbientRules.radius(depth,primary);
            s.halo.radius(radius+(k-(primary?.13f:.052f))*2);
            s.halo.point(x,y+(primary&&!wet?1:0));
            s.halo.alpha(k*fade);
            for(int i=0;i<s.motes.length;i++){
                float phase=(AmbientRules.phase(s.cell,i+1)+elapsed*AmbientRules.speed(depth,wet))%1f;
                float drift=(float)Math.sin(phase*Math.PI*2+AmbientRules.phase(s.cell,i+2)*6.28)*(wet?3.5f:1.75f);
                ColorBlock b=s.motes[i];
                b.scale.set(wet?2.4f:1f,wet?.52f:1f);
                b.x=x+drift;b.y=y+AmbientRules.travel(depth,wet,phase);
                b.alpha(AmbientRules.moteAlpha(phase,primary)*fade);
            }
        }
        super.update();
    }
    private static final class Source extends Group {
        int cell=-1;
        float age;
        final Halo halo;
        final ColorBlock[] motes=new ColorBlock[AmbientRules.MOTES_PER_SOURCE];
        Source(int color,int moteColor){
            visible=false;halo=new Halo(10,color,.13f);add(halo);
            for(int i=0;i<motes.length;i++){float size=AmbientRules.MOTE_SIZE;motes[i]=new ColorBlock(size,size,0xff000000|moteColor);add(motes[i]);}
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
