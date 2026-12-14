/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;
/** Compares the actual native item declarations to the authored raster table. */
public final class ItemCoverageContractTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args)throws Exception{
  Path root=Paths.get(args[0]);
  String source=Files.readString(root.resolve("sprites/ItemSpriteSheet.java"));
  String main=source.substring(0,source.indexOf("public static class Icons"));
  Map<String,Integer> values=new HashMap<>();
  Set<Integer> named=new TreeSet<>();
  Map<Integer,int[]> rects=new TreeMap<>();
  Matcher m=Pattern.compile("(private|public)\\s+static\\s+final\\s+int\\s+([A-Z][A-Z_0-9]*)\\s*=\\s*([^;]+);").matcher(main);
  while(m.find()){
   String name=m.group(2),expr=m.group(3).trim();
   Matcher xy=Pattern.compile("xy\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)").matcher(expr);
   Matcher offset=Pattern.compile("([A-Z][A-Z_0-9]*)\\s*\\+\\s*(\\d+)").matcher(expr);
   Integer id=null;
   if(xy.matches())id=Integer.parseInt(xy.group(1))-1+16*(Integer.parseInt(xy.group(2))-1);
   else if(offset.matches()&&values.containsKey(offset.group(1)))id=values.get(offset.group(1))+Integer.parseInt(offset.group(2));
   else if(expr.matches("\\d+"))id=Integer.valueOf(expr);
   if(id!=null){values.put(name,id);if(m.group(1).equals("public")&&!name.equals("SIZE")&&!name.startsWith("ABYSS_"))named.add(id);}
   else if(m.group(1).equals("public"))check(name.equals("ABYSS_FORGE_ARMOR"),"unparsed public item "+name);
  }
  m=Pattern.compile("for\\s*\\(int i = ([A-Z_]+); i < \\1\\+(\\d+); i\\+\\+\\)\\s*assignItemRect\\(i,\\s*(\\d+),\\s*(\\d+)\\)").matcher(main);
  while(m.find())for(int i=0;i<Integer.parseInt(m.group(2));i++)rects.put(values.get(m.group(1))+i,new int[]{Integer.parseInt(m.group(3)),Integer.parseInt(m.group(4))});
  m=Pattern.compile("assignItemRect\\(\\s*([A-Z][A-Z_0-9]*)\\s*,\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)").matcher(main);
  while(m.find())rects.put(values.get(m.group(1)),new int[]{Integer.parseInt(m.group(2)),Integer.parseInt(m.group(3))});
  check(named.size()==359,"native named count");
  check(named.equals(RelicInventoryArt.slots()),"native names and authored slots differ");
  for(int id:named)check(Arrays.equals(rects.get(id),RelicInventoryArt.rect(id)),"native rectangle "+id);
  check(!named.contains(47)&&!rects.containsKey(47),"reserved slot 47");
  check(values.get("ABYSS_TRAP_UNKNOWN")==503&&values.get("ABYSS_TRAP_IDENTIFIED")==506,"fork slot starts");
  // Scan literal call sites, not a proof of absence of runtime/dynamic accesses.
  Pattern direct=Pattern.compile("(?:new\\s+ItemSprite\\s*\\(\\s*47\\b|\\bimage\\s*=\\s*47\\b|\\bview\\s*\\(\\s*47\\s*,|ItemSpriteSheet\\.film\\.get\\s*\\(\\s*47\\s*\\)|CONTAINERS\\s*\\+\\s*15\\b)");
  int hits=0,files=0;
  try(Stream<Path> stream=Files.walk(root)){
   for(Path p:stream.filter(f->f.toString().endsWith(".java")).sorted().collect(Collectors.toList())){
    files++;String s=Files.readString(p);
    Matcher hit=direct.matcher(s);
    while(hit.find()){hits++;System.out.println("Reserved 47 candidate: "+root.relativize(p)+": "+hit.group());}
   }
  }
  System.out.println("ItemCoverageContractTest: "+n+" checks; 359 native items; "+files+" Java files scanned; literal slot 47 candidates="+hits+" (dynamic accesses not proven absent)");
 }
}
