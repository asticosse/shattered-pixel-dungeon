/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ActorArt;
import com.watabou.noosa.TextureFilm;

/** Actual HD character sprites; native engine movement, attack and death callbacks. */
public class AbyssInvaderSprite extends MobSprite {
    protected AbyssInvaderSprite(int row){
        this(ActorArt.ATLAS,row);
    }
    protected AbyssInvaderSprite(String atlas,int row){
        texture(atlas);
        TextureFilm film=new TextureFilm(texture,ActorArt.SIZE,ActorArt.SIZE);
        scale.set(1f/3f);
        int f=ActorArt.frame(row,0);
        idle=new Animation(2,true).frames(film,f,f+1,f);
        run=new Animation(10,true).frames(film,f+2,f+3);
        attack=new Animation(15,false).frames(film,f+4,f+5,f);
        operate=attack.clone();
        zap=attack.clone();
        die=new Animation(8,false).frames(film,f+6,f+7);
        play(idle);
    }
    public static class Basic extends AbyssInvaderSprite {public Basic(){super(0);}}
    public static class Swift extends AbyssInvaderSprite {public Swift(){super(1);}}
    public static class Guard extends AbyssInvaderSprite {public Guard(){super(2);}}
    public static class Saboteur extends AbyssInvaderSprite {public Saboteur(){super(3);}}
    public static class Charger extends AbyssInvaderSprite {public Charger(){super(4);}}
    public static class Protector extends AbyssInvaderSprite {public Protector(){super(5);}}
    public static class Champion extends AbyssInvaderSprite {public Champion(){super(6);}}
    public static class ChestChampion extends AbyssInvaderSprite {public ChestChampion(){super(ActorArt.CHEST_CHAMPION_ATLAS,0);}}
}
