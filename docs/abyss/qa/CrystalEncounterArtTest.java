import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.lang.reflect.*;
public final class CrystalEncounterArtTest {
    static int checks;
    static void check(boolean ok,String msg){checks++;if(!ok)throw new AssertionError(msg);}
    static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    public static void main(String[] args)throws Exception{
        Class<?> art;
        try{art=Class.forName("CrystalEncounterArt");}catch(ClassNotFoundException e){throw new AssertionError("missing original mine creature renderer");}
        Method render=art.getDeclaredMethod("render",String.class,BufferedImage.class);
        String[] names={"crystal_wisp","crystal_guardian","fungal_spinner"};
        int[][] specs={{512,16,12,14,13,13,3},{256,64,12,15,16,21,3},{256,16,16,16,10,10,1}};
        int total=0;
        Path output=args.length>1?Paths.get(args[1]):null;
        for(int k=0;k<names.length;k++){
            String p="sprites/"+names[k]+".png";int[] s=specs[k];int w=s[2]*4,h=s[3]*4,cols=s[0]/s[2];
            BufferedImage src=ImageIO.read(Paths.get(args[0],p).toFile());int[] before=pixels(src);
            BufferedImage out=(BufferedImage)render.invoke(null,p,src),again=(BufferedImage)render.invoke(null,p,src);
            check(out.getWidth()==4*s[0]&&out.getHeight()==4*s[1],"4x atlas");
            check(Arrays.equals(before,pixels(src)),"source unchanged");check(Arrays.equals(pixels(out),pixels(again)),"deterministic");
            Set<Integer> hashes=new HashSet<>();boolean[][] owned=new boolean[out.getHeight()][out.getWidth()];
            for(int v=0;v<s[6];v++){
                long first=0,last=0;
                for(int f=0;f<s[4];f++){
                    int slot=v*s[5]+f,x=slot%cols*w,y=slot/cols*h;
                    int[] a=out.getRGB(x,y,w,h,null,0,w);long visible=Arrays.stream(a).filter(c->(c>>>24)>0).count();
                    check(visible>5,"nonempty "+p+":"+slot);check(hashes.add(Arrays.hashCode(a)),"distinct "+p+":"+slot);
                    for(int yy=y;yy<y+h;yy++)for(int xx=x;xx<x+w;xx++)owned[yy][xx]=true;
                    if(f==0)first=visible;if(f==s[4]-1)last=visible;total++;
                }
                check(last<first,"death contracts "+p);
            }
            for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)if(!owned[y][x])check(out.getRGB(x,y)==src.getRGB(x/4,y/4),"unused pixel changed "+p);
            if(output!=null)ImageIO.write(out,"png",output.resolve(names[k]+"_render.png").toFile());
        }
        check(total==97,"frame count");System.out.println("CrystalEncounterArtTest: "+checks+" checks passed; "+total+" original frames");
    }
}
