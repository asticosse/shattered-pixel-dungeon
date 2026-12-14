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
        Path actorReview=out.resolve("remaining-actors");Files.createDirectories(actorReview);
        for(String name:new String[]{"amulet","avatars","guardian","pylon","vault_boss_elemental","vault_tokens_door"}){
            String file="sprites/"+name+".png";BufferedImage old=read(source.resolve(file)),img=read(gen.resolve(file+".png"));
            InterfaceCoverageReview.sheet(actorReview,name,old,img,old.getWidth(),old.getHeight());
        }
        Path effectReview=out.resolve("remaining-effects");Files.createDirectories(effectReview);
        for(String file:new String[]{"sprites/item_icons.png","effects/text_icons.png","effects/fireball-short.png","effects/fireball-tall.png"}){
            BufferedImage old=read(source.resolve(file)),img=read(gen.resolve(file+".png"));
            InterfaceCoverageReview.sheet(effectReview,file.substring(file.lastIndexOf('/')+1,file.length()-4),old,img,old.getWidth(),old.getHeight());
        }
        InterfaceCoverageReview.write(source,gen,out.resolve("interface-coverage"));
        Files.copy(gen.getParent().resolve("abyss-art-inventory.tsv"),out.resolve("inventory.tsv"),StandardCopyOption.REPLACE_EXISTING);
        if(args.length==5){
            ActorCoverageReview.write(source,gen.getParent(),Paths.get(args[3]),Paths.get(args[4]),out.resolve("actor-review"));
            CohesionReview.write(source,gen.getParent(),Paths.get(args[3]),Paths.get(args[4]),out.resolve("cohesion-review"));
        }
    }
}

/** M3b: native-scale evidence and per-cell mapping to the real consumers.
 * Unreferenced cells are not assumed unused; no drawing is classified as original by the audit alone.
 */
