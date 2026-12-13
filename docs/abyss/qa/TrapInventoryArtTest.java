import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.Arrays;
public final class TrapInventoryArtTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    public static void main(String[] args)throws Exception{
        Path root=Paths.get(args[0]);
        BufferedImage items=ImageIO.read(root.resolve("sprites/items.png").toFile());
        BufferedImage towers=ImageIO.read(root.resolve("sprites/abyss_towers.png").toFile());
        BufferedImage out=AbyssArt.transform(items,"sprites/items.png");
        int[] before=out.getRGB(0,0,512,1024,null,0,512);
        TrapInventoryArt.install(items,out,towers);
        int[] after=out.getRGB(0,0,512,1024,null,0,512);
        int[][] icons=new int[8][];
        for(int k=0;k<8;k++){
            icons[k]=out.getRGB((503+k)%16*32,(503+k)/16*32,32,32,null,0,32);
            check(Arrays.stream(icons[k]).anyMatch(c->(c>>>24)>0),"nonempty icon "+k);
            for(int j=0;j<k;j++)check(!Arrays.equals(icons[k],icons[j]),"distinct icons");
        }
        for(int y=0;y<1024;y++)for(int x=0;x<512;x++){
            int slot=(y/32)*16+x/32;
            if(slot<503||slot>510)check(before[y*512+x]==after[y*512+x],"unrelated pixel unchanged");
        }
        System.out.println("TrapInventoryArtTest: "+n+" checks passed");
    }
}
