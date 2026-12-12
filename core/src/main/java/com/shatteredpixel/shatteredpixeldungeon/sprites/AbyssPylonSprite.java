/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ActorArt;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.WaveState;
import com.watabou.noosa.TextureFilm;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

/** State-specific crystal sprite, not a reskinned sentry. */
public class AbyssPylonSprite extends MobSprite {
    private final Animation[] states=new Animation[3];
    private int shown=-1;
    public AbyssPylonSprite(){
        texture(ActorArt.ATLAS);
        TextureFilm film=new TextureFilm(texture,ActorArt.SIZE,ActorArt.SIZE);
        scale.set(1f/3f);
        for(int i=0;i<states.length;i++)states[i]=new Animation(1,true).frames(film,ActorArt.frame(ActorArt.PYLON,i));
        idle=states[0];run=idle.clone();attack=idle.clone();operate=idle.clone();zap=idle.clone();
        die=new Animation(1,false).frames(film,ActorArt.frame(ActorArt.PYLON,2));
        play(idle);
    }
    private void refresh(){
        WaveState s=Dungeon.level==null?null:Dungeon.level.abyssRelay;
        int pose=ActorArt.pylonPose(s==null?WaveState.MAX_HP:s.relayHp());
        if(shown!=pose){shown=pose;idle=states[pose];play(idle);}
    }
    @Override public void linkVisuals(Char ch){super.linkVisuals(ch);refresh();}
    @Override public void update(){refresh();super.update();}
    @Override public void turnTo(int from,int to){}
}
