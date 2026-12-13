/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.CampState;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.CampProfile;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import java.io.IOException;

public class WndAbyssCamp extends Window {
    private static final String[] NAMES={"Atelier","Sanctuaire","Intendance"};
    public WndAbyssCamp(){
        int width=PixelScene.landscape()?144:126;
        CampState camp;
        try{camp=CampProfile.load();}
        catch(IOException e){
            RenderedTextBlock error=PixelScene.renderTextBlock("Profil du camp inaccessible. Aucune donnée écrasée.",6);
            error.maxWidth(width);error.setPos(0,0);add(error);resize(width,(int)error.bottom()+2);return;
        }
        RenderedTextBlock heading=PixelScene.renderTextBlock("Camp des Abysses",9);
        heading.hardlight(TITLE_COLOR);heading.setPos(0,0);add(heading);
        RenderedTextBlock summary=PixelScene.renderTextBlock("Fragments disponibles : "+camp.balance()+"\nExplorez les étages ordinaires dès le 2e : ramassez les fragments trouvés au sol (1 max par étage et partie). Ils rejoignent le camp immédiatement, même si vous mourez. Bonus aux nouvelles parties.",6);
        summary.maxWidth(width);summary.setPos(0,heading.bottom()+3);add(summary);
        float y=summary.bottom()+5;
        for(CampState.Building building:CampState.Building.values()){
            final int level=camp.level(building),cost=camp.nextCost(building),i=building.ordinal();
            RenderedTextBlock text=PixelScene.renderTextBlock(NAMES[i]+" — "+level+"/2\n"+effect(building,level)+(cost>0?"\nSuivant : "+effect(building,level+1):""),6);
            text.maxWidth(width);text.setPos(0,y);add(text);
            RedButton btn=new RedButton(cost==0?"Niveau maximum":"Améliorer — "+cost+" fragments"){
                @Override protected void onClick(){
                    final WndAbyssCamp campWindow=WndAbyssCamp.this;
                    campWindow.parent.add(new WndOptions(NAMES[i],"Dépenser "+cost+" fragments ? "+effect(building,level+1),"Confirmer","Annuler"){
                        @Override protected void onSelect(int selected){
                            if(selected!=0)return;
                            try{
                                CampProfile.buy(building);
                                com.watabou.noosa.Group scene=campWindow.parent;
                                campWindow.hide();
                                if(scene!=null)scene.add(new WndAbyssCamp());
                            }catch(IOException e){
                                if(campWindow.parent!=null)campWindow.parent.add(new WndOptions("Camp","Échec de sauvegarde. Fermez puis rouvrez le camp pour vérifier.", "Fermer"));
                            }
                        }
                    });
                }
            };
            btn.setRect(0,text.bottom()+2,width,17);btn.enable(cost>0&&camp.balance()>=cost);add(btn);
            y=btn.bottom()+5;
        }
        RedButton close=new RedButton("Fermer"){@Override protected void onClick(){hide();}};
        close.setRect(0,y,width,17);add(close);resize(width,(int)close.bottom());
    }
    private static String effect(CampState.Building b,int level){
        switch(b){
            case WORKSHOP:return "+"+level+" piège(s) identifié(s) au départ (perforant, puis givre)";
            case SANCTUARY:return "+"+(2*level)+" PV maximum";
            default:return "+"+(40*level)+" pièces d'or au départ";
        }
    }
}
