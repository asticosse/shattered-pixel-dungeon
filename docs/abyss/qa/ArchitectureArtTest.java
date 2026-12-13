import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
public final class ArchitectureArtTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    private static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    public static void main(String[] args)throws Exception{
        Path assets=Paths.get(args[0]);
        for(String file:new String[]{"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"}){
            String path="environment/tiles_"+file+".png";
            BufferedImage src=ImageIO.read(assets.resolve(path).toFile()),old=AbyssArt.transform(src,path),out=RegionalTerrainArt.render(path,src);
            int stairs=0,well=0,door=0,shelf=0;
            for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++){
                int tile=y/64*16+x/64;if(!ArchitectureArt.owns(path,tile))continue;
                int a=out.getRGB(x,y),b=old.getRGB(x/2,y/2);
                check((a>>>24)==(b>>>24),"alpha");
                if(Math.min(Math.min(x%64,63-x%64),Math.min(y%64,63-y%64))<=3)check(a==b,"stitch edge");
                if(a!=b){if(ArchitectureArt.stair(tile))stairs++;if(ArchitectureArt.fountain(tile))well++;if(ArchitectureArt.door(tile))door++;if(ArchitectureArt.shelf(tile))shelf++;}
            }
            check(stairs>100&&well>100&&door>100&&shelf>100,"visible architecture "+file);
            check(!Arrays.equals(out.getRGB(0,64,64,64,null,0,64),out.getRGB(64,64,64,64,null,0,64)),"entry and exit distinct");
            for(int tile:new int[]{76,77,78,132,133,134,135,136,137,244,245,246}){
                if(tile==132||tile==133||tile==134||tile==135||tile==136||tile==137||tile>=244){
                    // Not an architecture slot; mining crystal colors remain untouched.
                    check(!ArchitectureArt.owns(path,tile),"mineral protected");
                }
            }
            System.out.println(file+": stair "+stairs+", wells "+well+", doors "+door+", bookshelves "+shelf);
        }
        for(String p:new String[]{"environment/terrain_features.png","environment/raised_terrain.png"}){
            BufferedImage src=ImageIO.read(assets.resolve(p).toFile()),old=AbyssArt.transform(src,p),out=ArchitectureArt.features(p,src);
            check(out.getWidth()==4*src.getWidth()&&out.getHeight()==4*src.getHeight(),"feature UV");
            check(Arrays.equals(pixels(out),pixels(ArchitectureArt.features(p,src))),"feature deterministic");
            int changes=0;
            for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++){
                int a=out.getRGB(x,y),b=old.getRGB(x*old.getWidth()/out.getWidth(),y*old.getHeight()/out.getHeight());
                check((a>>>24)==(b>>>24),"feature alpha");
                int slot=y/64*(src.getWidth()/16)+x/64;
                if(!ArchitectureArt.featureOwns(p,slot)||Math.min(Math.min(x%64,63-x%64),Math.min(y%64,63-y%64))<=3)check(a==b,"protected feature");
                if(a!=b)changes++;
            }
            check(changes>100,"feature material visible "+p);
        }
        System.out.println("ArchitectureArtTest: "+n+" checks passed; 7 regional and 2 feature atlases");
    }
}
