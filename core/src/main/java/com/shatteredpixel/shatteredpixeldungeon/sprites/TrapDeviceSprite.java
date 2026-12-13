/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.TowerArt;
import com.watabou.noosa.TextureFilm;
public class TrapDeviceSprite extends MobSprite {
    protected TrapDeviceSprite(int kind){
        texture(TowerArt.ATLAS);
        TextureFilm film=new TextureFilm(texture,TowerArt.FRAME,TowerArt.FRAME);
        scale.set(1f/3f);
        idle=new Animation(1,true).frames(film,TowerArt.frame(TowerArt.terrain(kind,1)));
        run=idle.clone();attack=idle.clone();operate=idle.clone();zap=idle.clone();die=new Animation(1,false).frames(film,TowerArt.frame(TowerArt.terrain(kind,1)));
        play(idle);
    }
    @Override public void turnTo(int from,int to){}
    public static class Perforating extends TrapDeviceSprite{public Perforating(){super(0);}}
    public static class Frost extends TrapDeviceSprite{public Frost(){super(1);}}
    public static class Electric extends TrapDeviceSprite{public Electric(){super(2);}}
}
