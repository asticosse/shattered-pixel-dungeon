import java.awt.image.BufferedImage;
import java.util.*;
import java.nio.file.*;
import javax.imageio.ImageIO;

public final class SceneRelicArtTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    private static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    public static void main(String[] args)throws Exception{
        String[] names={"vault_mirror","sentry","fungal_sentry","crystal_spire"};
        int[][] sizes={{256,32,16,23},{32,16,8,15},{128,32,18,18},{256,128,29,40}};
        int[][] frames={{0,1,2,3,4,5,6,7,8,9},{0,1,2},{0},{0,1,2,3,4,8,9,10,11,12,16,17,18,19,20}};
        int total=0;
        for(int k=0;k<names.length;k++){
            String p="sprites/"+names[k]+".png";
            int[] s=sizes[k];int w=s[2]*4,h=s[3]*4,cols=s[0]/s[2];
            BufferedImage src=args.length==0?new BufferedImage(s[0],s[1],BufferedImage.TYPE_INT_ARGB):ImageIO.read(Paths.get(args[0],p).toFile());
            int[] before=pixels(src);
            check(SceneRelicArt.supports(p),"supported "+p);
            BufferedImage a=SceneRelicArt.render(p,src),b=SceneRelicArt.render(p,src);
            check(a.getWidth()==s[0]*4&&a.getHeight()==s[1]*4,"4x dimensions "+p);
            check(Arrays.equals(before,pixels(src)),"source unchanged "+p);
            check(Arrays.equals(pixels(a),pixels(b)),"deterministic "+p);
            Set<Integer> ids=new HashSet<>();Set<Integer> used=new HashSet<>();
            for(int f:frames[k]){
                used.add(f);int[] x=a.getRGB(f%cols*w,f/cols*h,w,h,null,0,w);
                long visible=Arrays.stream(x).filter(c->(c>>>24)>0).count();
                check(visible>w*h/20,"non-empty frame "+p+":"+f);
                check(ids.add(Arrays.hashCode(x)),"distinct state "+p+":"+f);
                if(k==3&&f%8==4){int[] intact=a.getRGB(0,f/cols*h,w,h,null,0,w);check(visible<Arrays.stream(intact).filter(c->(c>>>24)>0).count(),"broken spire smaller");}
                total++;
            }
            for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++){
                if(x/w>=cols||y/h>=s[1]/s[3]||!used.contains(y/h*cols+x/w))
                    check(a.getRGB(x,y)==src.getRGB(x/4,y/4),"unused pixels preserved "+p);
            }
        }
        check(total==29,"29 engine frames");check(!SceneRelicArt.supports("sprites/pylon.png"),"pylon joins boss terrain, excluded");
        System.out.println("SceneRelicArtTest: "+n+" checks passed; "+total+" original frames");
    }
}
