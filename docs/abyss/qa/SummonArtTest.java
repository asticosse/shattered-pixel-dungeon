import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.lang.reflect.*;
public final class SummonArtTest {
    private static int checks;
    private static void check(boolean ok,String msg){checks++;if(!ok)throw new AssertionError(msg);}
    private static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    public static void main(String[] args)throws Exception{
        Class<?> art;
        try{art=Class.forName("SummonArt");}catch(ClassNotFoundException e){throw new AssertionError("summon artwork missing");}
        Method render=art.getDeclaredMethod("render",String.class,BufferedImage.class);
        String[] names={"wraith","lotus"};int[][] specs={{128,32,14,15,8},{32,16,19,16,1}};
        int total=0;
        for(int k=0;k<names.length;k++){
            String p="sprites/"+names[k]+".png";int[] s=specs[k];int w=s[2]*4,h=s[3]*4;
            BufferedImage src=ImageIO.read(Paths.get(args[0],p).toFile());int[] before=pixels(src);
            BufferedImage out=(BufferedImage)render.invoke(null,p,src),again=(BufferedImage)render.invoke(null,p,src);
            check(out.getWidth()==4*s[0]&&out.getHeight()==4*s[1],"4x atlas");
            check(Arrays.equals(before,pixels(src)),"source unchanged");check(Arrays.equals(pixels(out),pixels(again)),"deterministic");
            Set<Integer> hashes=new HashSet<>();long first=0,last=0;
            for(int f=0;f<s[4];f++){
                int[] a=out.getRGB(f*w,0,w,h,null,0,w);long visible=Arrays.stream(a).filter(c->(c>>>24)>0).count();
                check(visible>5,"nonempty "+p+":"+f);check(hashes.add(Arrays.hashCode(a)),"distinct "+p+":"+f);
                if(f==0)first=visible;if(f==s[4]-1)last=visible;total++;
            }
            if(k==0)check(last<first,"wraith death contracts");
            for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)if(y>=h||x>=w*s[4])
                check(out.getRGB(x,y)==src.getRGB(x/4,y/4),"unused pixel changed "+p);
            if(args.length>1)ImageIO.write(out,"png",Paths.get(args[1],names[k]+"_render.png").toFile());
        }
        check(total==9,"frame count");System.out.println("SummonArtTest: "+checks+" checks passed; "+total+" original frames");
    }
}
