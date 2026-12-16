/* Les Abysses 2026-12-16. SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.abyss.V4VisualState;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.CampProfile;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.CampState;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;

import java.io.IOException;

public class WndAbyssCamp extends Window {
    private static final String[] NAMES={"Atelier","Sanctuaire","Intendance"};
    private final CampState camp;

    public WndAbyssCamp(){
        RectF insets=Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
        int safeW=(int)((Game.width-insets.left-insets.right)/PixelScene.defaultZoom)-chrome.marginHor()-4;
        int safeH=(int)((Game.height-insets.top-insets.bottom)/PixelScene.defaultZoom)-chrome.marginVer()-4;
        boolean wide=safeW>=202 && (PixelScene.landscape() || safeH<199);
        int w=Math.max(1,Math.min(wide?260:158,safeW));
        CampState loaded;
        try{loaded=CampProfile.load();}
        catch(IOException e){loaded=null;}
        camp=loaded;
        if(camp==null){
            RenderedTextBlock error=PixelScene.renderTextBlock("Profil inaccessible. Aucune donnée écrasée.",6);
            error.maxWidth(w);error.setPos(0,0);add(error);resize(w,(int)error.bottom()+2);
            return;
        }

        RenderedTextBlock heading=PixelScene.renderTextBlock("Le Refuge",9);
        heading.hardlight(0xe4c99c);heading.setPos((w-heading.width())/2,0);add(heading);
        int balance=camp.balance();
        RenderedTextBlock summary=PixelScene.renderTextBlock(balance+(balance==1?" fragment":" fragments"),7);
        summary.hardlight(0xc0dfcc);summary.maxWidth(w);
        summary.setPos((w-summary.width())/2,heading.bottom()+2);add(summary);

        // Reserve all five rows first. On short screens the island sits beside them.
        int top=(int)Math.ceil(summary.bottom())+4;
        int row=Math.max(15,Math.min(20,(safeH-top-8-(wide?0:38))/5));
        int controlsH=row*5+8;
        int controlsW=wide?112:w;
        int artW=wide?w-controlsW-5:Math.min(w,Math.max(0,2*(safeH-top-controlsH-4)));
        int artY=wide?top+(controlsH-artW/2)/2:top;
        paintIsland(wide?0:(w-artW)/2,artY,artW);
        int x=w-controlsW,y=wide?top:top+(artW+1)/2+4;
        for(CampState.Building building:CampState.Building.values()){
            int level=camp.level(building),cost=camp.nextCost(building);
            String label=NAMES[building.ordinal()]+" "+level+"/2 · "+(cost==0?"MAX":cost+" frag.");
            StyledButton b=button(label,x,y,controlsW,row,()->showBuilding(building));
            b.textColor(cost==0?0xc0dfcc:balance>=cost?0xf5d39a:0xd9cebd);
            y+=row+2;
        }
        int half=(controlsW-2)/2;
        button("Talents",x,y,half,row,this::showTalents);
        button("Tests",x+half+2,y,controlsW-half-2,row,this::showTests);
        y+=row+2;
        button("Fermer",x,y,controlsW,row,this::hide);
        resize(w,y+row);
    }

    private StyledButton button(String label,int x,int y,int w,int h,Runnable action){
        StyledButton b=new StyledButton(Chrome.Type.GREY_BUTTON,label,7){
            @Override protected void onClick(){if(WndAbyssCamp.this.parent!=null)action.run();}
        };
        b.multiline=true;
        b.setRect(x,y,w,h);add(b);return b;
    }

    private void paintIsland(int x,int y,int width){
        if(width<=0)return;
        int[] levels=camp.levels();
        int frame=V4VisualState.refugeFrame(levels),mask=V4VisualState.refugeUpgradeMask(levels);
        Image scene=new Image("abyss/v4/refuge.png",(frame%2)*384,(frame/2)*192,384,192);
        scene.scale.set(width/384f);scene.x=x;scene.y=y;add(scene);
        for(int i=0;i<3;i++)if((mask&(1<<i))!=0){
            Image detail=new Image("abyss/v4/refuge-upgrades.png",0,i*192,384,192);
            detail.scale.set(width/384f);detail.x=x;detail.y=y;add(detail);
        }
    }

    private void showTalents(){
        parent.add(new WndOptions("Talents","Choisissez une voie. Les bonus prennent effet à la prochaine partie.",
                "Bastion","Éclaireur","Gardien","Retour"){
            @Override protected void onSelect(int i){
                Group scene=WndAbyssCamp.this.parent;
                if(scene==null||i<0||i>2)return;
                // Talent windows may spend fragments. Never leave an obsolete balance below them.
                WndAbyssCamp.this.hide();
                if(i==0)WndAbyssTalents.open(scene);
                else if(i==1)WndScoutTalents.open(scene);
                else WndGuardianTalents.open(scene);
            }
        });
    }

    private void showTests(){
        parent.add(new WndOptions("Fragments de test","Ces commandes modifient le profil permanent. Une confirmation sera demandée.",
                "Ajouter 20 fragments","Réinitialiser les tests","Retour"){
            @Override protected boolean enabled(int i){return i!=1 || camp.testGrants()>0;}
            @Override protected void onSelect(int i){
                if(WndAbyssCamp.this.parent!=null && (i==0||i==1))confirmTest(i==1);
            }
        });
    }

    private void confirmTest(boolean reset){
        String text=reset?"Supprimer les "+20*camp.testGrants()+" fragments de test ? Les fragments trouvés en jeu sont conservés."+
                (camp.resetWouldRefund()?"\nTous les bâtiments et talents seront réinitialisés. Vous récupérerez vos fragments naturels.":"\nVos achats seront conservés.")
                :"Ajouter 20 fragments de test à votre solde permanent ?";
        parent.add(new WndOptions("Confirmation",text,"Confirmer","Annuler"){
            @Override protected void onSelect(int selected){
                if(selected!=0||WndAbyssCamp.this.parent==null)return;
                try{refresh(CampProfile.changeTestFragments(camp.revision(),reset)?null:"Profil modifié ou limite de test atteinte.");}
                catch(IOException e){refresh("Impossible de vérifier l’enregistrement du profil.");}
            }
        });
    }

    private void showBuilding(CampState.Building building){
        int level=camp.level(building),cost=camp.nextCost(building);
        String name=NAMES[building.ordinal()];
        String text="Niveau "+level+"/2 · "+effect(building,level);
        if(cost==0){
            parent.add(new WndOptions(name,text+"\nNiveau maximum.","Fermer"));return;
        }
        boolean affordable=camp.balance()>=cost;
        text+="\nNiveau suivant · "+effect(building,level+1)+"\nCoût de "+cost+" fragments.";
        if(!affordable)text+="\nSolde insuffisant. Ramassez des fragments dès l’étage 2 des parties normales.";
        else text+="\nAprès achat, solde de "+(camp.balance()-cost)+" fragment"+(camp.balance()-cost==1?"":"s")+".";
        parent.add(new WndOptions(name,text,"Améliorer","Annuler"){
            @Override protected boolean enabled(int i){return i!=0||affordable;}
            @Override protected void onSelect(int selected){
                if(!affordable||selected!=0||WndAbyssCamp.this.parent==null)return;
                try{refresh(CampProfile.buyIfCurrent(building,camp.revision())?null:"Profil modifié. Vérifiez le nouveau prix.");}
                catch(IOException e){refresh("Impossible de vérifier l’enregistrement du profil.");}
            }
        });
    }

    private void refresh(String warning){
        Group scene=parent;
        if(scene==null)return;
        hide();
        scene.add(new WndAbyssCamp());
        if(warning!=null)scene.add(new WndOptions("Refuge",warning,"Fermer"));
    }

    private static String effect(CampState.Building b,int level){
        if(level==0)return "Aucun bonus";
        switch(b){
            case WORKSHOP:return level==1?"Un piège perforant identifié au départ":"Deux pièges identifiés au départ, perforant et givre";
            case SANCTUARY:return "+"+(2*level)+" PV maximum";
            default:return "+"+(40*level)+" pièces d’or au départ";
        }
    }
}
