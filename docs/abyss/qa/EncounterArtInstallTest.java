import java.nio.file.*;
import javax.imageio.ImageIO;
public class EncounterArtInstallTest {
 public static void main(String[] args)throws Exception{
  Path root=Files.createTempDirectory("abyss-encounter-art"),source=root.resolve("source"),dest=root.resolve("output");
  Files.createDirectories(source.resolve("abyss_source"));
  Files.writeString(source.resolve("abyss_source/encounters.design"),"test");
  if(AbyssArt.generate(source,dest)!=4)throw new AssertionError("encounter pack must be independent of artificer assets");
  var shrine=ImageIO.read(dest.resolve("sprites/abyss_encounter_shrines.png").toFile());
  var runes=ImageIO.read(dest.resolve("sprites/abyss_encounter_runes.png").toFile());
  if(shrine.getWidth()!=144||shrine.getHeight()!=96||runes.getWidth()!=288||runes.getHeight()!=96)throw new AssertionError("atlas sizes");
  var merchant=ImageIO.read(dest.resolve("sprites/abyss_spectral_merchant.png").toFile());
  if(merchant.getWidth()!=96||merchant.getHeight()!=48)throw new AssertionError("merchant atlas size");
  var treasure=ImageIO.read(dest.resolve("sprites/abyss_treasure_markers.png").toFile());
  if(treasure.getWidth()!=144||treasure.getHeight()!=48)throw new AssertionError("treasure atlas size");
  String manifest=Files.readString(dest.resolve("abyss-art-inventory.tsv"));
  if(!manifest.contains("bespoke_encounter_shrines")||!manifest.contains("bespoke_physical_runes")||!manifest.contains("bespoke_spectral_merchant")||!manifest.contains("bespoke_treasure_markers"))throw new AssertionError("manifest");
  if(Files.exists(dest.resolve("sprites/abyss_artificer.png")))throw new AssertionError("unrelated pack generated");
  System.out.println("EncounterArtInstallTest: 6 checks passed");
 }
}
