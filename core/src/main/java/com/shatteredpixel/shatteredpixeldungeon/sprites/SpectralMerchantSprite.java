/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class SpectralMerchantSprite extends MobSprite {
 public SpectralMerchantSprite(){
  texture("sprites/abyss_spectral_merchant.png");
  TextureFilm film=new TextureFilm(texture,48,48);scale.set(1f/3f);
  idle=new Animation(2,true).frames(film,0,0,0,1);run=idle.clone();attack=idle.clone();operate=idle.clone();zap=idle.clone();
  die=new Animation(1,false).frames(film,0);play(idle);
 }
 @Override public void turnTo(int from,int to){}
}
