import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
/** Contact sheets of actual installed textures, not simulated in-game screenshots. */
public final class ArtReview{
    static BufferedImage read(Path p)throws Exception{return ImageIO.read(p.toFile());}
    public static void main(String[] args)throws Exception{
        Path source=Paths.get(args[0]),gen=Paths.get(args[1]).resolve("abyss_hd"),out=Paths.get(args[2]);
        Files.createDirectories(out);
        String[] regions={"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"};
        BufferedImage wall=new BufferedImage(1024,7*160,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=wall.createGraphics();g.setColor(new Color(26,29,35));g.fillRect(0,0,wall.getWidth(),wall.getHeight());g.setFont(new Font("SansSerif",Font.PLAIN,14));g.setColor(Color.WHITE);
        int[] slots={0,6,12,48,52,80,81,82,83,96,144,192};
        for(int r=0;r<regions.length;r++){
            String f="environment/tiles_"+regions[r]+".png";
            BufferedImage old=read(source.resolve(f)),n=read(gen.resolve(f+".png"));
            g.setColor(Color.WHITE);g.drawString(regions[r]+"   original above / generated below",8,r*160+16);
            for(int k=0;k<slots.length;k++){
                int slot=slots[k],sx=slot%16,sy=slot/16,dx=8+k*84,dy=r*160+24;
                g.drawImage(old,dx,dy,dx+64,dy+64,sx*16,sy*16,sx*16+16,sy*16+16,null);
                g.drawImage(n,dx,dy+68,dx+64,dy+132,sx*64,sy*64,sx*64+64,sy*64+64,null);
            }
        }
        g.dispose();ImageIO.write(wall,"png",out.resolve("regional-masonry.png").toFile());
        int[] props={16,17,18,19,20,50,56,57,58,59,64,65,66,72,73,112,113,114,115,128,129,224};
        BufferedImage architecture=new BufferedImage(1024,7*310,BufferedImage.TYPE_INT_RGB);
        g=architecture.createGraphics();g.setColor(new Color(26,29,35));g.fillRect(0,0,architecture.getWidth(),architecture.getHeight());g.setFont(new Font("SansSerif",Font.PLAIN,14));
        for(int r=0;r<regions.length;r++){
            String f="environment/tiles_"+regions[r]+".png";BufferedImage old=read(source.resolve(f)),img=read(gen.resolve(f+".png"));
            g.setColor(Color.WHITE);g.drawString(regions[r]+"   original above / generated below",8,r*310+16);
            for(int k=0;k<props.length;k++){int slot=props[k],sx=slot%16,sy=slot/16,dx=8+(k%11)*84,dy=r*310+24+(k/11)*140;
                g.drawImage(old,dx,dy,dx+64,dy+64,sx*16,sy*16,sx*16+16,sy*16+16,null);
                g.drawImage(img,dx,dy+68,dx+64,dy+132,sx*64,sy*64,sx*64+64,sy*64+64,null);
            }
        }
        g.dispose();ImageIO.write(architecture,"png",out.resolve("regional-architecture.png").toFile());
        for(String file:new String[]{"terrain_features.png","raised_terrain.png"})ImageIO.write(read(gen.resolve("environment/"+file+".png")),"png",out.resolve(file).toFile());
        ImageIO.write(read(gen.resolve("sprites/items.png.png")),"png",out.resolve("items-hd.png").toFile());
        ImageIO.write(read(gen.resolve("sprites/mimic.png.png")),"png",out.resolve("mimic-hd.png").toFile());
        Path specials=gen.resolve("environment/custom_tiles");
        Path reviewSpecial=out.resolve("special-rooms");Files.createDirectories(reviewSpecial);
        try(var stream=Files.list(specials)){
            for(Path file:stream.filter(Files::isRegularFile).sorted().toArray(Path[]::new))
                Files.copy(file,reviewSpecial.resolve(file.getFileName()),StandardCopyOption.REPLACE_EXISTING);
        }
        Files.copy(gen.getParent().resolve("abyss-art-inventory.tsv"),out.resolve("inventory.tsv"),StandardCopyOption.REPLACE_EXISTING);
    }
}
