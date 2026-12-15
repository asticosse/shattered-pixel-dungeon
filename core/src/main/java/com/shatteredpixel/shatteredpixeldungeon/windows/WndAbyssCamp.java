/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.abyss.V4VisualState;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.CampState;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.CampProfile;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;
import java.io.IOException;

public class WndAbyssCamp extends Window {
    private static final String[] NAMES={"Atelier","Sanctuaire","Intendance"};
    public WndAbyssCamp(){
        RectF insets=Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
        int safeWidth=(int)((Game.width-insets.left-insets.right)/PixelScene.defaultZoom)-chrome.marginHor()-4;
        int safeHeight=(int)((Game.height-insets.top-insets.bottom)/PixelScene.defaultZoom)-chrome.marginVer()-4;
        int width=Math.min(PixelScene.landscape()?144:126,Math.max(1,safeWidth));
        CampState camp;
        try{camp=CampProfile.load();}
        catch(IOException e){
            RenderedTextBlock error=PixelScene.renderTextBlock("Profil du camp inaccessible. Aucune donnée écrasée.",6);
            error.maxWidth(width);error.setPos(0,0);add(error);resize(width,(int)error.bottom()+2);return;
        }
        RenderedTextBlock heading=PixelScene.renderTextBlock("Le refuge",9);
        heading.hardlight(0xdac59c);heading.setPos((width-heading.width())/2,0);add(heading);
        RenderedTextBlock summary=PixelScene.renderTextBlock("Fragments : "+camp.balance()+"\nAu sol dès l’étage 2, acquis définitivement.",6);
        summary.maxWidth(width);
        // Reserve room for all three building actions and close, including small landscape viewports.
        float artWidth=Math.min(width,2*Math.max(0,safeHeight-heading.bottom()-summary.height()-86));
        float y=heading.bottom()+3;
        if(artWidth>=32){
            int frame=V4VisualState.refugeFrame(camp.levels());
            Image scene=new Image("abyss/v4/refuge.png",(frame%2)*384,(frame/2)*192,384,192);
            scene.scale.set(artWidth/384f);scene.x=(width-artWidth)/2;scene.y=y;add(scene);
            int upgrades=V4VisualState.refugeUpgradeMask(camp.levels());
            for(int i=0;i<3;i++)if((upgrades&(1<<i))!=0){
                Image detail=new Image("abyss/v4/refuge-upgrades.png",0,i*192,384,192);
                detail.scale.set(artWidth/384f);detail.x=scene.x;detail.y=scene.y;add(detail);
            }
            y+=artWidth/2+3;
        }
        summary.setPos(0,y);add(summary);y=summary.bottom()+4;
        for(CampState.Building building:CampState.Building.values()){
            int level=camp.level(building),cost=camp.nextCost(building),i=building.ordinal();
            StyledButton btn=new StyledButton(Chrome.Type.GREY_BUTTON,NAMES[i]+"  "+level+"/2  ·  "+(cost==0?"MAX":cost+" frag."),7){
                @Override protected void onClick(){showBuilding(building,level,cost,camp.balance());}
            };
            btn.textColor(level>0?0xe4c99c:WHITE);btn.setRect(0,y,width,17);add(btn);y=btn.bottom()+3;
        }
        StyledButton close=new StyledButton(Chrome.Type.GREY_BUTTON,"Fermer",7){@Override protected void onClick(){hide();}};
        close.setRect(0,y,width,17);add(close);resize(width,(int)close.bottom());
    }
    private void showBuilding(CampState.Building building,int level,int cost,int balance){
        if(parent==null)return;
        String description="Actuel : "+effect(building,level)+(cost>0?"\nSuivant : "+effect(building,level+1)+"\nCoût : "+cost+" fragments.": "\nNiveau maximum.");
        if(cost==0){parent.add(new WndOptions(NAMES[building.ordinal()],description,"Fermer"));return;}
        parent.add(new WndOptions(NAMES[building.ordinal()],description,"Améliorer","Annuler"){
            @Override protected boolean enabled(int selected){return selected!=0||balance>=cost;}
            @Override protected void onSelect(int selected){
                if(selected!=0||WndAbyssCamp.this.parent==null)return;
                try{
                    if(!CampProfile.buy(building)){
                        WndAbyssCamp.this.parent.add(new WndOptions("Refuge","Fragments insuffisants ou niveau maximum.","Fermer"));return;
                    }
                    com.watabou.noosa.Group scene=WndAbyssCamp.this.parent;
                    WndAbyssCamp.this.hide();
                    if(scene!=null)scene.add(new WndAbyssCamp());
                }catch(IOException e){
                    if(WndAbyssCamp.this.parent!=null)WndAbyssCamp.this.parent.add(new WndOptions("Refuge","Échec de sauvegarde. Fermez puis rouvrez le camp pour vérifier.","Fermer"));
                }
            }
        });
    }
    private static String effect(CampState.Building b,int level){
        switch(b){
            case WORKSHOP:return "+"+level+" piège(s) identifié(s) au départ (perforant, puis givre)";
            case SANCTUARY:return "+"+(2*level)+" PV maximum";
            default:return "+"+(40*level)+" pièces d'or au départ";
        }
    }
}
