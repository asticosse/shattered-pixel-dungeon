import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class RareEncounterArtTest {
    static int checks;
    static void check(boolean ok,String msg){checks++;if(!ok)throw new AssertionError(msg);}
    static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    public static void main(String[] args)throws Exception{
        String[] names={"ghost","imp","shopkeeper","wandmaker","blacksmith","rot_heart","rot_lasher"};
        int[][] specs={{128,16,14,15,8},{64,16,12,14,5},{32,16,14,14,2},{64,16,12,14,4},{64,16,13,16,4},{128,16,16,16,8},{128,16,12,16,7}};
        int total=0;
        for(int k=0;k<names.length;k++){
            String p="sprites/"+names[k]+".png";int[] s=specs[k];int w=s[2]*4,h=s[3]*4;
            BufferedImage src=args.length>0?ImageIO.read(Paths.get(args[0],p).toFile()):new BufferedImage(s[0],s[1],BufferedImage.TYPE_INT_ARGB);
            if(args.length==0)src.setRGB(s[0]-1,s[1]-1,0x80657891);
            int[] before=pixels(src);check(RareEncounterArt.supports(p),"missing authored encounter "+p);
            BufferedImage out=RareEncounterArt.render(p,src),again=RareEncounterArt.render(p,src);
            check(out.getWidth()==4*s[0]&&out.getHeight()==4*s[1],"4x atlas");
            check(Arrays.equals(before,pixels(src)),"source unchanged");check(Arrays.equals(pixels(out),pixels(again)),"deterministic");
            Set<Integer> hashes=new HashSet<>();long first=0,last=0;
            for(int f=0;f<s[4];f++){
                int[] a=out.getRGB(f*w,0,w,h,null,0,w);long visible=Arrays.stream(a).filter(c->(c>>>24)>0).count();
                check(visible>8,"nonempty "+p+":"+f);check(hashes.add(Arrays.hashCode(a)),"distinct "+p+":"+f);
                if(f==0)first=visible;if(f==s[4]-1)last=visible;total++;
            }
            if(k==0||k>=5)check(last<first,"death silhouette contracts "+p);
            for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)if(y>=h||x>=w*s[4])
                check(out.getRGB(x,y)==src.getRGB(x/4,y/4),"unused pixel changed "+p);
        }
        check(total==38,"frame count");check(!RareEncounterArt.supports("sprites/ratking.png"),"mixed height atlas excluded");
        System.out.println("RareEncounterArtTest: "+checks+" checks passed; "+total+" original frames");
    }
}
