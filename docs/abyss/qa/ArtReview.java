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

        String[] scenes={"sewers","prison","caves","city","halls"};
        int[][] centers={{180,485},{190,402,400},{340,625,400},{275,485,400},{145,400,400}};
        Path splashReview=out.resolve("regional-splashes");Files.createDirectories(splashReview);
        for(int i=0;i<scenes.length;i++){
            String file="splashes/"+scenes[i]+".jpg";
            BufferedImage old=read(source.resolve(file)),img=read(gen.resolve(file+".png"));
            if(img.getWidth()!=800||img.getHeight()!=450)throw new IllegalStateException(file);
            BufferedImage sheet=new BufferedImage(1620,940,BufferedImage.TYPE_INT_RGB);
            Graphics2D sg=sheet.createGraphics();sg.setColor(new Color(26,29,35));sg.fillRect(0,0,1620,940);sg.setColor(Color.WHITE);
            sg.drawString("Original / generated (800 x 450)",10,16);
            sg.drawImage(old,10,24,null);sg.drawImage(img,810,24,null);
            int k=0;
            for(int center:centers[i]){
                int width=225,left=Math.max(0,Math.min(800-width,center-width/2)),dx=10+450*k++;
                sg.drawString("Portrait crop x="+center+" (225 x 450)",dx,486);
                sg.drawImage(old,dx,490,dx+width,940,left,0,left+width,450,null);
                sg.drawImage(img,dx+width,490,dx+2*width,940,left,0,left+width,450,null);
            }
            sg.dispose();ImageIO.write(sheet,"png",splashReview.resolve(scenes[i]+".png").toFile());
        }
        String[] heroes={"warrior","mage","rogue","huntress","duelist","cleric","abyss_artificer"};
        Path portraitReview=out.resolve("hero-portraits");Files.createDirectories(portraitReview);
        for(String hero:heroes){
            boolean artificer=hero.equals("abyss_artificer");String file="splashes/"+hero+(artificer?".png":".jpg");
            BufferedImage img=read(artificer?gen.getParent().resolve(file):gen.resolve(file+".png"));
            if(img.getWidth()!=800||img.getHeight()!=450)throw new IllegalStateException(file);
            BufferedImage sheet=new BufferedImage(1600,480,BufferedImage.TYPE_INT_RGB);
            Graphics2D sg=sheet.createGraphics();sg.setColor(new Color(26,29,35));sg.fillRect(0,0,1600,480);sg.setColor(Color.WHITE);
            if(!artificer){sg.drawString("Original",10,18);sg.drawImage(read(source.resolve(file)),0,30,null);}
            else sg.drawString("Artificier: no upstream portrait",10,18);
            sg.drawString("Generated",810,18);sg.drawImage(img,800,30,null);sg.dispose();
            ImageIO.write(sheet,"png",portraitReview.resolve(hero+".png").toFile());
        }
        long authored=Files.readAllLines(gen.getParent().resolve("abyss-art-inventory.tsv")).stream().filter(s->s.endsWith("\tauthored_regional_splash")).count();
        if(authored!=5)throw new IllegalStateException("M1 manifest: "+authored);

        // M2: every door state and neighbour variant, wall/floor joins and regional structures.
        Path structureReview=out.resolve("regional-structures");Files.createDirectories(structureReview);
        int[] structures={56,57,58,59,112,113,114,115,224,225,226,227,228,229,116,88,89,90,91,208,209,210,211,212,213,214,215,216,217,218,219,220,221,222,223,74,75,130,131,242,243};
        for(String region:regions){
            String file="environment/tiles_"+region+".png";BufferedImage old=read(source.resolve(file)),img=read(gen.resolve(file+".png"));
            BufferedImage sheet=new BufferedImage(1056,6*150,BufferedImage.TYPE_INT_RGB);Graphics2D sg=sheet.createGraphics();sg.setColor(new Color(26,29,35));sg.fillRect(0,0,sheet.getWidth(),sheet.getHeight());sg.setColor(Color.WHITE);
            for(int i=0;i<structures.length;i++){int t=structures[i],x=t%16,y=t/16,dx=8+(i%12)*87,dy=(i/12)*150;sg.drawString("slot "+t,dx,dy+14);sg.drawImage(old,dx,dy+18,dx+64,dy+82,x*16,y*16,x*16+16,y*16+16,null);sg.drawImage(img,dx,dy+84,dx+64,dy+148,x*64,y*64,x*64+64,y*64+64,null);}
            int[] floors={0,6,12,4,10,48,49,52,53,80,81,82};
            for(int i=0;i<floors.length;i++){int t=floors[i],x=t%16,y=t/16,dx=8+i*87;sg.drawString("join "+t,dx,610);sg.drawImage(old,dx,618,dx+64,682,x*16,y*16,x*16+16,y*16+16,null);sg.drawImage(img,dx,684,dx+64,748,x*64,y*64,x*64+64,y*64+64,null);}
            sg.dispose();ImageIO.write(sheet,"png",structureReview.resolve(region+".png").toFile());
        }
        Path waterReview=out.resolve("water-joins");Files.createDirectories(waterReview);
        for(int i=0;i<5;i++){
            String file="environment/water"+i+".png";BufferedImage old=read(source.resolve(file)),img=read(gen.resolve(file+".png"));int w=img.getWidth(),h=img.getHeight();
            BufferedImage sheet=new BufferedImage(w*6,h*3+22,BufferedImage.TYPE_INT_RGB);Graphics2D sg=sheet.createGraphics();sg.setColor(new Color(26,29,35));sg.fillRect(0,0,sheet.getWidth(),sheet.getHeight());sg.setColor(Color.WHITE);sg.drawString("Original / generated (3 x 3 repeat)",2,15);
            for(int y=0;y<3;y++)for(int x=0;x<3;x++){sg.drawImage(old,x*w,22+y*h,w,h,null);sg.drawImage(img,(x+3)*w,22+y*h,null);}
            sg.dispose();ImageIO.write(sheet,"png",waterReview.resolve("water"+i+".png").toFile());
        }
        // M3a: full native title atlases, at the same scale on a neutral backdrop.
        Path titleReview=out.resolve("title-scenery");Files.createDirectories(titleReview);
        for(String name:new String[]{"archs","back_clusters","front_small","mid_mixed"}){
            String file="splashes/title/"+name+".png";BufferedImage old=read(source.resolve(file)),img=read(gen.resolve(file+".png"));int w=old.getWidth(),h=old.getHeight();
            if(img.getWidth()!=w||img.getHeight()!=h)throw new IllegalStateException(file);
            BufferedImage sheet=new BufferedImage(w*2,h+24,BufferedImage.TYPE_INT_RGB);Graphics2D sg=sheet.createGraphics();sg.setColor(new Color(26,29,35));sg.fillRect(0,0,w*2,h+24);sg.setColor(Color.WHITE);sg.drawString("Original / generated (native frame coordinates)",8,17);sg.drawImage(old,0,24,null);sg.drawImage(img,w,24,null);sg.dispose();ImageIO.write(sheet,"png",titleReview.resolve(name+".png").toFile());
        }
        Files.copy(gen.getParent().resolve("abyss-art-inventory.tsv"),out.resolve("inventory.tsv"),StandardCopyOption.REPLACE_EXISTING);
    }
}
