/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.CampProfile;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.CampState;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.GuardianTalents;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.GuardianTalents.Node;
import com.watabou.noosa.Group;
import java.io.IOException;

public final class WndGuardianTalents {
    private WndGuardianTalents(){}
    private static final String[] BRANCHES={"Tronc commun","Rempart","Survivant"};
    private static final Node[][] NODES={{Node.RESOLVE,Node.ARMOR},{Node.REPAIR,Node.GUARD,Node.BULWARK},{Node.VITALITY,Node.RESILIENCE,Node.SURVIVOR}};
    private static CampState load(Group scene){
        try{return CampProfile.load();}
        catch(IOException e){scene.add(new WndOptions("Talents","Profil du camp inaccessible. Aucun achat effectué.","Fermer"));return null;}
    }
    public static void open(Group scene){
        CampState camp=load(scene);if(camp==null)return;
        int mask=camp.guardian();
        String spec=GuardianTalents.has(mask,Node.BULWARK)?"Rempart":GuardianTalents.has(mask,Node.SURVIVOR)?"Survivant":"Non choisie";
        scene.add(new WndOptions("Gardien","Fragments : "+camp.balance()+" | Talents : "+Integer.bitCount(mask)+"/7 possibles.\nSpécialisation finale : "+spec+".\nLes deux talents finaux sont exclusifs. Bonus aux nouvelles parties.",
            BRANCHES[0],BRANCHES[1],BRANCHES[2],"Fermer"){
            @Override protected void onSelect(int i){if(i<3)branch(scene,i);}
        });
    }
    private static void branch(Group scene,int branch){
        CampState camp=load(scene);if(camp==null)return;
        Node[] nodes=NODES[branch];int mask=camp.guardian();
        String[] options=new String[nodes.length+1];
        for(int i=0;i<nodes.length;i++){
            Node n=nodes[i];
            options[i]=n.label+" — "+(GuardianTalents.has(mask,n)?"Acquis":(mask&n.excludes)!=0?"Exclusif":n.cost+" fragments");
        }
        options[nodes.length]="Retour";
        scene.add(new WndOptions(BRANCHES[branch],"Fragments : "+camp.balance()+". Sélectionnez un talent pour consulter ses effets et prérequis.",options){
            @Override protected void onSelect(int i){if(i==nodes.length)open(scene);else detail(scene,branch,nodes[i]);}
        });
    }
    private static void detail(Group scene,int branch,Node node){
        CampState camp=load(scene);if(camp==null)return;
        int mask=camp.guardian();String requirement="Aucun";
        for(Node n:Node.values())if(n.bit==node.requires)requirement=n.label;
        String status=GuardianTalents.has(mask,node)?"Déjà acquis":(mask&node.excludes)!=0?"Spécialisation incompatible":GuardianTalents.canBuy(mask,node,camp.balance())?"Disponible":"Prérequis ou fragments insuffisants";
        boolean available=GuardianTalents.canBuy(mask,node,camp.balance());
        scene.add(new WndOptions(node.label,node.effect+".\nCoût : "+node.cost+" fragments.\nPrérequis : "+requirement+".\n"+status+(node.excludes!=0?"\nChoix final irréversible.":""),
            "Débloquer","Retour"){
            private boolean handled;
            @Override protected boolean enabled(int i){return i!=0||available;}
            @Override protected void onSelect(int i){
                if(handled)return;
                handled=true;
                if(i==0){
                    try{
                        if(!available||!CampProfile.buyIfCurrent(node,camp.revision())){
                            scene.add(new WndOptions("Talents","Profil modifié ou talent indisponible. Rouvrez les talents pour vérifier.","Fermer"));
                            return;
                        }
                    }
                    catch(IOException e){scene.add(new WndOptions("Talents","Échec de sauvegarde. Rouvrez le camp pour vérifier.","Fermer"));return;}
                }
                branch(scene,branch);
            }
        });
    }
}