final class InterfaceCoverageReview {
 static final String[] PATHS={"abyss_banners","arcs1","arcs2","badges","banners","change_icons","locked_badge","surface","chrome","status_pane","menu_pane","toolbar","boss_hp","talent_button","menu_button","radial_menu","buffs","large_buffs","hero_icons","talent_icons"};
 static final java.util.Set<Integer> AUTH_BUFF=java.util.Set.of(0,1,2,3,7,12,15,20,21,26,34,37,41,44,46,50);
 static final String HEADER="atlas\tid\tlogical_x\tlogical_y\tlogical_w\tlogical_h\tdeclaration\tstatus\toriginal_nontransparent\tgenerated_nontransparent";
 static String java(Path src,String path)throws Exception{return Files.readString(src.getParent().resolve("java/com/shatteredpixel/shatteredpixeldungeon").resolve(path));}
 static String strip(String s){return s.replaceAll("(?s)/\\*.*?\\*/","").replaceAll("(?m)//.*$","");}
 static java.util.Map<Integer,String> decls(String source,String start,String end,String pattern){
  int from=source.indexOf(start),to=source.indexOf(end,from+start.length());if(from<0||to<0)throw new IllegalArgumentException(start);
  String part=strip(source.substring(from+start.length(),to));
  java.util.Map<Integer,String> result=new java.util.TreeMap<>();java.util.regex.Matcher m=java.util.regex.Pattern.compile(pattern).matcher(part);
  while(m.find()){int id=Integer.parseInt(m.group(2));String name=m.group(1);if(name.startsWith("SIZE")||name.equals("SPELL_ACTION_OFFSET"))continue;result.merge(id,name,(a,b)->a+"|"+b);}return result;
 }
 static java.util.Map<Integer,String> constants(String source,String start,String end){return decls(source,start,end,"([A-Z][A-Z0-9_]+)\\s*=\\s*(\\d+)");}
 static java.util.Map<Integer,String> talent(String source){java.util.Map<Integer,String> m=decls(source,"public enum Talent {",";","([A-Z][A-Z0-9_]+)\\s*\\(\\s*(\\d+)");
  for(int id:new int[]{58,90,122,154,186,218,1020})m.put(id,"HEROIC_ENERGY_VARIANT");return m;}
 static java.util.Map<Integer,String> badges(String source){return decls(source,"public enum Badge {",";","([A-Z][A-Z0-9_]+)\\s*\\(\\s*(\\d+)");}
 static java.util.Map<Integer,String> changes(String source){
  int from=source.indexOf("public enum ChangeIcons {"),to=source.indexOf(';',from);String part=strip(source.substring(from+"public enum ChangeIcons {".length(),to));
  java.util.Map<Integer,String> m=new java.util.TreeMap<>();int i=0;for(String p:part.split(",")){String name=p.trim();if(name.isEmpty())continue;if(!name.matches("[A-Z][A-Z0-9_]+"))throw new IllegalArgumentException(name);m.put(i++,name);}return m;
 }
 static int nontransparent(BufferedImage b,int x,int y,int w,int h){int n=0;for(int yy=y;yy<y+h;yy++)for(int xx=x;xx<x+w;xx++)if((b.getRGB(xx,yy)>>>24)>0)n++;return n;}
 static void cells(java.util.List<String> rows,String name,BufferedImage old,BufferedImage img,int w,int h,int cell,java.util.Map<Integer,String> ids,java.util.function.IntFunction<String> classify){
  int cols=w/cell,cap=cols*(h/cell),scale=img.getWidth()/w;
  if(img.getWidth()!=w*scale||img.getHeight()!=h*scale||scale<1)throw new IllegalStateException(name);
  for(int id:ids.keySet())if(id<0||id>=cap)throw new IllegalStateException("Declared cell outside atlas: "+name+" "+id);
  for(int id=0;id<cap;id++){int x=id%cols*cell,y=id/cols*cell;String declaration=ids.getOrDefault(id,"-"),status=ids.containsKey(id)?classify.apply(id):"unreferenced_in_examined_consumer";
   int o=old==null?-1:nontransparent(old,x,y,cell,cell),n=nontransparent(img,x*scale,y*scale,cell*scale,cell*scale);
   if(ids.containsKey(id)&&n==0&&!status.equals("transparent_sentinel"))status+=":EMPTY_REVIEW";
   if(status.equals("transparent_sentinel")&&n!=0)status+=":NONEMPTY_REVIEW";
   rows.add(name+"\t"+id+"\t"+x+"\t"+y+"\t"+cell+"\t"+cell+"\t"+declaration+"\t"+status+"\t"+o+"\t"+n);
  }
 }
 static void sheet(Path out,String name,BufferedImage old,BufferedImage img,int w,int h)throws Exception{
  // Both logical size and a 2x view; the original and the generated asset are compared on the same backgrounds.
  BufferedImage b=new BufferedImage(w*3+12,h*3+50,BufferedImage.TYPE_INT_RGB);Graphics2D g=b.createGraphics();
  g.setColor(new Color(25,28,34));g.fillRect(0,0,b.getWidth(),b.getHeight());g.setColor(Color.WHITE);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  g.drawString("Original / generated: logical size",4,15);
  if(old!=null)g.drawImage(old,0,20,w,h,null);g.drawImage(img,w+6,20,w,h,null);
  g.drawString("Generated: enlarged 2x",4,h+39);g.drawImage(img,0,h+44,w*2,h*2,null);
  g.dispose();ImageIO.write(b,"png",out.resolve(name+".png").toFile());
 }
 static void write(Path src,Path gen,Path out)throws Exception{
  Files.createDirectories(out);java.util.List<String> rows=new java.util.ArrayList<>();rows.add(HEADER);
  java.util.Map<Integer,String> buff=constants(java(src,"ui/BuffIndicator.java"),"public class BuffIndicator","private static BuffIndicator");
  java.util.Map<Integer,String> hero=constants(java(src,"ui/HeroIcon.java"),"public class HeroIcon","private HeroIcon(");
  java.util.Map<Integer,String> tal=talent(java(src,"actors/hero/Talent.java"));
  java.util.Map<Integer,String> forge=new java.util.TreeMap<>();
  for(var e:new java.util.ArrayList<>(hero.entrySet()))if(e.getKey()>=1000){forge.put(e.getKey()-1000,e.getValue());hero.remove(e.getKey());}
  for(var e:new java.util.ArrayList<>(tal.entrySet()))if(e.getKey()>=1000){forge.put(e.getKey()-1000,e.getValue());tal.remove(e.getKey());}
  for(int id=40;id<=66;id++){String s=hero.get(id);if(s==null)throw new IllegalStateException("spell "+id);hero.put(id+32,s+"_ACTION");}
  if(buff.size()!=87||hero.size()!=93||tal.size()!=166||forge.size()!=26)throw new IllegalStateException("Review changed declarations: buff="+buff.size()+" hero="+hero.size()+" talent="+tal.size()+" forge="+forge.size());
  for(String name:PATHS){
   String p="interfaces/"+name+".png";BufferedImage old=ImageIO.read(src.resolve(p).toFile()),img=ImageIO.read(gen.resolve(p+".png").toFile());
   int w=old.getWidth(),h=old.getHeight();sheet(out,name,old,img,w,h);
   switch(name){
    case "buffs":case "large_buffs":cells(rows,name,old,img,w,h,name.equals("buffs")?7:16,buff,id->id==127?"transparent_sentinel":id>=0&&id<=85?"authored":"relief_only");break;
    case "hero_icons":cells(rows,name,old,img,w,h,16,hero,id->id==127?"transparent_sentinel":"authored");break;
    case "talent_icons":cells(rows,name,old,img,w,h,16,tal,id->"authored");break;
    case "badges":cells(rows,name,old,img,w,h,16,badges(java(src,"Badges.java")),id->"authored");break;
    case "change_icons":cells(rows,name,old,img,w,h,16,changes(java(src,"ui/changelist/ChangeIcons.java")),id->"retained_historical_art");break;
    default:rows.add(name+"\t-\t0\t0\t"+w+"\t"+h+"\tsee_M3_INTERFACE.md\t"+(name.equals("abyss_banners")?"retained_identity_art":name.equals("arcs1")||name.equals("arcs2")||name.equals("banners")||name.equals("locked_badge")||name.equals("surface")?"authored_interface_decoration":"ui_material_native_geometry")+"\t"+nontransparent(old,0,0,w,h)+"\t"+nontransparent(img,0,0,img.getWidth(),img.getHeight()));
   }
  }
  BufferedImage f=ImageIO.read(gen.getParent().resolve("interfaces/abyss_forge_icons.png").toFile());
  sheet(out,"abyss_forge_icons",null,f,f.getWidth(),f.getHeight());
  cells(rows,"abyss_forge_icons",null,f,f.getWidth(),f.getHeight(),16,forge,id->"authored_artificer");
  BufferedImage fr=ImageIO.read(gen.resolve("interfaces/abyss_result_fr.png.png").toFile());
  BufferedImage frLogical=ImageIO.read(gen.getParent().resolve("interfaces/abyss_result_fr.png").toFile());
  sheet(out,"abyss_result_fr",null,fr,frLogical.getWidth(),frLogical.getHeight());
  rows.add("abyss_result_fr\t-\t0\t0\t512\t256\tBannerSprites_FR\tauthored_localized_result_banner\t-1\t"+nontransparent(fr,0,0,fr.getWidth(),fr.getHeight()));
  Files.write(out.resolve("cells.tsv"),rows);
 }
}

