import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.imageio.ImageIO;
import java.io.File;
public final class OriginalSpriteArtTest {
    private static int checks;
    private static void check(boolean b,String m){checks++;if(!b)throw new AssertionError(m);}
    private static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    private static int[] frame(BufferedImage b,int col,int row){return b.getRGB(col*48,row*60,48,60,null,0,48);}
    public static void main(String[] args)throws Exception{
        BufferedImage sheet=ImageIO.read(new File(args[0]));
        BufferedImage atlas=EngravedWarriorArt.render(sheet,256,128);
        check(atlas.getWidth()==1024&&atlas.getHeight()==512,"native 4x atlas");
        for(int row=0;row<8;row++)for(int col=0;col<21;col++){
            int[] p=frame(atlas,col,row);int count=0;for(int x:p)if((x>>>24)>0)count++;
            check(count>80,"occupied frame "+row+":"+col);
        }
        check(!Arrays.equals(frame(atlas,0,0),frame(atlas,2,0)),"walk pose differs");
        check(!Arrays.equals(frame(atlas,13,0),frame(atlas,14,0)),"attack pose differs");
        check(!Arrays.equals(frame(atlas,0,0),frame(atlas,0,4)),"tier palette differs");
        int first=60,last=-1;for(int y=0;y<60;y++)for(int x=0;x<48;x++)if((atlas.getRGB(x,y)>>>24)>170){first=Math.min(first,y);last=Math.max(last,y);}
        check(last-first>=50&&last>=56,"standing silhouette fills frame and anchors to ground");
        for(int y=0;y<512;y++)for(int x=1008;x<1024;x++)check(atlas.getRGB(x,y)==0,"right padding clear");
        for(int y=480;y<512;y++)for(int x=0;x<1008;x++)check(atlas.getRGB(x,y)==0,"bottom padding clear");
        check(Arrays.equals(pixels(atlas),pixels(EngravedWarriorArt.render(sheet,256,128))),"deterministic output");
        try{EngravedWarriorArt.render(new BufferedImage(10,10,2),256,128);throw new AssertionError("invalid sheet accepted");}catch(IllegalArgumentException expected){checks++;}
        if(args.length>1){
            java.nio.file.Path root=java.nio.file.Files.createTempDirectory("abyss-engraved-test");
            java.nio.file.Path src=root.resolve("assets"),dest=root.resolve("output");
            java.nio.file.Files.createDirectories(src.resolve("sprites"));
            java.nio.file.Files.createDirectories(src.resolve("abyss_source"));
            java.nio.file.Files.copy(new File(args[0]).toPath(),src.resolve("abyss_source/warrior_poses.png"));
            ImageIO.write(new BufferedImage(256,128,BufferedImage.TYPE_INT_ARGB),"png",src.resolve("sprites/warrior.png").toFile());
            check(AbyssArt.generate(src,dest)==1,"one original replacement");
            BufferedImage actual=ImageIO.read(dest.resolve("abyss_hd/sprites/warrior.png.png").toFile());
            check(Arrays.equals(pixels(actual),pixels(atlas)),"generator uses authored pose pixels");
            check(java.nio.file.Files.readString(dest.resolve("abyss-art-inventory.tsv")).contains("sprites/warrior.png\tengraved_original"),"inventory status");
        }
        System.out.println("OriginalSpriteArtTest: "+checks+" checks passed");
    }
}
