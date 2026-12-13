import com.shatteredpixel.shatteredpixeldungeon.abyss.art.AmbientRules;
import java.util.Arrays;
public class AmbientRulesTest {
    static int checks;
    static void check(boolean b,String m){checks++;if(!b)throw new AssertionError(m);}
    public static void main(String[] args){
        boolean[] fov=new boolean[25];Arrays.fill(fov,true);fov[12]=false;fov[13]=false;
        int[] actual=AmbientRules.nearest(5,12,fov,c->c!=11,3);
        check(Arrays.equals(actual,new int[]{7,17,6}),"nearest visible candidates");
        check(AmbientRules.nearest(5,12,fov,c->false,8).length==0,"no candidate");
        for(int c=0;c<40;c++)for(int t=0;t<100;t++){
            float f=AmbientRules.flicker(c,t/10f);check(f>=.50f&&f<=.96f&&f==AmbientRules.flicker(c,t/10f),"strong flicker bound/determinism");
        }
        check(AmbientRules.flicker(0,0)!=AmbientRules.flicker(0,1),"static light");
        for(int d:new int[]{1,6,11,16,21})check(AmbientRules.lightColor(d)!=0,"region palette");
        check(AmbientRules.nearest(5,12,fov,c->true,99).length==12,"bounded source count");
        int[] dry=AmbientRules.select(5,12,fov,c->false,c->true);
        check(dry.length==4,"dry rooms have ambience");
        int[] mixed=AmbientRules.select(5,12,fov,c->c%2==0,c->true);
        check(mixed.length==12,"primary and floor budget");
        check(Arrays.stream(mixed).distinct().count()==mixed.length,"no duplicate sources");
        for(int c:mixed)check(fov[c],"no hidden sources");
        check(AmbientRules.select(5,12,new boolean[25],c->true,c->true).length==0,"dark room no source");
        check(AmbientRules.radius(1,true)>=23,"sewer radius");
        check(AmbientRules.intensity(0,0,false)>=.275f,"floor visible");
        check(AmbientRules.MOTES_PER_SOURCE*AmbientRules.MAX_SOURCES==60,"particle budget");
        check(AmbientRules.HERO_SCALE*15>=24,"hero height");
        System.out.println("AmbientRulesTest: "+checks+" checks passed");
    }
}
