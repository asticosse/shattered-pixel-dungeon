import java.nio.file.*;
import javax.imageio.ImageIO;
public class RiftArtInstallTest {
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("abyss-rift-art"),source=root.resolve("source"),dest=root.resolve("output");
  Files.createDirectories(source.resolve("abyss_source"));Files.createDirectories(source.resolve("environment"));
  Files.copy(Paths.get(args[0],"environment/tiles_caves_crystal.png"),source.resolve("environment/tiles_caves_crystal.png"));
  Files.writeString(source.resolve("abyss_source/rift.design"),"test");
  if(AbyssArt.generate(source,dest)!=3)throw new AssertionError("independent rift pack");
  String manifest=Files.readString(dest.resolve("abyss-art-inventory.tsv"));
  for(String name:new String[]{RiftTerrainArt.TERRAIN,RiftTerrainArt.WATER}){
   var logical=ImageIO.read(dest.resolve(name).toFile());
   var hd=ImageIO.read(dest.resolve("abyss_hd").resolve(name+".png").toFile());
   if(logical.getWidth()*(long)4!=hd.getWidth()||logical.getHeight()*(long)4!=hd.getHeight())throw new AssertionError("texture dimensions "+name);
   if(!manifest.contains(name+"\tbespoke_rift_material"))throw new AssertionError("manifest "+name);
  }
  System.out.println("RiftArtInstallTest: 5 checks passed");
 }
}