/** Actual alpha.33 generated assets versus current, at identical display scale.
 * The reviewed baseline is rebuilt from its exact source commit, not upstream PNGs. */
final class ActorCoverageReview {
 static final String[] MAIN={"rat","gnoll","crab","snake","slime","swarm","goo","skeleton","thief","dm100","guard","necromancer","tengu","bat","brute","shaman","spinner","dm200","dm300","ghoul","monk","warlock","golem","elemental","king","succubus","eye","scorpio","ripper","spawner","yog","yog_fists"};
 static final String[] SECONDARY={"piranha","undead","pet","statue","ghost","imp","shopkeeper","wandmaker","blacksmith","rot_heart","rot_lasher","ratking","sheep","bee","fungal_core","wraith","lotus","gnoll_guard","gnoll_sapper","gnoll_geomancer","larva","wards","spirit_hawk","ninja_log","crystal_wisp","crystal_guardian","fungal_spinner","vault_mirror","sentry","fungal_sentry","crystal_spire","guardian","pylon","vault_boss_elemental","vault_tokens_door","amulet","avatars","mimic","abyss_actors","abyss_chest_champion","abyss_towers","abyss_encounter_shrines","abyss_encounter_runes","abyss_spectral_merchant","abyss_treasure_markers"};
 static BufferedImage resolve(Path src,Path generated,String path)throws Exception{
  Path hd=generated.resolve("abyss_hd").resolve(path+".png"),logical=generated.resolve(path),base=src.resolve(path);
  Path f=Files.isRegularFile(hd)?hd:Files.isRegularFile(logical)?logical:base;
  BufferedImage b=ImageIO.read(f.toFile());if(b==null)throw new IllegalStateException("missing "+f);return b;
 }
 static int[] size(Path source,Path generated,String path)throws Exception{
  Path p=source.resolve(path);if(!Files.isRegularFile(p))p=generated.resolve(path);
  BufferedImage b=ArtReview.read(p);return new int[]{b.getWidth(),b.getHeight()};
 }
 static void pair(Path out,String name,BufferedImage before,BufferedImage after,int w,int h)throws Exception{
  if(before.getWidth()*h!=before.getHeight()*w||after.getWidth()*h!=after.getHeight()*w)throw new IllegalStateException("aspect "+name);
  int z=2,pad=12;BufferedImage sheet=new BufferedImage(w*z*2+pad,h*z+24,BufferedImage.TYPE_INT_RGB);
  Graphics2D g=sheet.createGraphics();g.setColor(new Color(26,29,35));g.fillRect(0,0,sheet.getWidth(),sheet.getHeight());g.setColor(Color.WHITE);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  g.drawString("Alpha.33",4,17);g.drawString("M6",w*z+pad+4,17);
  g.drawImage(before,0,24,w*z,h*z,null);g.drawImage(after,w*z+pad,24,w*z,h*z,null);g.dispose();
  ImageIO.write(sheet,"png",out.resolve(name+".png").toFile());
 }
 static void write(Path src,Path gen,Path oldSrc,Path oldGen,Path out)throws Exception{
  Files.createDirectories(out);Path main=out.resolve("main"),secondary=out.resolve("secondary");Files.createDirectories(main);Files.createDirectories(secondary);
  java.util.List<String> rows=new java.util.ArrayList<>();rows.add("atlas\tslot\tlogical_x\tlogical_y\tw\th\talpha33_nontransparent\tm6_nontransparent\tchanged_pixels\tchanged_alpha");
  BufferedImage overview=new BufferedImage(8*210,4*154,BufferedImage.TYPE_INT_RGB);Graphics2D g=overview.createGraphics();
  g.setColor(new Color(26,29,35));g.fillRect(0,0,overview.getWidth(),overview.getHeight());g.setColor(Color.WHITE);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  int frames=0;
  for(int i=0;i<MAIN.length;i++){
   String name=MAIN[i],p="sprites/"+name+".png";int[] spec=CreatureArt.spec(p);int w=spec[0],h=spec[1],cols=spec[2]/w;
   BufferedImage before=resolve(oldSrc,oldGen,p),after=resolve(src,gen,p);
   pair(main,name,before,after,spec[2],spec[3]);
   if(before.getWidth()!=after.getWidth()||before.getHeight()!=after.getHeight())throw new IllegalStateException("baseline geometry "+name);
   int scale=after.getWidth()/spec[2];
   for(int k=4;k<spec.length;k+=2)for(int f=0;f<spec[k+1];f++){
    int slot=spec[k]+f,x=slot%cols*w,y=slot/cols*h;
    int a=0,b=0,d=0,alpha=0;
    for(int yy=y*scale;yy<(y+h)*scale;yy++)for(int xx=x*scale;xx<(x+w)*scale;xx++){
     int l=before.getRGB(xx,yy),m=after.getRGB(xx,yy);if(l>>>24>0)a++;if(m>>>24>0)b++;if(l!=m)d++;if(l>>>24!=m>>>24)alpha++;
    }
    if(b==0)throw new IllegalStateException("empty frame "+name+":"+slot);
    rows.add(name+"\t"+slot+"\t"+x+"\t"+y+"\t"+w+"\t"+h+"\t"+a+"\t"+b+"\t"+d+"\t"+alpha);frames++;
   }
   int x=i%8*210,y=i/8*154;g.drawString(name,x+7,y+16);int dw=w*4,dh=h*4;
   g.drawImage(before,x+4,y+24,x+4+dw,y+24+dh,0,0,w*scale,h*scale,null);
   g.drawImage(after,x+100,y+24,x+100+dw,y+24+dh,0,0,w*scale,h*scale,null);
   g.drawString("33",x+5,y+135);g.drawString("M6",x+100,y+135);
  }
  g.dispose();ImageIO.write(overview,"png",out.resolve("main-overview.png").toFile());
  if(frames!=657)throw new IllegalStateException("Creature frames "+frames);
  Files.write(out.resolve("frames.tsv"),rows);
  for(String name:SECONDARY){
   String path="sprites/"+name+".png";int[] size=size(src,gen,path);
   pair(secondary,name,resolve(oldSrc,oldGen,path),resolve(src,gen,path),size[0],size[1]);
  }
  // Inventory is a large atlas; the complete sheet preserves every logical slot.
  pair(out,"inventory",resolve(oldSrc,oldGen,"sprites/items.png"),resolve(src,gen,"sprites/items.png"),256,512);
  // An explicit native item inventory: include the eight fork items and retain reserved slot 47.
  java.util.List<String> items=new java.util.ArrayList<>();items.add("slot\tw\th\talpha33_nontransparent\tm6_nontransparent\tchanged_pixels");
  BufferedImage a=resolve(oldSrc,oldGen,"sprites/items.png"),b=resolve(src,gen,"sprites/items.png");
  java.util.Set<Integer> slots=new java.util.TreeSet<>(RelicInventoryArt.slots());for(int i=503;i<=510;i++)slots.add(i);slots.add(47);
  for(int i:slots){int[] d=RelicInventoryArt.slots().contains(i)?RelicInventoryArt.rect(i):new int[]{16,16};int x=i%16*64,y=i/16*64,n=0,m=0,c=0;
   for(int v=0;v<64;v++)for(int u=0;u<64;u++){int p=a.getRGB(x+u,y+v),q=b.getRGB(x+u,y+v);if(p>>>24>0)n++;if(q>>>24>0)m++;if(p!=q)c++;}
   items.add(i+"\t"+d[0]+"\t"+d[1]+"\t"+n+"\t"+m+"\t"+c);
  }Files.write(out.resolve("items.tsv"),items);
  Path ui=out.resolve("ui");Files.createDirectories(ui);
  String[] names={"chrome","status_pane","menu_pane","toolbar","boss_hp","talent_button","menu_button","radial_menu","buffs","large_buffs","hero_icons","talent_icons","badges","locked_badge","abyss_forge_icons","icons","surface","arcs1","arcs2","banners","abyss_result_fr"};
  for(String name:names){String p="interfaces/"+name+".png";int[] d=size(src,gen,p);pair(ui,name,resolve(oldSrc,oldGen,p),resolve(src,gen,p),d[0],d[1]);}
  for(String name:new String[]{"effects","specks","spell_icons","text_icons","fireball-short","fireball-tall"}){String p="effects/"+name+".png";int[] d=size(src,gen,p);pair(ui,name,resolve(oldSrc,oldGen,p),resolve(src,gen,p),d[0],d[1]);}
  java.util.List<String> glyphs=new java.util.ArrayList<>();glyphs.add("atlas\tid\tdeclaration\tmotif");
  for(int j=0;j<60;j++)glyphs.add("item_icons\t"+(RemainingEffectArt.BASE[j/12]+j%12)+"\t"+RemainingEffectArt.ITEM_NAMES[j]+"\t"+RemainingEffectArt.MOTIFS[j/12].charAt(j%12));
  for(int j=0;j<RemainingEffectArt.TEXT_IDS.length;j++)glyphs.add("text_icons\t"+RemainingEffectArt.TEXT_IDS[j]+"\t"+RemainingEffectArt.TEXT_NAMES[j]+"\t"+RemainingEffectArt.TEXT_MOTIFS.charAt(j));
  for(int j=0;j<RemainingEffectArt.HIT_NAMES.length;j++){glyphs.add("text_icons\t"+(36+j)+"\t"+RemainingEffectArt.HIT_NAMES[j]+"\t"+RemainingEffectArt.HIT.charAt(j));glyphs.add("text_icons\t"+(54+j)+"\t"+RemainingEffectArt.HIT_NAMES[j]+"_PIERCING\t"+RemainingEffectArt.HIT.charAt(j));}
  for(int j=0;j<RemainingEffectArt.MISS_NAMES.length;j++)glyphs.add("text_icons\t"+(72+j)+"\t"+RemainingEffectArt.MISS_NAMES[j]+"\t"+RemainingEffectArt.MISS.charAt(j));
  Files.write(ui.resolve("effect-glyphs.tsv"),glyphs);
  pair(ui,"item_icons",resolve(oldSrc,oldGen,"sprites/item_icons.png"),resolve(src,gen,"sprites/item_icons.png"),128,64);
  System.out.println("ActorCoverageReview: "+frames+" frames, "+MAIN.length+" main atlases, "+SECONDARY.length+" secondary atlases, "+slots.size()+" inventory slots including reserved 47, "+(names.length+7)+" UI and effect comparisons, "+(glyphs.size()-1)+" named effect glyphs");
 }
}

