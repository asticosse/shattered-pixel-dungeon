/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.EncounterAltar;
import com.watabou.noosa.TextureFilm;
/** Three authored objects with a persistent completed appearance. */
public class EncounterShrineSprite extends MobSprite {
 private final Animation[] states=new Animation[6];
 private int shown=-1;
 public EncounterShrineSprite(){
  texture("sprites/abyss_encounter_shrines.png");
  TextureFilm film=new TextureFilm(texture,48,48);
  scale.set(1f/3f);
  for(int i=0;i<6;i++)states[i]=new Animation(1,true).frames(film,i);
  idle=states[0];run=idle.clone();attack=idle.clone();operate=idle.clone();zap=idle.clone();die=new Animation(1,false).frames(film,3);play(idle);
 }
 private void refresh(Char actor){
  if(!(actor instanceof EncounterAltar))return;
  int pose=((EncounterAltar)actor).shrineFrame();
  if(pose!=shown){shown=pose;idle=states[pose];play(idle);}
 }
 @Override public void linkVisuals(Char actor){super.linkVisuals(actor);refresh(actor);}
 @Override public void update(){refresh(ch);super.update();}
 @Override public void turnTo(int from,int to){}
}
