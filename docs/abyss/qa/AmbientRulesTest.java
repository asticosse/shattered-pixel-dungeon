import com.shatteredpixel.shatteredpixeldungeon.abyss.art.AmbientRules;
import java.util.Arrays;
public class AmbientRulesTest {
    public static void main(String[] args){
        boolean[] fov=new boolean[25];Arrays.fill(fov,true);fov[12]=false;fov[13]=false;
        int[] actual=AmbientRules.nearest(5,12,fov,c->c!=11,3);
        if(!Arrays.equals(actual,new int[]{7,17,6}))throw new AssertionError("nearest visible candidates: "+Arrays.toString(actual));
        if(AmbientRules.nearest(5,12,fov,c->false,8).length!=0)throw new AssertionError("no candidate");
        for(int c=0;c<40;c++)for(int t=0;t<100;t++){
            float f=AmbientRules.flicker(c,t/10f);if(f<.17f||f>.34f||f!=AmbientRules.flicker(c,t/10f))throw new AssertionError("flicker bound/determinism");
        }
        if(AmbientRules.flicker(0,0)==AmbientRules.flicker(0,1))throw new AssertionError("static light");
        for(int d:new int[]{1,6,11,16,21})if(AmbientRules.lightColor(d)==0)throw new AssertionError("region palette");
        System.out.println("AmbientRulesTest: 4008 checks passed");
    }
}
