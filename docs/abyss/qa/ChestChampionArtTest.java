import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
public final class ChestChampionArtTest {
    static int checks;
    static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        Path atlas=Paths.get(args[0],"sprites/abyss_chest_champion.png");
        check(Files.isRegularFile(atlas),"dedicated chest champion atlas absent");
        BufferedImage im=ImageIO.read(atlas.toFile());
        check(im!=null&&im.getWidth()==384&&im.getHeight()==48,"8 native 48x48 frames");
        Set<Integer> hashes=new HashSet<>();int first=0,last=0;
        for(int f=0;f<8;f++){
            int[] p=im.getRGB(f*48,0,48,48,null,0,48);
            check(hashes.add(Arrays.hashCode(p)),"duplicate frame "+f);
            int visible=0;for(int c:p)if((c>>>24)>0)visible++;
            check(visible>40&&visible<48*48*0.85,"sprite coverage "+f);
            if(f==0)first=visible;if(f==7)last=visible;
            for(int i=0;i<48;i++)check((p[i]>>>24)==0&&(p[47*48+i]>>>24)==0&&(p[i*48]>>>24)==0&&(p[i*48+47]>>>24)==0,"frame border "+f);
        }
        check(last<first,"death contracts");
        Path src=Paths.get(args[1]);
        String elite=Files.readString(src.resolve("abyss/events/ChestElite.java"));
        String sprite=Files.readString(src.resolve("sprites/AbyssInvaderSprite.java"));
        check(elite.contains("spriteClass=AbyssInvaderSprite.ChestChampion.class;"),"elite uses own sprite");
        check(sprite.contains("super(ActorArt.CHEST_CHAMPION_ATLAS,0)"),"dedicated atlas routed");
        check(sprite.contains("super(6)"),"arena champion unchanged");
        System.out.println("ChestChampionArtTest: "+checks+" checks passed");
    }
}
