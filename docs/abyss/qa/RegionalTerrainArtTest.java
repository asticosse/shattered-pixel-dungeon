import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.Arrays;

public final class RegionalTerrainArtTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    private static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    private static int delta(int a,int b){return Math.max(Math.abs((a>>16&255)-(b>>16&255)),Math.max(Math.abs((a>>8&255)-(b>>8&255)),Math.abs((a&255)-(b&255))));}
    public static void main(String[] args)throws Exception{
        Path assets=Paths.get(args[0]),root=Files.createTempDirectory("abyss-terrain-test"),source=root.resolve("source"),dest=root.resolve("out");
        Files.createDirectories(source.resolve("environment"));
        String[] names={"sewers","prison","caves","city","halls"};
        int[] signatures=new int[5];
        for(int r=0;r<5;r++)for(String file:new String[]{"tiles_"+names[r]+".png","water"+r+".png"}){
            String path="environment/"+file;
            check(RegionalTerrainArt.supports(path)&&RegionalTerrainArt.region(path)==r,"correct region");
            Files.copy(assets.resolve(path),source.resolve(path));
            BufferedImage src=ImageIO.read(assets.resolve(path).toFile());
            int[] original=pixels(src);
            BufferedImage out=RegionalTerrainArt.render(path,src),prior=AbyssArt.transform(src,path);
            check(out.getWidth()==4*src.getWidth()&&out.getHeight()==4*src.getHeight(),"logical UV dimensions");
            check(Arrays.equals(original,pixels(src)),"source unchanged");
            check(Arrays.equals(pixels(out),pixels(RegionalTerrainArt.render(path,src))),"deterministic");
            boolean water=RegionalTerrainArt.water(path);
            int changed=0,plain=0;
            for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++){
                int a=out.getRGB(x,y),b=prior.getRGB(x*prior.getWidth()/out.getWidth(),y*prior.getHeight()/out.getHeight());
                check((a>>>24)==(b>>>24),"alpha invariant");
                int slot=y/64*16+x/64;
                check(delta(a,b)<=(!water&&ArchitectureArt.owns(path,slot)?100:!water&&MasonryArt.owns(slot)?86:24),"bounded visual contrast");
                int tile=y/64*16+x/64;
                boolean edge=water?Math.min(Math.min(x,out.getWidth()-1-x),Math.min(y,out.getHeight()-1-y))<=3:
                    Math.min(Math.min(x%64,63-x%64),Math.min(y%64,63-y%64))<=3;
                if(edge||!water&&!RegionalTerrainArt.materialTile(tile)&&!ArchitectureArt.owns(path,tile))check(a==b,"stitches and protected tile unchanged");
                if(a!=b){changed++;if(!water&&RegionalTerrainArt.plainFloor(tile))plain++;}
            }
            check(changed>30,"new material visible "+file);
            if(!water){check(plain>100,"redrawn floor "+file);signatures[r]=Arrays.hashCode(out.getRGB(0,0,64,64,null,0,64));}
            System.out.println(file+": "+changed+" material pixels changed; "+plain+" on plain floors");
        }
        check(Arrays.stream(signatures).distinct().count()==5,"five distinct floor designs");
        for(String mask:new String[]{"wall_blocking.png","visual_grid.png","occlusion_shadows.png"}){
            String p="environment/"+mask;
            Files.copy(assets.resolve(p),source.resolve(p));
            check(!RegionalTerrainArt.supports(p)&&!AbyssArt.eligible(p),"engine mask protected");
        }
        for(String file:new String[]{"tiles_caves_crystal.png","tiles_caves_gnoll.png"}){
            String path="environment/"+file;
            check(RegionalTerrainArt.supports(path)&&RegionalTerrainArt.special(path),"explicit mining atlas");
            Files.copy(assets.resolve(path),source.resolve(path));
            BufferedImage src=ImageIO.read(assets.resolve(path).toFile());
            BufferedImage out=RegionalTerrainArt.render(path,src),prior=AbyssArt.transform(src,path);
            check(out.getWidth()==4*src.getWidth()&&out.getHeight()==4*src.getHeight(),"mining dimensions");
            int changed=0;
            for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++){
                int a=out.getRGB(x,y),b=prior.getRGB(x*prior.getWidth()/out.getWidth(),y*prior.getHeight()/out.getHeight());
                check((a>>>24)==(b>>>24)&&delta(a,b)<=100,"mining alpha and contrast");
                int tile=y/64*16+x/64;
                if(!MasonryArt.owns(tile)&&!ArchitectureArt.owns(path,tile)||Math.min(Math.min(x%64,63-x%64),Math.min(y%64,63-y%64))<=3)check(a==b,"ore and transitions protected");
                if(a!=b)changed++;
            }
            check(changed>30,"mining floor relief");
        }
        check(AbyssArt.generate(source,dest)==12,"twelve regional textures");
        String manifest=Files.readString(dest.resolve("abyss-art-inventory.tsv"));
        for(int r=0;r<5;r++)for(String f:new String[]{"tiles_"+names[r]+".png","water"+r+".png"}){
            String path="environment/"+f;
            check(manifest.contains(path+"\tregional_material_pass"),"accurate material manifest");
            BufferedImage expected=RegionalTerrainArt.render(path,ImageIO.read(assets.resolve(path).toFile()));
            if(!RegionalTerrainArt.water(path))EnvironmentDetailArt.install(path,expected);
            if(!RegionalTerrainArt.water(path))BarricadeArt.install(path,expected);
            if(!RegionalTerrainArt.water(path))AlchemyPotArt.install(path,expected);
            if(!RegionalTerrainArt.water(path))DoorFrontArt.install(path,expected);
            if(!RegionalTerrainArt.water(path))DoorVariantArt.install(path,expected);
            if(!RegionalTerrainArt.water(path))RegionalFinishArt.install(path,expected);
            if(!RegionalTerrainArt.water(path))RegionalStructureArt.install(path,expected);
            if(path.equals("environment/tiles_sewers.png"))SewerPropsArt.install(expected);
            if(path.equals("environment/tiles_sewers.png"))SewerDrainArt.install(expected);
            check(Arrays.equals(pixels(expected),
                pixels(ImageIO.read(dest.resolve("abyss_hd").resolve(path+".png").toFile()))),"installed texture");
        }
        for(String mask:new String[]{"wall_blocking.png","visual_grid.png","occlusion_shadows.png"})
            check(!Files.exists(dest.resolve("abyss_hd/environment/"+mask+".png")),"no replacement mask");
        System.out.println("RegionalTerrainArtTest: "+n+" checks passed; 12 textures");
    }
}
