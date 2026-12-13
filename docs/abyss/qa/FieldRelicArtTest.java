import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
public final class FieldRelicArtTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    private static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    private static int[] slot(BufferedImage b,int t){return b.getRGB(t%16*64,t/16*64,64,64,null,0,64);}
    public static void main(String[] args)throws Exception{
        Path assets=Paths.get(args[0]);String p="environment/terrain_features.png";
        BufferedImage src=ImageIO.read(assets.resolve(p).toFile());
        BufferedImage out=ArchitectureArt.features(p,src),old=ArchitectureArt.features(p,src);
        FieldRelicArt.install(out);Set<Integer> signatures=new HashSet<>();int authored=0,minerals=0;
        for(int t=0;t<256;t++){
            int[] a=slot(out,t),b=slot(old,t);
            if(FieldRelicArt.authored(t)){
                authored++;
                check(!Arrays.equals(a,b),"new shape "+t);
                check(Arrays.stream(a).filter(c->(c>>>24)>0).count()>150,"visible feature "+t);
                check(signatures.add(Arrays.hashCode(a)),"distinct design "+t);
                for(int i=0;i<64;i++)check(a[i]==0&&a[63*64+i]==0&&a[i*64]==0&&a[i*64+63]==0,"no bleed");
                BufferedImage f=t<112?FieldRelicArt.trap(t/16,t%16):FieldRelicArt.plant(t-112);
                check(Arrays.equals(a,pixels(f)),"exact installed frame");
            }else if(FieldRelicArt.mineralFeature(t)){
                for(int i=0;i<a.length;i++){check((a[i]>>>24)==(b[i]>>>24),"mineral alpha");if(a[i]!=b[i])minerals++;}
            }else check(Arrays.equals(a,b),"unrelated feature "+t);
        }
        check(authored==76,"63 traps and 13 plants");check(minerals>100,"mineral relief");
        for(int shape=0;shape<7;shape++)for(int hue=0;hue<9;hue++){
            int[] a=pixels(FieldRelicArt.trap(shape,hue));
            check(Arrays.equals(a,pixels(FieldRelicArt.trap(shape,hue))),"deterministic trap");
        }
        for(String file:new String[]{"tiles_caves_crystal.png","tiles_caves_gnoll.png"}){
            p="environment/"+file;src=ImageIO.read(assets.resolve(p).toFile());out=RegionalTerrainArt.render(p,src);old=RegionalTerrainArt.render(p,src);
            FieldRelicArt.mining(p,out);int changed=0;
            for(int t=0;t<256;t++){
                int[] a=slot(out,t),b=slot(old,t);
                if(!FieldRelicArt.mineTile(p,t))check(Arrays.equals(a,b),"mine unrelated tile");
                else for(int i=0;i<a.length;i++){
                    check((a[i]>>>24)==(b[i]>>>24),"mine layer alpha");
                    int x=i%64,y=i/64;
                    if(x<4||x>=60||y<4||y>=60)check(a[i]==b[i],"mine join");
                    if(a[i]!=b[i])changed++;
                }
            }
            check(changed>100,"mineral details "+file);
            System.out.println(file+": "+changed+" faceted pixels");
        }
        System.out.println("FieldRelicArtTest: "+n+" checks passed; "+authored+" original features, 9 mineral previews");
    }
}
