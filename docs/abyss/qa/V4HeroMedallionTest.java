// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.util.Arrays;
public final class V4HeroMedallionTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args)throws Exception{
        Class<?> c;try{c=Class.forName("V4HeroMedallions");}catch(ClassNotFoundException e){throw new AssertionError("missing hero medallion composition");}
        var render=c.getDeclaredMethod("compose",BufferedImage[].class);
        BufferedImage[] inputs=new BufferedImage[7];
        for(int i=0;i<7;i++){
            inputs[i]=new BufferedImage(800,450,BufferedImage.TYPE_INT_RGB);
            int color=0xff203040+i*0x170903;
            for(int y=0;y<450;y++)for(int x=0;x<800;x++)inputs[i].setRGB(x,y,color);
        }
        BufferedImage a=(BufferedImage)render.invoke(null,(Object)inputs),b=(BufferedImage)render.invoke(null,(Object)inputs);
        require(a.getWidth()==512&&a.getHeight()==256,"atlas dimensions");
        for(int i=0;i<8;i++)for(int y=0;y<128;y++)for(int x=0;x<128;x++){
            int p=a.getRGB(i%4*128+x,i/4*128+y);require(p==b.getRGB(i%4*128+x,i/4*128+y),"non deterministic");
            if(i==7||x<=2||x>=125||y<=2||y>=125)require(p>>>24==0,"spill outside medallion");
            if(i<7&&x>=48&&x<80&&y>=48&&y<80)require(p==0xff203040+i*0x170903,"wrong portrait source");
        }
        System.out.println("OK "+checks+" hero medallion assertions");
    }
}
