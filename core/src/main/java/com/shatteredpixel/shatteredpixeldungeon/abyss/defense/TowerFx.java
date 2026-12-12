/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

/** Purely visual, short, non-blocking effects; no gameplay or RNG changes. */
public final class TowerFx {
    private TowerFx(){}
    private static boolean visible(Level l,int cell){return l!=null&&l.insideMap(cell)&&l.heroFOV!=null&&l.heroFOV[cell];}
    public static void shot(int from,int to,boolean electric){
        Level level=Dungeon.level;
        if(!visible(level,from)||!visible(level,to))return;
        Game.runOnRenderThread(new Callback(){@Override public void call(){
            if(Dungeon.level!=level||!visible(level,from)||!visible(level,to))return;
            PointF a=DungeonTilemap.tileCenterToWorld(from),b=DungeonTilemap.tileCenterToWorld(to);
            a.y-=3;b.y-=3;
            if(electric){
                float dx=b.x-a.x,dy=b.y-a.y,len=(float)Math.hypot(dx,dy);
                if(len<.1f)return;
                float px=-dy/len*2.2f,py=dx/len*2.2f;
                PointF p=new PointF(a.x+dx*.33f+px,a.y+dy*.33f+py);
                PointF q=new PointF(a.x+dx*.67f-px,a.y+dy*.67f-py);
                segment(a,p,0xffb49cf4,0xffebe1ff,.23f);
                segment(p,q,0xffb49cf4,0xffebe1ff,.23f);
                segment(q,b,0xffb49cf4,0xffebe1ff,.23f);
            }else segment(a,b,0xffbd925e,0xfff0d8ad,.16f);
        }});
    }
    private static void segment(PointF a,PointF b,int glow,int core,float duration){
        GameScene.effect(new Streak(a,b,2.6f,glow,.26f,duration));
        GameScene.effect(new Streak(a,b,.8f,core,.95f,duration));
    }
    private static final class Streak extends ColorBlock{
        private final float duration,startAlpha;private float left;
        Streak(PointF a,PointF b,float thickness,int color,float opacity,float duration){
            super(Math.max(.1f,(float)Math.hypot(b.x-a.x,b.y-a.y)),thickness,color);
            this.duration=duration;left=duration;startAlpha=opacity;
            origin.set(0,.5f);x=a.x;y=a.y-.5f;
            angle=(float)Math.toDegrees(Math.atan2(b.y-a.y,b.x-a.x));alpha(opacity);
        }
        @Override public void update(){
            super.update();left-=Game.elapsed;
            if(left<=0){killAndErase();destroy();return;}alpha(startAlpha*left/duration);
        }
    }
    public static void frost(int cell){
        Level level=Dungeon.level;if(!visible(level,cell))return;
        Game.runOnRenderThread(new Callback(){@Override public void call(){
            if(Dungeon.level!=level||!visible(level,cell))return;
            GameScene.effect(new Ring(DungeonTilemap.tileCenterToWorld(cell)));
        }});
    }
    private static final class Ring extends Image{
        final PointF center;float left=.35f;
        Ring(PointF center){super(TowerArt.ATLAS,6*TowerArt.FRAME,0,TowerArt.FRAME,TowerArt.FRAME);this.center=center;position(.18f);}
        private void position(float s){scale.set(s);x=center.x-24*s;y=center.y-24*s;}
        @Override public void update(){
            super.update();left-=Game.elapsed;
            if(left<=0){killAndErase();destroy();return;}
            float t=1-left/.35f;position(.18f+.36f*t);alpha(.8f*(1-t));
        }
    }
}
