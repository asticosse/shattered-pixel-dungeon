/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.EncounterRune;
import com.watabou.noosa.TextureFilm;
public class EncounterRuneSprite extends MobSprite {
 private final Animation[] states=new Animation[12];
 private int shown=-1;
 public EncounterRuneSprite(){
  texture("sprites/abyss_encounter_runes.png");TextureFilm film=new TextureFilm(texture,48,48);scale.set(1f/3f);
  for(int i=0;i<12;i++)states[i]=new Animation(1,true).frames(film,i);
  idle=states[0];run=idle.clone();attack=idle.clone();operate=idle.clone();zap=idle.clone();die=new Animation(1,false).frames(film,0);play(idle);
 }
 private void refresh(Char actor){
  if(actor instanceof EncounterRune){int pose=((EncounterRune)actor).frame();if(pose!=shown){shown=pose;idle=states[pose];play(idle);}}
 }
 @Override public void linkVisuals(Char actor){super.linkVisuals(actor);refresh(actor);}
 @Override public void update(){refresh(ch);super.update();}
 @Override public void turnTo(int from,int to){}
}
