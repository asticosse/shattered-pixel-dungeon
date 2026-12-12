/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.PactRules;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
public final class WndAbyssPacts {
    private WndAbyssPacts(){}
    public static void open(){
        Hero h=Dungeon.hero;if(h==null||!h.isAlive()||Dungeon.daily||Dungeon.dailyReplay)return;
        if(h.abyssPactUsed()){GameScene.show(new WndOptions("Pacte actif",h.abyssPactDescription()+"\nCe pacte ne peut plus être modifié.","Fermer"));return;}
        PactRules.Preference current=h.abyssPactPreference();
        String selected=current==PactRules.Preference.RANDOM?"Aléatoire":current==PactRules.Preference.REFUSE?"Refus":PactRules.description(PactRules.Kind.valueOf(current.name()));
        GameScene.show(new WndOptions("Pactes des Abysses","Environ 15 % des parties peuvent bénéficier d'une survie exceptionnelle après une mort au combat (ankhs prioritaires). Choisissez à l'avance votre réponse.\nActuel : "+selected,
            "Accepter un pacte aléatoire","Refuser tous les pactes","Sang : -25 % PV","Faiblesse : -25 % dégâts","Fardeau : -20 % vitesse","Horde : champion final","Fermer"){
            @Override protected void onSelect(int i){
                if(i>=0&&i<PactRules.Preference.values().length&&Dungeon.hero==h&&!h.abyssPactUsed()){
                    h.abyssChoosePact(PactRules.Preference.values()[i]);
                    try{Dungeon.saveAll();}catch(java.io.IOException e){com.watabou.noosa.Game.reportException(e);}
                }
            }
        });
    }
}
