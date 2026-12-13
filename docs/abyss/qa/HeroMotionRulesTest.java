import java.lang.reflect.*;
public final class HeroMotionRulesTest {
    private static int checks;
    private static void near(float expected,float actual,String msg){checks++;if(!Float.isFinite(actual)||Math.abs(expected-actual)>0.00001f)throw new AssertionError(msg+": "+actual+" != "+expected);}
    public static void main(String[] args)throws Exception{
        Class<?> rules;
        try{rules=Class.forName("com.shatteredpixel.shatteredpixeldungeon.abyss.art.HeroMotionRules");}
        catch(ClassNotFoundException e){throw new AssertionError("hero-specific motion policy missing");}
        Method duration=rules.getMethod("stepDuration",float.class), delay=rules.getMethod("runFrameDelay",float.class);
        near(.1f,(Float)duration.invoke(null,.1f),"normal step restored");
        near(.05f,(Float)duration.invoke(null,.05f),"preserve global speed factor");
        near(.2f,(Float)duration.invoke(null,.2f),"preserve slower global interval");
        near(0f,(Float)duration.invoke(null,0f),"instant movement preserved");
        near(1f/12f,(Float)delay.invoke(null,1f),"normal cadence");
        near(1f/18f,(Float)delay.invoke(null,1.5f),"freerunning cadence");
        near(1f/12f,(Float)delay.invoke(null,0f),"invalid speed fallback");
        near(1f/12f,(Float)delay.invoke(null,Float.NaN),"nonfinite speed fallback");
        near(1f/12f,(Float)delay.invoke(null,Float.POSITIVE_INFINITY),"infinite speed fallback");
        System.out.println("HeroMotionRulesTest: "+checks+" checks passed");
    }
}
