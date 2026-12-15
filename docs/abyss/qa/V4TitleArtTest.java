// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.util.Arrays;
public final class V4TitleArtTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static int light(int p){return (54*(p>>16&255)+183*(p>>8&255)+19*(p&255))/256;}
    public static void main(String[] args)throws Exception{
        Class<?> c;try{c=Class.forName("V4TitleArt");}catch(ClassNotFoundException e){throw new AssertionError("missing cathedral backdrop");}
        var render=c.getDeclaredMethod("render",boolean.class);
        for(boolean land:new boolean[]{false,true}){
            BufferedImage a=(BufferedImage)render.invoke(null,land),b=(BufferedImage)render.invoke(null,land);
            int w=a.getWidth(),h=a.getHeight();require(w==(land?800:480)&&h==(land?480:800),"dimensions");
            int detailed=0,quiet=0,total=0;
            for(int y=0;y<h;y++)for(int x=0;x<w;x++){
                int p=a.getRGB(x,y);require(p>>>24==255,"not opaque");require(p==b.getRGB(x,y),"not deterministic");
                if(y<h/3&&x<(land?w/2:w)&&light(p)>92)detailed++;
                if(land?x>w*0.52:y>h*.55&&y<h*.92){total++;if(light(p)<65)quiet++;}
            }
            require(detailed>2500,"missing architectural upper plane");require(quiet>total*.95,"busy action area");
        }
        System.out.println("OK "+checks+" title artwork assertions");
    }
}
