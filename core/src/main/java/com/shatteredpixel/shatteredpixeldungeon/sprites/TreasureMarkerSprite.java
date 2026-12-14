/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.abyss.events.TreasureMarker;
import com.watabou.noosa.TextureFilm;
public class TreasureMarkerSprite extends MobSprite {
 private final Animation[] states=new Animation[3];
 public TreasureMarkerSprite(){
  texture("sprites/abyss_treasure_markers.png");TextureFilm film=new TextureFilm(texture,48,48);scale.set(1f/3f);
  for(int i=0;i<3;i++)states[i]=new Animation(1,true).frames(film,i);
  idle=states[0];run=idle.clone();attack=idle.clone();operate=idle.clone();zap=idle.clone();die=new Animation(1,false).frames(film,0);play(idle);
 }
 @Override public void linkVisuals(Char actor){super.linkVisuals(actor);if(actor instanceof TreasureMarker){idle=states[((TreasureMarker)actor).frame()];play(idle);}}
 @Override public void turnTo(int from,int to){}
}