/** M6e audit only: exact generated textures, no modification of production art. */
final class CohesionReview {
 static final String[] HERO={"warrior","mage","rogue","huntress","duelist","cleric","abyss_artificer"};
 static final String[] REGIONS={"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"};
 static String metrics(String name,BufferedImage a,BufferedImage b){
  if(a.getWidth()!=b.getWidth()||a.getHeight()!=b.getHeight())return name+"\t"+a.getWidth()+"x"+a.getHeight()+"\t"+b.getWidth()+"x"+b.getHeight()+"\t-\t-\t-\t-";
  int w=a.getWidth(),h=a.getHeight();long changed=0,alpha=0,visible=0,rgbDiff=0;
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   int p=a.getRGB(x,y),q=b.getRGB(x,y);
   if(p>>>24>0||q>>>24>0){visible++;if(p!=q)changed++;}
   if(p>>>24!=q>>>24)alpha++;
   if(p>>>24>0&&q>>>24>0)for(int sh:new int[]{16,8,0})rgbDiff+=Math.abs((p>>>sh&255)-(q>>>sh&255));
  }
  return name+"\t"+w+"x"+h+"\t"+w+"x"+h+"\t"+visible+"\t"+changed+"\t"+alpha+"\t"+rgbDiff;
 }
 static void write(Path src,Path gen,Path oldSrc,Path oldGen,Path out)throws Exception{
  Files.createDirectories(out);
  java.util.Set<String> paths=new java.util.TreeSet<>();
  for(String h:HERO){paths.add("sprites/"+h+".png");paths.add("splashes/"+h+(h.startsWith("abyss_")?".png":".jpg"));}
  for(String r:REGIONS)paths.add("environment/tiles_"+r+".png");
  for(int i=0;i<5;i++){paths.add("environment/water"+i+".png");paths.add("splashes/"+REGIONS[i]+".jpg");}
  paths.addAll(java.util.List.of("environment/abyss_rift_tiles.png","environment/abyss_rift_water.png","environment/terrain_features.png","environment/raised_terrain.png","splashes/title/archs.png","splashes/title/back_clusters.png","splashes/title/front_small.png","splashes/title/mid_mixed.png"));
  try(var stream=Files.list(src.resolve("environment/custom_tiles"))){
   for(Path p:stream.filter(Files::isRegularFile).filter(p->p.toString().endsWith(".png")).sorted().toArray(Path[]::new))paths.add("environment/custom_tiles/"+p.getFileName());
  }
  java.util.List<String> stats=new java.util.ArrayList<>();stats.add("asset\talpha33_size\tm6_size\tvisible_union_pixels\tchanged_visible_pixels\tchanged_alpha_pixels\tsum_absolute_rgb_difference_common_visible");
  for(String path:paths){
   BufferedImage a=ActorCoverageReview.resolve(oldSrc,oldGen,path),b=ActorCoverageReview.resolve(src,gen,path);
   stats.add(metrics(path,a,b));
   Path before=out.resolve("alpha33").resolve(path+".png"),after=out.resolve("m6").resolve(path+".png");
   Files.createDirectories(before.getParent());Files.createDirectories(after.getParent());
   ImageIO.write(a,"png",before.toFile());ImageIO.write(b,"png",after.toFile());
  }
  Files.write(out.resolve("assets.tsv"),stats);
  java.util.List<String> frames=new java.util.ArrayList<>();frames.add("hero\tarmour_row\tpose\talpha33_occupied\tm6_occupied\tchanged_alpha_pixels\tchanged_visible_pixels");
  for(String hero:HERO){
   String p="sprites/"+hero+".png";BufferedImage a=ActorCoverageReview.resolve(oldSrc,oldGen,p),b=ActorCoverageReview.resolve(src,gen,p);
   int[] logical=ActorCoverageReview.size(src,gen,p);int scale=b.getWidth()/logical[0];
   if(logical[0]!=256||logical[1]!=128||scale<1||a.getWidth()!=b.getWidth()||a.getHeight()!=b.getHeight())throw new IllegalStateException("hero geometry "+hero+" "+logical[0]+"x"+logical[1]);
   int w=12*scale,h=15*scale;
   for(int row=0;row<8;row++)for(int pose=0;pose<21;pose++){
    int n=0,m=0,alpha=0,changed=0;
    for(int y=row*h;y<(row+1)*h;y++)for(int x=pose*w;x<(pose+1)*w;x++){
     int l=a.getRGB(x,y),q=b.getRGB(x,y);if(l>>>24>0)n++;if(q>>>24>0)m++;if(l>>>24!=q>>>24)alpha++;
     if(l!=q&&(l>>>24>0||q>>>24>0))changed++;
    }
    frames.add(hero+"\t"+row+"\t"+pose+"\t"+n+"\t"+m+"\t"+alpha+"\t"+changed);
   }
  }
  Files.write(out.resolve("hero-frames.tsv"),frames);
  System.out.println("CohesionReview: "+paths.size()+" exact assets, "+(frames.size()-1)+" hero atlas cells, audit only");
 }
}
