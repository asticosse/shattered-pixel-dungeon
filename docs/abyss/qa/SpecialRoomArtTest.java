import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
public final class SpecialRoomArtTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    public static void main(String[] args)throws Exception{
        Path root=Paths.get(args[0]);
        for(String name:SpecialRoomArt.NAMES){
            String path="environment/custom_tiles/"+name+".png";
            BufferedImage src=ImageIO.read(root.resolve(path).toFile());
            BufferedImage old=AbyssArt.transform(src,path),out=SpecialRoomArt.render(path,src);
            check(out.getWidth()==4*src.getWidth()&&out.getHeight()==4*src.getHeight(),"custom tile UV");
            int changed=0;
            for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++){
                int a=out.getRGB(x,y),b=old.getRGB(x*old.getWidth()/out.getWidth(),y*old.getHeight()/out.getHeight());
                check((a>>>24)==(b>>>24),"custom tile alpha");
                int edge=Math.min(Math.min(x%64,63-x%64),Math.min(y%64,63-y%64));
                if(edge<=2||SpecialRoomArt.protectedPixel(src.getRGB(x/4,y/4))||SpecialRoomArt.protectedPixel(b))check(a==b,"puzzle signal and seam");
                if(a!=b)changed++;
            }
            check(changed>0,"visible change "+name);
            System.out.println(name+": "+changed+" material pixels changed");
        }
        System.out.println("SpecialRoomArtTest: "+n+" checks passed; "+SpecialRoomArt.NAMES.length+" textures");
    }
}
