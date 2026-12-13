import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.TrapRules;
import java.util.HashSet;
public final class TrapRulesTest{
    static int checks;
    static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
    public static void main(String[] args){
        for(int k=0;k<TrapRules.COUNT;k++){
            check(TrapRules.damage(k)>=1&&TrapRules.damage(k)<=2,"low damage");
            check(TrapRules.durability(k,100)==TrapRules.hp(k),"max durability");
            check(TrapRules.durability(k,-1)==0,"zero durability");
            check(TrapRules.durability(k,3)==3,"preserve partial durability");
        }
        check(TrapRules.targets(2)==2&&TrapRules.targets(0)==1,"electric group");
        for(int r=0;r<50;r++){
            HashSet<String> labels=new HashSet<>();HashSet<Integer> appearances=new HashSet<>();
            for(int k=0;k<3;k++){
                String run="run-"+r;String name=TrapRules.unknown(k,run);
                check(name.equals(TrapRules.unknown(k,run)),"stable unknown label");
                labels.add(name);
                int a=TrapRules.appearanceIndex(k,run);appearances.add(a);
                check(a>=0&&a<3&&a==TrapRules.appearanceIndex(k,run),"stable appearance");
                check(name.equals(new String[]{"Mécanisme de cuivre","Mécanisme de fer","Mécanisme d’os"}[a]),"name and icon agree");
            }
            check(labels.size()==3&&appearances.size()==3,"unique labels and skins");
        }
        check(TrapRules.MAX_PLACED==4&&TrapRules.cooldown()==3,"initial balance");
        check(TrapRules.canRecover(true,true),"living device, artificer");
        check(!TrapRules.canRecover(false,true),"other classes cannot recover");
        check(!TrapRules.canRecover(true,false),"destroyed device cannot recover");
        check(!TrapRules.canRecover(false,false),"destroyed device, other classes");
        check(TrapRules.deploymentLabel(false).equals("Déployer"),"fresh deployment");
        check(TrapRules.deploymentLabel(true).equals("Redéployer"),"recovered deployment");
        System.out.println("TrapRulesTest: "+checks+" checks passed");
    }
}
