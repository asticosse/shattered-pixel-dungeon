// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.util.*;
public final class V4RefugeUpgradeTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args)throws Exception{
        Class<?> c=Class.forName("V4FinishArt"),state=Class.forName("com.shatteredpixel.shatteredpixeldungeon.abyss.V4VisualState");
        BufferedImage im=(BufferedImage)c.getMethod("refugeUpgrades").invoke(null);
        var upgraded=state.getMethod("refugeUpgradeMask",int[].class);
        require(im.getWidth()==384&&im.getHeight()==576,"overlay atlas dimensions");
        BufferedImage again=(BufferedImage)c.getMethod("refugeUpgrades").invoke(null);
        Set<Integer> fingerprints=new HashSet<>();
        for(int i=0;i<3;i++){
            int painted=0;
            for(int y=0;y<192;y++)for(int x=0;x<384;x++){
                int p=im.getRGB(x,i*192+y);require(p==again.getRGB(x,i*192+y),"nondeterministic");
                if(p>>>24!=0)painted++;
                if(x<8||x>=376||y<8||y>=184)require(p>>>24==0,"overlay touches frame");
            }
            require(painted>250&&painted<8000,"upgrade not localized "+i+": "+painted);
            require(fingerprints.add(Arrays.hashCode(im.getRGB(0,i*192,384,192,null,0,384))),"duplicate upgrade art");
        }
        Set<Integer> states=new HashSet<>();
        var base=state.getMethod("refugeFrame",int[].class);
        for(int a=0;a<3;a++)for(int b=0;b<3;b++)for(int d=0;d<3;d++){
            int[] p={a,b,d};int mask=(int)upgraded.invoke(null,(Object)p);
            require(mask==((a==2?1:0)|(b==2?2:0)|(d==2?4:0)),"wrong upgrade mask");
            require(states.add(((int)base.invoke(null,(Object)p))*8+mask),"collapsed building state");
            require(Arrays.equals(p,new int[]{a,b,d}),"profile mutated");
        }
        require(states.size()==27,"not all states distinguishable");
        System.out.println("OK "+checks+" refuge upgrade assertions");
    }
}
