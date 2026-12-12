import java.awt.image.BufferedImage;
import java.util.Arrays;

public class OriginalSpriteArtTest {
    static int checks;
    static void check(boolean b,String m){checks++;if(!b)throw new AssertionError(m);}
    static BufferedImage source(int color){
        BufferedImage img=new BufferedImage(256,128,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<15;y++)for(int x=0;x<12*21;x++)img.setRGB(x,y,color);
        return img;
    }
    static int[] pixels(BufferedImage i){return i.getRGB(0,0,i.getWidth(),i.getHeight(),null,0,i.getWidth());}
    static boolean frame(BufferedImage i,int x,int y,int w,int h){for(int j=y;j<y+h;j++)for(int k=x;k<x+w;k++)if((i.getRGB(k,j)>>>24)>0)return true;return false;}
    public static void main(String[] args) throws Exception {
        BufferedImage src=source(0xff32ff00), alt=source(0xffe000f0);
        String[] classes={"warrior","mage","rogue","huntress","duelist","cleric"};
        int[][] portraits=new int[6][];
        for(int k=0;k<classes.length;k++){
            String p="sprites/"+classes[k]+".png";
            check(OriginalSpriteArt.supports(p),"class");
            BufferedImage img=OriginalSpriteArt.render(src,p);
            check(img.getWidth()==768&&img.getHeight()==384,"atlas dimensions");
            check(Arrays.equals(pixels(img),pixels(OriginalSpriteArt.render(alt,p))),"no source RGB dependency");
            for(int i=0;i<21;i++)check(frame(img,i*36,0,36,45),"frame "+i);
            check(!frame(img,0,45,768,339),"unused armor row stays empty");
            int[] idle=img.getRGB(0,0,36,45,null,0,36),run=img.getRGB(3*36,0,36,45,null,0,36);
            check(!Arrays.equals(idle,run),"run differs");
            portraits[k]=idle;
            for(int j=0;j<k;j++)check(!Arrays.equals(portraits[j],idle),"distinct class");
        }
        String[] mobs={"rat","gnoll","crab","snake","slime","swarm","goo","skeleton","thief","bat","spinner","gnoll_guard","gnoll_sapper","gnoll_geomancer"};
        for(String mob:mobs){
            String p="sprites/"+mob+".png";check(OriginalSpriteArt.supports(p),"mob");
            BufferedImage i=new BufferedImage(256,64,BufferedImage.TYPE_INT_ARGB);i.setRGB(1,1,0xffffffff);
            BufferedImage o=OriginalSpriteArt.render(i,p);
            check(o.getWidth()==768&&o.getHeight()==192,"mob dimensions");
            check(frame(o,0,0,60,48),"mob drawn");
            check(!frame(o,60,0,708,192),"only occupied slots");
        }
        check(!OriginalSpriteArt.supports("sprites/items.png"),"unredrawn atlas not claimed");
        check(!OriginalSpriteArt.supports("sprites/abyss_actors.png"),"existing original excluded");
        java.nio.file.Path root=java.nio.file.Files.createTempDirectory("abyss-original-art");
        java.nio.file.Path assets=root.resolve("assets"), output=root.resolve("output");
        java.nio.file.Files.createDirectories(assets.resolve("sprites"));
        javax.imageio.ImageIO.write(src,"png",assets.resolve("sprites/warrior.png").toFile());
        check(AbyssArt.generate(assets,output)==1,"one generated asset");
        BufferedImage actual=javax.imageio.ImageIO.read(output.resolve("abyss_hd/sprites/warrior.png.png").toFile());
        check(Arrays.equals(pixels(actual),pixels(OriginalSpriteArt.render(src,"sprites/warrior.png"))),"actual build uses original art");
        check(java.nio.file.Files.readString(output.resolve("abyss-art-inventory.tsv")).contains("sprites/warrior.png\toriginal_redraw"),"manifest original status");
        System.out.println("OriginalSpriteArtTest: "+checks+" checks passed");
    }
}
