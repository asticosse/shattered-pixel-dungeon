// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.util.Arrays;
public final class V4ChitinArtTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static BufferedImage render(String name,int f,int v)throws Exception{
        Class<?> c;try{c=Class.forName("V4ChitinArt");}catch(ClassNotFoundException e){throw new AssertionError("missing new chitin silhouettes");}
        return (BufferedImage)c.getDeclaredMethod("render",String.class,int.class,int.class).invoke(null,name,f,v);
    }
    static int[] pixels(BufferedImage a){return a.getRGB(0,0,64,64,null,0,64);}
    static int count(BufferedImage a,int minY,int maxY){int n=0;for(int y=minY;y<maxY;y++)for(int x=0;x<64;x++)if(a.getRGB(x,y)>>>24>100)n++;return n;}
    public static void main(String[] args)throws Exception{
        for(String name:new String[]{"crab","spinner"})for(int v=0;v<(name.equals("crab")?2:1);v++){
            int frames=name.equals("crab")?10:10; // crab death collapse is applied by the original dispatcher
            for(int f=0;f<frames;f++){
                BufferedImage a=render(name,f,v);require(a.getWidth()==64&&a.getHeight()==64,"size");
                require(Arrays.equals(pixels(a),pixels(render(name,f,v))),"nondeterministic");
                require(count(a,0,64)>250,"missing sprite");
                for(int y=0;y<64;y++)for(int x=0;x<64;x++)if(x<1||x>62||y<1||y>62)require(a.getRGB(x,y)>>>24==0,"bleed "+name+" "+f);
            }
            require(!Arrays.equals(pixels(render(name,0,v)),pixels(render(name,3,v))),"walk does not animate");
            require(!Arrays.equals(pixels(render(name,0,v)),pixels(render(name,name.equals("crab")?8:4,v))),"attack does not animate");
            if(name.equals("spinner"))require(count(render(name,9,v),0,32)<count(render(name,0,v),0,32)/4,"no death collapse");
        }
        require(!Arrays.equals(pixels(render("crab",0,0)),pixels(render("crab",0,1))),"variant identical");
        require(count(render("crab",0,1),0,18)>count(render("crab",0,0),0,18)+20,"assimilation lacks protruding shell");
        System.out.println("OK "+checks+" chitin sprite assertions");
    }
}
