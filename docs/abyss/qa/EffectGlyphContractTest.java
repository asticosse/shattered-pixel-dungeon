/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
public final class EffectGlyphContractTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args)throws Exception{
  Path root=Paths.get(args[0]);String item=Files.readString(root.resolve("sprites/ItemSpriteSheet.java"));
  item=item.substring(item.indexOf("public static class Icons"));
  Map<String,Integer> bases=new HashMap<>(),ids=new HashMap<>();
  Matcher m=Pattern.compile("private\\s+static\\s+final\\s+int\\s+([A-Z_]+)\\s*=\\s*xy\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)").matcher(item);
  while(m.find())bases.put(m.group(1),Integer.parseInt(m.group(2))-1+16*(Integer.parseInt(m.group(3))-1));
  m=Pattern.compile("public\\s+static\\s+final\\s+int\\s+([A-Z_]+)\\s*=\\s*([A-Z_]+)\\s*\\+\\s*(\\d+)").matcher(item);
  while(m.find())ids.put(m.group(1),bases.get(m.group(2))+Integer.parseInt(m.group(3)));
  check(ids.size()==60&&RemainingEffectArt.ITEM_NAMES.length==60,"60 item icon declarations");
  Map<String,int[]> rects=new HashMap<>();
  m=Pattern.compile("assignIconRect\\(\\s*([A-Z_]+)\\s*,\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)").matcher(item);
  while(m.find())rects.put(m.group(1),new int[]{Integer.parseInt(m.group(2)),Integer.parseInt(m.group(3))});
  for(int j=0;j<60;j++){
   String name=RemainingEffectArt.ITEM_NAMES[j];int id=RemainingEffectArt.BASE[j/12]+j%12;
   check(Objects.equals(ids.get(name),id),"item name/index "+name);
   check(Arrays.equals(rects.get(name),RemainingEffectArt.DIMS[j]),"native item icon UV "+name);
  }
  String text=Files.readString(root.resolve("effects/FloatingText.java"));Map<String,Integer> ti=new HashMap<>();
  m=Pattern.compile("public\\s+static\\s+int\\s+([A-Z_]+)\\s*=\\s*(-?\\d+)").matcher(text);
  while(m.find())ti.put(m.group(1),Integer.parseInt(m.group(2)));
  check(ti.size()==47,"46 text declarations plus sentinel");
  check(Objects.equals(ti.get("NO_ICON"),-1),"sentinel");
  for(int j=0;j<RemainingEffectArt.TEXT_NAMES.length;j++)check(Objects.equals(ti.get(RemainingEffectArt.TEXT_NAMES[j]),RemainingEffectArt.TEXT_IDS[j]),"direct effect "+j);
  for(int j=0;j<RemainingEffectArt.HIT_NAMES.length;j++)check(Objects.equals(ti.get(RemainingEffectArt.HIT_NAMES[j]),36+j)&&RemainingEffectArt.used(1,54+j),"hit and piercing "+j);
  for(int j=0;j<RemainingEffectArt.MISS_NAMES.length;j++)check(Objects.equals(ti.get(RemainingEffectArt.MISS_NAMES[j]),72+j),"miss "+j);
  check(RemainingEffectArt.TEXT_MOTIFS.charAt(RemainingEffectArt.text(3))=='p',"pick");
  check(RemainingEffectArt.TEXT_MOTIFS.charAt(RemainingEffectArt.text(7))=='Z',"shock");
  check(RemainingEffectArt.TEXT_MOTIFS.charAt(RemainingEffectArt.text(8))=='f',"frost");
  check(RemainingEffectArt.TEXT_MOTIFS.charAt(RemainingEffectArt.text(9))=='d',"water");
  check(RemainingEffectArt.TEXT_MOTIFS.charAt(RemainingEffectArt.text(23))=='c',"currency");
  System.out.println("EffectGlyphContractTest: "+n+" checks; 60 item names/UVs and 46 direct/hit/miss declarations plus piercing variants");
 }
}
