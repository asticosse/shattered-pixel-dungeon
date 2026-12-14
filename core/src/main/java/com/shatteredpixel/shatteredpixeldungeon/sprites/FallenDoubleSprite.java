/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.abyss.art.HeroMotionRules;
import com.shatteredpixel.shatteredpixeldungeon.abyss.art.AmbientRules;
import com.watabou.noosa.TextureFilm;
/** A mob sprite using the hero atlas without linking to or following the real hero. */
public class FallenDoubleSprite extends MobSprite {
 public FallenDoubleSprite(HeroClass appearance,int tier){
  texture(appearance.spritesheet());
  TextureFilm tiers=new TextureFilm(texture,texture.width,15);
  TextureFilm film=new TextureFilm(tiers,Math.max(0,Math.min(texture.height/15-1,tier)),12,15);
  scale.set(AmbientRules.HERO_SCALE);
  idle=new Animation(1,true).frames(film,0,1,0,0);
  run=new Animation(HeroMotionRules.RUN_FRAMERATE,true).frames(film,2,3,4,5,6,7);
  attack=new Animation(15,false).frames(film,13,14,15,0);
  operate=attack.clone();zap=attack.clone();
  die=new Animation(20,false).frames(film,8,9,10,11,12,11);
  play(idle);
 }
}
