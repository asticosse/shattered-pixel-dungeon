import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.Arrays;
import javax.imageio.ImageIO;
public final class EngravedHeroesTest {
    private static int checks;
    private static void check(boolean b,String m){checks++;if(!b)throw new AssertionError(m);}
    private static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    private static int[] frame(BufferedImage b,int col,int row){return b.getRGB(col*48,row*60,48,60,null,0,48);}
    public static void main(String[] args)throws Exception{
        Path root=Files.createTempDirectory("abyss-heroes-test"),src=root.resolve("assets"),dest=root.resolve("output");
        Files.createDirectories(src.resolve("sprites"));Files.createDirectories(src.resolve("abyss_source"));
        String[] classes={"warrior","mage","rogue","huntress","duelist","cleric"};
        for(String name:classes){
            Files.copy(Paths.get(args[0],name+"_poses.png"),src.resolve("abyss_source/"+name+"_poses.png"));
            BufferedImage fixture=new BufferedImage(256,128,BufferedImage.TYPE_INT_ARGB);
            fixture.setRGB(1,1,0xffff00ff);
            ImageIO.write(fixture,"png",src.resolve("sprites/"+name+".png").toFile());
        }
        check(AbyssArt.generate(src,dest)==6,"six replacement atlases");
        String manifest=Files.readString(dest.resolve("abyss-art-inventory.tsv"));
        BufferedImage previous=null;
        for(String name:classes){
            BufferedImage atlas=ImageIO.read(dest.resolve("abyss_hd/sprites/"+name+".png.png").toFile());
            check(atlas.getWidth()==1024&&atlas.getHeight()==512,name+" native 4x atlas");
            check(manifest.contains("sprites/"+name+".png\t"+(Arrays.asList("warrior","mage","rogue").contains(name)?"engraved_original":"bespoke_pixel_raster")),name+" manifest status");
            for(int row=0;row<8;row++)for(int col=0;col<21;col++){
                int[] p=frame(atlas,col,row);int count=0;for(int x:p)if((x>>>24)>170)count++;
                check(count>80,name+" nonempty frame "+row+":"+col);
                for(int y=0;y<60;y++)check(p[y*48]==0&&p[y*48+47]==0,name+" transparent side margins");
            }
            check(!Arrays.equals(frame(atlas,0,0),frame(atlas,2,0)),name+" walking distinct");
            check(!Arrays.equals(frame(atlas,13,0),frame(atlas,14,0)),name+" attack distinct");
            check(!Arrays.equals(frame(atlas,0,0),frame(atlas,0,4)),name+" tier colors distinct");
            if(previous!=null)check(!Arrays.equals(frame(previous,0,0),frame(atlas,0,0)),name+" class distinct");
            previous=atlas;
            int first=60,last=-1;for(int y=0;y<60;y++)for(int x=0;x<48;x++)if((atlas.getRGB(x,y)>>>24)>170){first=Math.min(first,y);last=Math.max(last,y);}
            check(last-first>=50&&last>=56,name+" standing height and ground anchor");
            check(atlas.getRGB(1023,511)==0,name+" atlas padding");
        }
        System.out.println("EngravedHeroesTest: "+checks+" checks passed");
    }
}
