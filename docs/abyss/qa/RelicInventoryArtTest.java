import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
public final class RelicInventoryArtTest{
    static int n;
    static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    public static void main(String[] args)throws Exception{
        Path root=Paths.get(args[0]);
        BufferedImage src=ImageIO.read(root.resolve("sprites/items.png").toFile()),towers=ImageIO.read(root.resolve("sprites/abyss_towers.png").toFile());
        int[] before=src.getRGB(0,0,256,512,null,0,256);
        BufferedImage old=AbyssArt.transform(src,"sprites/items.png");
        TrapInventoryArt.install(src,old,towers);
        BufferedImage out=RelicInventoryArt.render(src,old);
        check(out.getWidth()==1024&&out.getHeight()==2048,"4x UV dimensions");
        check(Arrays.equals(before,src.getRGB(0,0,256,512,null,0,256)),"source immutable");
        Set<Integer> hashes=new HashSet<>();
        for(int slot:RelicInventoryArt.slots()){
            int[] rect=RelicInventoryArt.rect(slot);int x=slot%16*64,y=slot/16*64;
            int count=0;
            for(int j=0;j<64;j++)for(int i=0;i<64;i++){
                int c=out.getRGB(x+i,y+j);
                if(i>=rect[0]*4||j>=rect[1]*4)check(c==0,"UV safe "+slot);
                if((c>>>24)>0)count++;
            }
            check(count>50,"visible "+slot);
            check(Arrays.equals(out.getRGB(x,y,rect[0]*4,rect[1]*4,null,0,rect[0]*4),
                RelicInventoryArt.frame(slot,rect[0]*4,rect[1]*4).getRGB(0,0,rect[0]*4,rect[1]*4,null,0,rect[0]*4)),"deterministic "+slot);
            hashes.add(Arrays.hashCode(out.getRGB(x,y,64,64,null,0,64)));
        }
        check(hashes.size()>=RelicInventoryArt.slots().size()*0.8,"distinct authored slots");
        for(int y=0;y<2048;y++)for(int x=0;x<1024;x++){
            int slot=y/64*16+x/64;
            if(!RelicInventoryArt.slots().contains(slot))check(out.getRGB(x,y)==old.getRGB(x/2,y/2),"unowned and custom slots preserved");
        }
        BufferedImage mimic=RelicInventoryArt.mimic(ImageIO.read(root.resolve("sprites/mimic.png").toFile()));
        for(int v=0;v<4;v++)check(Arrays.equals(mimic.getRGB(0,v*64+4,64,56,null,0,64),
            out.getRGB((36+v)%16*64,(36+v)/16*64,64,56,null,0,64)),"hidden mimic chest match");
        ArrayList<Integer> untouched=new ArrayList<>();
        for(int slot=0;slot<512;slot++){
            if(RelicInventoryArt.slots().contains(slot)||slot>=503&&slot<=510)continue;
            int x=slot%16*16,y=slot/16*16;
            if(Arrays.stream(src.getRGB(x,y,16,16,null,0,16)).anyMatch(c->(c>>>24)>0))untouched.add(slot);
        }
        System.out.println("Occupied upstream slots still derived: "+untouched);
        System.out.println("RelicInventoryArtTest: "+n+" checks passed; "+RelicInventoryArt.slots().size()+" authored slots");
    }
}
