/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.abyss.Laboratory;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RankingsScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;

import java.io.IOException;

public class WndGame extends Window {

	private static final int WIDTH		= 120;
	private static final int BTN_HEIGHT	= 20;
	private static final int GAP		= 2;
	
	private int pos;
	
	public WndGame() {
		
		super();

		//settings
		RedButton curBtn;
		addButton( curBtn = new RedButton( Messages.get(this, "settings") ) {
			@Override
			protected void onClick() {
				hide();
				GameScene.show(new WndSettings());
			}
		});
		curBtn.icon(Icons.get(Icons.PREFS));

        if (Laboratory.enabled() && Dungeon.hero != null && Dungeon.level != null
                && !Dungeon.daily && !Dungeon.dailyReplay) {
            // Reuse the settings row so the pause menu still fits small displays.
            curBtn.icon(null);
            curBtn.setRect(0, 0, (WIDTH-GAP)/2, BTN_HEIGHT);
            RedButton lab = new RedButton(Laboratory.active() ? "Labo" : "Rapport") {
                @Override protected void onClick() {
                    hide();
                    if (Laboratory.active()) Laboratory.controls();
                    else Laboratory.diagnostics();
                }
            };
            add(lab);
            lab.setRect(curBtn.right()+GAP, 0, (WIDTH-GAP)/2, BTN_HEIGHT);
        }

		// Challenges window
		if (Dungeon.challenges > 0) {
			addButton( curBtn = new RedButton( Messages.get(this, "challenges") ) {
				@Override
				protected void onClick() {
					hide();
					GameScene.show( new WndChallenges( Dungeon.challenges, false ) );
				}
			} );
			curBtn.icon(Icons.get(Icons.CHALLENGE_COLOR));
		}

		// Restart
		if (!Laboratory.active() && (Dungeon.hero == null || !Dungeon.hero.isAlive())) {

			addButton( curBtn = new RedButton( Messages.get(this, "start") ) {
				@Override
				protected void onClick() {
					GamesInProgress.selectedClass = Dungeon.hero.heroClass;
					GamesInProgress.curSlot = GamesInProgress.firstEmpty();
					ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
				}
			} );
			curBtn.icon(Icons.get(Icons.ENTER));
			curBtn.textColor(Window.TITLE_COLOR);
			
			addButton( curBtn = new RedButton( Messages.get(this, "rankings") ) {
				@Override
				protected void onClick() {
					InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
					Game.switchScene( RankingsScene.class );
				}
			} );
			curBtn.icon(Icons.get(Icons.RANKINGS));
		}

        if(Dungeon.hero!=null&&Dungeon.hero.isAlive()&&Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel&&!Dungeon.daily&&!Dungeon.dailyReplay){
            addButton(new RedButton("Accès à la salle (test)"){
                @Override protected void onClick(){
                    hide();
                    if(!com.shatteredpixel.shatteredpixeldungeon.abyss.encounters.EncounterTestAccess.enter())
                        com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w("Accès technique indisponible.");
                }
            });
        }

        if(Dungeon.hero!=null&&Dungeon.hero.isAlive()&&com.shatteredpixel.shatteredpixeldungeon.abyss.events.TreasureMarker.active()!=null){
            addButton(new RedButton("Indice du trésor"){
                @Override protected void onClick(){hide();com.shatteredpixel.shatteredpixeldungeon.abyss.events.TreasureMarker.showHint();}
            });
        }

        if(Dungeon.hero!=null&&Dungeon.hero.isAlive()&&!Dungeon.daily&&!Dungeon.dailyReplay){
            addButton(new RedButton("Événements (test)"){
                @Override protected void onClick(){hide();com.shatteredpixel.shatteredpixeldungeon.abyss.events.RareEvents.testMenu();}
            });
        }

        if(Dungeon.hero!=null&&Dungeon.hero.isAlive()&&!Dungeon.daily&&!Dungeon.dailyReplay){
            addButton(new RedButton("Obtenir 5 lvl (test)"){
                @Override protected void onClick(){
                    hide();
                    if(!Dungeon.hero.ready||!Dungeon.hero.isAlive())return;
                    int before=Dungeon.hero.lvl;
                    for(int i=0;i<5&&Dungeon.hero.lvl<com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero.MAX_LEVEL;i++){
                        Dungeon.hero.earnExp(Dungeon.hero.maxExp()-Dungeon.hero.exp,com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience.class);
                    }
                    com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i("Test : +%d niveaux.",Dungeon.hero.lvl-before);
                }
            });
        }

        if(Dungeon.hero!=null&&Dungeon.hero.isAlive()&&!Dungeon.daily&&!Dungeon.dailyReplay){
            addButton(new RedButton("Pactes des Abysses"){
                @Override protected void onClick(){hide();WndAbyssPacts.open();}
            });
        }

		// Main menu
		addButton(curBtn = new RedButton(Laboratory.active() ? "Quitter le laboratoire" : Messages.get(this, "menu")) {
			@Override
			protected void onClick() {
                if (Laboratory.active()) { Game.instance.finish(); return; }
				try {
					Dungeon.saveAll();
				} catch (IOException e) {
					ShatteredPixelDungeon.reportException(e);
				}
				Game.switchScene(TitleScene.class);
			}
		});
		curBtn.icon(Icons.get(Icons.DISPLAY));
		if (SPDSettings.intro()) curBtn.enable(false);

		resize( WIDTH, pos );
	}
	
	private void addButton( RedButton btn ) {
		add( btn );
		btn.setRect( 0, pos > 0 ? pos += GAP : 0, WIDTH, BTN_HEIGHT );
		pos += BTN_HEIGHT;
	}

	private void addButtons( RedButton btn1, RedButton btn2 ) {
		add( btn1 );
		btn1.setRect( 0, pos > 0 ? pos += GAP : 0, (WIDTH - GAP) / 2, BTN_HEIGHT );
		add( btn2 );
		btn2.setRect( btn1.right() + GAP, btn1.top(), WIDTH - btn1.right() - GAP, BTN_HEIGHT );
		pos += BTN_HEIGHT;
	}
}
