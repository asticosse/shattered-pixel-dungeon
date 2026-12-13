import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.Arrays;
public final class FallenPaletteTest {
    private static int n;
    private static void check(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
    private static int light(int c){return FallenPalette.light(c>>16&255,c>>8&255,c&255);}
    public static void main(String[] args)throws Exception{
        for(String hero:new String[]{"warrior","mage","rogue"}){
            BufferedImage src=ImageIO.read(Paths.get(args[0],hero+"_poses.png").toFile());
            int[] p=src.getRGB(0,0,src.getWidth(),src.getHeight(),null,0,src.getWidth());
            long before=0,after=0;int mid=0,highlight=0;
            for(int c:p){
                int q=FallenPalette.shade(c,hero);
                check((q>>>24)==(c>>>24),"alpha unchanged");
                if(c>>>24<180)continue;
                int a=light(c),b=light(q);
                if(a>=40&&a<150){before+=a;after+=b;mid++;}
                if(a>=208){check(b>=a-6,"bright highlight preserved");highlight++;}
            }
            check(mid>100,"sample middle tones");
            check(after<before*.95&&after>before*.75,"bounded darkening, not black silhouette");
            // Warrior source has no opaque pixel at luminance >=208. Test actual bright samples where present and a synthetic high light for every class.
            check(light(FallenPalette.shade(0xffe6e3df,hero))>=light(0xffe6e3df)-6,"synthetic highlight retained");
            check(FallenPalette.shade(0xff5d7cbd,hero)>>>24==255,"opaque magic retained");
        }
        check(FallenPalette.shade(0,"mage")==0,"transparent pixel");
        System.out.println("FallenPaletteTest: "+n+" checks passed");
    }
}
