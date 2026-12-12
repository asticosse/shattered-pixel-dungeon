import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.Arrays;

public class AbyssArtTest {
    static int checks;
    static void check(boolean ok, String message) { checks++; if (!ok) throw new AssertionError(message); }
    public static void main(String[] args) throws Exception {
        check(AbyssArt.eligible("sprites/warrior.png"), "hero");
        check(AbyssArt.eligible("sprites/items.png"), "items");
        check(AbyssArt.eligible("environment/tiles_halls.png"), "biome");
        check(AbyssArt.eligible("interfaces/chrome.png"), "UI");
        check(AbyssArt.eligible("effects/effects.png"), "FX");
        check(AbyssArt.eligible("splashes/mage.jpg"), "illustration");
        check(!AbyssArt.eligible("sprites/abyss_actors.png"), "bespoke actor");
        check(!AbyssArt.eligible("environment/wall_blocking.png"), "mask");
        check(!AbyssArt.eligible("fonts/pixel_font.png"), "font");
        check(!AbyssArt.eligible("interfaces/shadow.png"), "shadow");
        BufferedImage in = new BufferedImage(4,4,BufferedImage.TYPE_INT_ARGB);
        in.setRGB(1,1,0xffac9068); in.setRGB(2,1,0xffac9068);
        in.setRGB(1,2,0xffac9068); in.setRGB(2,2,0x80607080);
        BufferedImage out = AbyssArt.transform(in,"sprites/items.png");
        check(out.getWidth()==8 && out.getHeight()==8,"HD dimensions");
        check(in.getRGB(1,1)==0xffac9068,"source unchanged");
        for(int y=0;y<4;y++) for(int x=0;x<4;x++) for(int v=0;v<2;v++) for(int u=0;u<2;u++) {
            int a=in.getRGB(x,y)>>>24, b=out.getRGB(2*x+u,2*y+v)>>>24;
            check(a==0?b==0:a==255?b>=190:b==a,"alpha safety");
        }
        check(out.getRGB(2,2)!=in.getRGB(1,1),"palette modified");
        check(Arrays.equals(out.getRGB(0,0,8,8,null,0,8),AbyssArt.transform(in,"sprites/items.png").getRGB(0,0,8,8,null,0,8)),"deterministic");
        BufferedImage big=new BufferedImage(1025,1,BufferedImage.TYPE_INT_ARGB);
        check(AbyssArt.transform(big,"sprites/items.png").getWidth()==1025,"size limit");
        Path dir=Files.createTempDirectory("abyss-art-test"), source=dir.resolve("source"), dest=dir.resolve("output");
        Files.createDirectories(source.resolve("sprites")); Files.createDirectories(source.resolve("fonts"));
        ImageIO.write(in,"png",source.resolve("sprites/items.png").toFile());
        ImageIO.write(in,"png",source.resolve("fonts/pixel_font.png").toFile());
        byte[] before=Files.readAllBytes(source.resolve("sprites/items.png"));
        check(AbyssArt.generate(source,dest)==1,"file count");
        check(Files.isRegularFile(dest.resolve("abyss_hd/sprites/items.png.png")),"render asset path");
        check(!Files.exists(dest.resolve("abyss_hd/fonts/pixel_font.png.png")),"protected font excluded");
        check(Arrays.equals(before,Files.readAllBytes(source.resolve("sprites/items.png"))),"source bytes unchanged");
        System.out.println("AbyssArtTest: "+checks+" checks passed");
    }
}
