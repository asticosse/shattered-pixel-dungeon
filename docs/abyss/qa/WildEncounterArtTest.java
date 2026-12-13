import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.lang.reflect.*;
public final class WildEncounterArtTest {
    static int checks;
    static void check(boolean ok,String msg){checks++;if(!ok)throw new AssertionError(msg);}
    static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    public static void main(String[] args)throws Exception{
        Class<?> art;
        try{art=Class.forName("WildEncounterArt");}catch(ClassNotFoundException e){throw new AssertionError("missing original wild encounter renderer");}
        Method supports=art.getDeclaredMethod("supports",String.class),render=art.getDeclaredMethod("render",String.class,BufferedImage.class);
        String[] names={"ratking","sheep","bee","fungal_core"};
        int[][] specs={{128,128,16,16,28},{64,16,16,15,4},{256,16,16,16,11},{128,32,27,27,1}};
        int total=0;
        for(int k=0;k<names.length;k++){
            String p="sprites/"+names[k]+".png";int[] s=specs[k];int w=s[2]*4,h=s[3]*4;
            BufferedImage src=ImageIO.read(Paths.get(args[0],p).toFile());int[] before=pixels(src);
            check((Boolean)supports.invoke(null,p),"missing "+p);
            BufferedImage out=(BufferedImage)render.invoke(null,p,src),again=(BufferedImage)render.invoke(null,p,src);
            check(out.getWidth()==4*s[0]&&out.getHeight()==4*s[1],"4x atlas");
            check(Arrays.equals(before,pixels(src)),"source unchanged");check(Arrays.equals(pixels(out),pixels(again)),"deterministic");
            boolean[][] owned=new boolean[out.getHeight()][out.getWidth()];Set<Integer> hashes=new HashSet<>();
            long first=0,last=0;
            for(int f=0;f<s[4];f++){
                int x=k==0?(f%7)*64:f*w,y=k==0?new int[]{0,64,136,204}[f/7]:0;
                int hh=k==0&&f>=14?68:h;
                int[] a=out.getRGB(x,y,w,hh,null,0,w);long visible=Arrays.stream(a).filter(c->(c>>>24)>0).count();
                check(visible>20,"nonempty "+p+":"+f);check(hashes.add(Arrays.hashCode(a)),"distinct "+p+":"+f);
                for(int yy=y;yy<y+hh;yy++)for(int xx=x;xx<x+w;xx++)owned[yy][xx]=true;
                if(f==0)first=visible;if(f==s[4]-1)last=visible;total++;
            }
            if(k==2)check(last<first,"bee death contracts");
            for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)if(!owned[y][x])check(out.getRGB(x,y)==src.getRGB(x/4,y/4),"unused pixel changed "+p);
            if(k==0){for(int f=0;f<7;f++){
                int[] normal=out.getRGB(f*64,64,64,64,null,0,64),festive=out.getRGB(f*64,68,64,68,null,0,64);
                check(Arrays.stream(normal).filter(c->(c>>>24)>0).count()==Arrays.stream(festive).filter(c->(c>>>24)>0).count(),"armor ability safe in both seasonal grids");
            }}
        }
        check(total==44,"frame total");System.out.println("WildEncounterArtTest: "+checks+" checks passed; "+total+" original frames");
    }
}
