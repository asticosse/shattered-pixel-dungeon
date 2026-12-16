/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.RadialGradientPaint;
import java.awt.Color;
import java.awt.BasicStroke;
import java.awt.AlphaComposite;
import java.awt.GradientPaint;
import java.awt.geom.Path2D;
import java.awt.geom.Ellipse2D;
import java.awt.Shape;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import java.io.IOException;

/** Deterministic asset derivative, preserving original atlas coordinates. */
public final class AbyssArt {
    private static final Set<String> MASKS = Set.of("environment/visual_grid.png", "environment/wall_blocking.png", "environment/occlusion_shadows.png", "interfaces/shadow.png");
    public static boolean eligible(String path) {
        return !MASKS.contains(path) && !path.startsWith("sprites/abyss_")
                && !path.startsWith("environment/abyss_") && !path.startsWith("effects/abyss_")
                && (path.endsWith(".png") || path.endsWith(".jpg"))
                && (path.startsWith("sprites/") || path.startsWith("environment/") || path.startsWith("interfaces/") || path.startsWith("effects/") || path.startsWith("splashes/"));
    }
    private static int clamp(int n) { return Math.max(0, Math.min(255,n)); }
    private static int channel(int c,int shift) { return (c>>>shift)&255; }
    private static int color(int a,int r,int g,int b) { return a<<24 | clamp(r)<<16 | clamp(g)<<8 | clamp(b); }
    private static int grade(int c,String path) {
        int a=c>>>24; if(a==0) return 0;
        int r=channel(c,16),g=channel(c,8),b=channel(c,0), y=(54*r+183*g+19*b)/256;
        int chroma=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));
        boolean world=path.startsWith("environment/"), ui=path.startsWith("interfaces/");
        int sat=chroma>110?96:world?75:ui?88:86;
        int light=world?94:98;
        int bias=(255-y)*Math.min(100,255-chroma)/255;
        int br=-3,bg=0,bb=5;
        if(path.contains("sewers")||path.endsWith("water0.png")){br=-4;bg=3;bb=3;}
        if(path.contains("city")||path.endsWith("water3.png")){br=5;bg=1;bb=-4;}
        if(path.contains("halls")||path.endsWith("water4.png")){br=3;bg=-3;bb=6;}
        return color(a,((y+(r-y)*sat/100)*light/100)+br*bias/100,((y+(g-y)*sat/100)*light/100)+bg*bias/100,((y+(b-y)*sat/100)*light/100)+bb*bias/100);
    }
    private static int near(int center,int neighbor) {
        if((center>>>24)!=(neighbor>>>24)) return center;
        int r=channel(center,16),g=channel(center,8),b=channel(center,0);
        int nr=channel(neighbor,16),ng=channel(neighbor,8),nb=channel(neighbor,0);
        if(Math.max(Math.abs(r-nr),Math.max(Math.abs(g-ng),Math.abs(b-nb)))>48) return center;
        return color(center>>>24,(3*r+nr)/4,(3*g+ng)/4,(3*b+nb)/4);
    }
    private static int neighbor(int[] p,int w,int h,int x,int y,int dx,int dy,boolean tiled) {
        int nx=x+dx,ny=y+dy;
        if(nx<0||ny<0||nx>=w||ny>=h||(tiled&&(x/16!=nx/16||y/16!=ny/16))) return p[y*w+x];
        return p[ny*w+nx];
    }
    public static BufferedImage transform(BufferedImage source,String path) {
        int w=source.getWidth(),h=source.getHeight();
        int scale=w<=1024&&h<=1024&&(long)w*h<=262144?2:1;
        int[] p=source.getRGB(0,0,w,h,null,0,w);
        for(int i=0;i<p.length;i++) p[i]=grade(p[i],path);
        BufferedImage out=new BufferedImage(w*scale,h*scale,BufferedImage.TYPE_INT_ARGB);
        boolean tiled=path.startsWith("environment/"), silhouette=path.startsWith("sprites/");
        for(int y=0;y<h;y++) for(int x=0;x<w;x++) {
            int c=p[y*w+x],a=c>>>24;
            if(scale==1){out.setRGB(x,y,c);continue;}
            for(int v=0;v<2;v++) for(int u=0;u<2;u++) {
                int dx=u==0?-1:1,dy=v==0?-1:1;
                int n1=neighbor(p,w,h,x,y,dx,0,tiled),n2=neighbor(p,w,h,x,y,0,dy,tiled),q=c;
                if(a!=0) {
                    q=near(near(c,n1),n2);
                    // Round only existing opaque corners, never create pixels beyond an original frame.
                    if(silhouette&&a==255&&(n1>>>24)==0&&(n2>>>24)==0
                            &&(neighbor(p,w,h,x,y,-dx,0,tiled)>>>24)==255
                            &&(neighbor(p,w,h,x,y,0,-dy,tiled)>>>24)==255) q=(q&0xffffff)|0xbf000000;
                }
                out.setRGB(2*x+u,2*y+v,q);
            }
        }
        return out;
    }
    public static int generate(Path source,Path dest) throws IOException {
        source=source.toAbsolutePath().normalize();dest=dest.toAbsolutePath().normalize();
        if(dest.startsWith(source)||source.startsWith(dest)) throw new IOException("Asset output must be separate from source");
        List<Path> paths;
        try(var stream=Files.walk(source)){paths=stream.filter(Files::isRegularFile).sorted().collect(Collectors.toList());}
        int count=0, originals=0, creatureAtlases=0, environmentAtlases=0;
        List<String> manifest=new ArrayList<>();
        manifest.add("asset\tstatus");
        for(Path p:paths){
            String rel=source.relativize(p).toString().replace('\\','/');
            if(!eligible(rel)){
                // Native 48px fork artwork already has HD geometry. Keep the source for Classic,
                // and install a same-size alternate in the existing Abyss texture loader.
                if(ForkActorFinish.supports(rel)){
                    BufferedImage original=ImageIO.read(p.toFile());
                    Path target=dest.resolve("abyss_hd").resolve(rel+".png");Files.createDirectories(target.getParent());
                    if(!ImageIO.write(ForkActorFinish.render(rel,original),"png",target.toFile()))throw new IOException("Fork art encoding failed");
                    manifest.add(rel+"\tauthored_fork_material_finish");count++;continue;
                }
                if(rel.endsWith(".png")||rel.endsWith(".jpg"))manifest.add(rel+"\t"+(rel.startsWith("abyss_source/")?"art_source":rel.contains("abyss_")?"existing_abyss_art":"excluded"));
                continue;
            }
            BufferedImage img=ImageIO.read(p.toFile()); if(img==null)throw new IOException("Unreadable asset: "+rel);
            Path target=dest.resolve("abyss_hd").resolve(rel+".png");Files.createDirectories(target.getParent());
            boolean engraved=Set.of("sprites/warrior.png","sprites/mage.png","sprites/rogue.png").contains(rel);
            boolean fallen=Set.of("sprites/huntress.png","sprites/duelist.png","sprites/cleric.png").contains(rel);
            boolean creature=CreatureArt.supports(rel);
            boolean environment=RegionalTerrainArt.supports(rel);
            boolean original=engraved||fallen;
            BufferedImage result;
            if(original){
                String hero=rel.substring(8,rel.length()-4);
                BufferedImage poses=ImageIO.read(source.resolve("abyss_source/"+hero+"_poses.png").toFile());
                result=EngravedWarriorArt.render(poses,img.getWidth(),img.getHeight(),hero);
            }else if(SceneRelicArt.supports(rel))result=SceneRelicArt.render(rel,img);
            else if(RareEncounterArt.supports(rel))result=RareEncounterArt.render(rel,img);
            else if(WildEncounterArt.supports(rel))result=WildEncounterArt.render(rel,img);
            else if(CrystalEncounterArt.supports(rel))result=CrystalEncounterArt.render(rel,img);
            else if(SummonArt.supports(rel))result=SummonArt.render(rel,img);
            else if(MineRaidersArt.supports(rel))result=MineRaidersArt.render(rel,img);
            else if(InvocationArt.supports(rel))result=InvocationArt.render(rel,img);
            else if(DepthCreatureArt.supports(rel))result=DepthCreatureArt.render(rel,img);
            else if(StatueArt.supports(rel))result=StatueArt.render(rel,img);
            else if(CompanionArt.supports(rel))result=CompanionArt.render(img);
            else if(InterfaceSurfaceArt.supports(rel))result=InterfaceSurfaceArt.render(rel,img);
            else if(CombatGlyphArt.supports(rel))result=CombatGlyphArt.render(rel,img);
            else if(StatusTalentArt.supports(rel))result=StatusTalentArt.render(rel,img);
            else if(ButtonFinishArt.supports(rel))result=ButtonFinishArt.render(rel,img);
            else if(HeroPortraitArt.supports(rel))result=HeroPortraitArt.render(rel,img);
            else if(RegionalSplashArt.supports(rel))result=RegionalSplashArt.render(rel,img);
            else if(TitleSceneryArt.supports(rel))result=TitleSceneryArt.render(rel,img);
            else if(RetainedInterfaceArt.supports(rel))result=RetainedInterfaceArt.render(rel,img);
            else if(InterfaceDecorationArt.supports(rel))result=InterfaceDecorationArt.render(rel,img);
            else if(RemainingActorArt.supports(rel))result=RemainingActorArt.render(source,rel,img);
            else if(RemainingEffectArt.supports(rel))result=RemainingEffectArt.render(rel,img);
            else if(creature)result=CreatureArt.render(rel,img);
            else if(environment){
                result=RegionalTerrainArt.render(rel,img);
                if(!RegionalTerrainArt.water(rel))EnvironmentDetailArt.install(rel,result);
                if(!RegionalTerrainArt.water(rel))BarricadeArt.install(rel,result);
                if(!RegionalTerrainArt.water(rel))AlchemyPotArt.install(rel,result);
                if(!RegionalTerrainArt.water(rel))DoorFrontArt.install(rel,result);
                if(!RegionalTerrainArt.water(rel))DoorVariantArt.install(rel,result);
                if(!RegionalTerrainArt.water(rel))RegionalFinishArt.install(rel,result);
                if(!RegionalTerrainArt.water(rel))RegionalStructureArt.install(rel,result);
                if(rel.equals("environment/tiles_sewers.png"))SewerPropsArt.install(result);
                if(rel.equals("environment/tiles_sewers.png"))SewerDrainArt.install(result);
                if(RegionalTerrainArt.special(rel))FieldRelicArt.mining(rel,result);
            }
            else if(ArchitectureArt.featureAtlas(rel)){
                result=ArchitectureArt.features(rel,img);
                if(rel.equals("environment/terrain_features.png"))FieldRelicArt.install(result);
            }
            else if(SpecialRoomArt.supports(rel))result=SpecialRoomArt.render(rel,img);
            else if(rel.equals("sprites/mimic.png"))result=RelicInventoryArt.mimic(img);
            else result=transform(img,rel);
            if(rel.equals("sprites/items.png")&&img.getWidth()==256&&img.getHeight()==512){
                BufferedImage towers=ImageIO.read(source.resolve("sprites/abyss_towers.png").toFile());
                TrapInventoryArt.install(img,result,towers);
                result=RelicInventoryArt.render(img,result);
            }
            if(!ImageIO.write(result,"png",target.toFile()))throw new IOException("PNG encoder missing");
            if(rel.equals("environment/custom_tiles/halls_special.png")){
                Path logical=dest.resolve(V4BossHallArt.PATH),hd=dest.resolve("abyss_hd/"+V4BossHallArt.PATH+".png");
                Files.createDirectories(logical.getParent());Files.createDirectories(hd.getParent());
                if(!ImageIO.write(V4BossHallArt.compose(img,16),"png",logical.toFile())||
                   !ImageIO.write(V4BossHallArt.compose(result,64),"png",hd.toFile()))throw new IOException("Yog hall encoding failed");
                manifest.add(V4BossHallArt.PATH+"\tauthored_boss_hall_composition");count++;
            }
            if(original) originals++;
            if(creature) creatureAtlases++;
            if(environment) environmentAtlases++;
            manifest.add(rel+"\t"+(engraved?"engraved_original":fallen?"bespoke_pixel_raster":SceneRelicArt.supports(rel)?"authored_scene_relics":RareEncounterArt.supports(rel)?"authored_rare_encounters":WildEncounterArt.supports(rel)?"authored_wild_encounters":CrystalEncounterArt.supports(rel)?"authored_mine_encounters":SummonArt.supports(rel)?"authored_summons":MineRaidersArt.supports(rel)?"authored_mine_raiders":InvocationArt.supports(rel)?"authored_invocations":DepthCreatureArt.supports(rel)?"authored_depth_creatures":StatueArt.supports(rel)?"authored_statues":CompanionArt.supports(rel)?"authored_companion_poses":InterfaceSurfaceArt.supports(rel)?"ui_material_native_geometry":CombatGlyphArt.supports(rel)?"authored_combat_and_menu_glyphs":StatusTalentArt.supports(rel)?"authored_declared_status_talent_glyphs":ButtonFinishArt.supports(rel)?"ui_material_native_geometry":HeroPortraitArt.supports(rel)?"authored_hero_portrait":RegionalSplashArt.supports(rel)?"authored_regional_splash":TitleSceneryArt.supports(rel)?"authored_title_scenery":RetainedInterfaceArt.supports(rel)?RetainedInterfaceArt.status(rel):InterfaceDecorationArt.supports(rel)?"authored_interface_decoration":RemainingActorArt.supports(rel)?"authored_remaining_actor_frames":RemainingEffectArt.supports(rel)?"authored_remaining_effect_frames":creature?"bespoke_creature_frames":environment?"regional_material_pass":ArchitectureArt.featureAtlas(rel)?"authored_feature_materials":SpecialRoomArt.supports(rel)?"authored_special_room_materials":rel.equals("sprites/items.png")&&img.getWidth()==256&&img.getHeight()==512?"authored_relic_slots":rel.equals("sprites/mimic.png")?"authored_mimic":"alpha22_derivative"));
            count++;
        }
        if(Files.isRegularFile(source.resolve("abyss_source/artificer.design"))){
            ForgedHeroArt.install(dest);
            manifest.add("sprites/abyss_artificer.png\tbespoke_pixel_raster");
            manifest.add("splashes/abyss_artificer.png\tbespoke_centered_portrait");
            manifest.add("interfaces/abyss_forge_icons.png\tbespoke_pixel_raster");
            originals+=2;count+=2;
            boolean portraitsComplete=true;
            for(String hero:HeroPortraitArt.NAMES)portraitsComplete &= Files.isRegularFile(source.resolve("splashes/"+hero+".jpg"));
            if(portraitsComplete){
                BufferedImage[] portraits=new BufferedImage[7];
                for(int i=0;i<6;i++)portraits[i]=HeroPortraitArt.render(i);
                portraits[6]=ArtificerPortrait.render();
                Path medals=dest.resolve("abyss/v4/hero-medallions.png");Files.createDirectories(medals.getParent());
                if(!ImageIO.write(V4HeroMedallions.compose(portraits),"png",medals.toFile()))throw new IOException("Hero medallion encoding failed");
                manifest.add("abyss/v4/hero-medallions.png\tauthored_portrait_crops");count++;
            }
        }
        if(Files.isRegularFile(source.resolve("abyss_source/encounters.design"))){
            Files.createDirectories(dest.resolve("sprites"));
            if(!ImageIO.write(EncounterShrineArt.render(),"png",dest.resolve("sprites/abyss_encounter_shrines.png").toFile())||
               !ImageIO.write(PhysicalRuneArt.render(),"png",dest.resolve("sprites/abyss_encounter_runes.png").toFile())||
               !ImageIO.write(SpectralMerchantArt.render(),"png",dest.resolve("sprites/abyss_spectral_merchant.png").toFile())||
               !ImageIO.write(TreasureMarkerArt.render(),"png",dest.resolve("sprites/abyss_treasure_markers.png").toFile()))throw new IOException("Encounter asset encoding failed");
            manifest.add("sprites/abyss_encounter_shrines.png\tbespoke_encounter_shrines");
            manifest.add("sprites/abyss_encounter_runes.png\tbespoke_physical_runes");
            manifest.add("sprites/abyss_spectral_merchant.png\tbespoke_spectral_merchant");
            manifest.add("sprites/abyss_treasure_markers.png\tbespoke_treasure_markers");
            count+=4;
        }
        if(Files.isRegularFile(source.resolve("abyss_source/rift.design"))){
            BufferedImage mask=ImageIO.read(source.resolve("environment/tiles_caves_crystal.png").toFile());
            BufferedImage[] textures={RiftTerrainArt.terrain(mask),RiftTerrainArt.water()};
            String[] names={RiftTerrainArt.TERRAIN,RiftTerrainArt.WATER};
            for(int i=0;i<names.length;i++){
                Path logical=dest.resolve(names[i]),hd=dest.resolve("abyss_hd").resolve(names[i]+".png");
                Files.createDirectories(logical.getParent());Files.createDirectories(hd.getParent());
                if(!ImageIO.write(RiftTerrainArt.logical(textures[i]),"png",logical.toFile())||
                   !ImageIO.write(textures[i],"png",hd.toFile()))throw new IOException("Rift art encoding failed");
                manifest.add(names[i]+"\tbespoke_rift_material");
                count++;
            }
        }
        if(Files.isRegularFile(source.resolve("interfaces/banners.png"))){InterfaceDecorationArt.installFrench(dest,ImageIO.read(source.resolve("interfaces/banners.png").toFile()));manifest.add(InterfaceDecorationArt.FR+"\t"+"authored_localized_result_banner");count++;}
        Files.write(dest.resolve("abyss-art-inventory.tsv"),manifest);
        System.out.println("AbyssArt: "+originals+" authored hero/interface atlases, "+creatureAtlases+" creature atlases (known frames redrawn), "+environmentAtlases+" regional terrain/water atlases, "+(count-originals-creatureAtlases-environmentAtlases)+" other derivatives");
        return count;
    }
    public static void main(String[] args)throws IOException {
        if(args.length!=2)throw new IllegalArgumentException("Usage: AbyssArt <source> <output>");
        int count=generate(Paths.get(args[0]),Paths.get(args[1]));
        if(count==0)throw new IOException("No art assets found");
        System.out.println("AbyssArt: generated "+count+" replacement textures");
    }
}

/* SPDX-License-Identifier: GPL-3.0-or-later */
/** Maps twelve original raster poses to the existing twenty-one animation slots.
 * No resampling of upstream sprites. Preserve atlas UVs and the transparent gutter. */
final class EngravedWarriorArt {
    private static final int W=48,H=60;
    private static final int[] POSES={0,1,2,3,4,3,2,4,10,7,11,11,11,5,6,7,8,8,7,9,9};
    private static final int[] NEW_POSES={0,1,2,3,4,3,2,4,10,10,11,11,11,5,6,7,8,8,7,9,9};
    static java.awt.image.BufferedImage render(java.awt.image.BufferedImage sheet,int originalW,int originalH){
        return render(sheet,originalW,originalH,true);
    }
    static java.awt.image.BufferedImage render(java.awt.image.BufferedImage sheet,int originalW,int originalH,boolean warrior){
        return render(sheet,originalW,originalH,warrior?"warrior":"rogue");
    }
    private static final int[] FALLEN_POSES={0,1,2,3,4,3,2,4,10,10,11,11,11,5,6,7,8,8,0,9,9};
    static java.awt.image.BufferedImage render(java.awt.image.BufferedImage sheet,int originalW,int originalH,String hero){
        boolean draft=Set.of("huntress","duelist","cleric").contains(hero);
        int[] poses=hero.equals("warrior")?POSES:draft?FALLEN_POSES:NEW_POSES;
        if(sheet==null||sheet.getWidth()!=W*12||sheet.getHeight()!=H||originalW!=256||originalH!=128)throw new IllegalArgumentException("Expected 12 original poses and 256x128 logical atlas");
        java.awt.image.BufferedImage out=new java.awt.image.BufferedImage(originalW*4,originalH*4,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for(int row=0;row<originalH/15;row++)for(int col=0;col<poses.length;col++){
            int[] p=sheet.getRGB(poses[col]*W,0,W,H,null,0,W);
            for(int i=0;i<p.length;i++){p[i]=material(p[i],row);if(!draft)p[i]=FallenPalette.shade(p[i],hero); }
            if(draft)FallenArmorArt.apply(p,hero,poses[col],row);
            else EngravedArmorArt.apply(p,hero,poses[col],row);
            p=V4MaterialFinish.volume(p,W,H,true);
            out.setRGB(col*W,row*H,W,H,p,0,W);
        }
        return out;
    }
    private static int clamp(int x){return Math.min(255,Math.max(0,x));}
    private static int material(int p,int tier){
        int a=p>>>24;if(a==0)return 0;
        int r=p>>16&255,g=p>>8&255,b=p&255;
        // Cool down neutral metal highlights; keep the wine cloak and skin readable.
        int chroma=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));
        if(chroma<72&&g>=r*.73&&b>=g*.66){
            int light=(r+g+b)/3;
            int shift=Math.min(18,light/9);
            r=clamp(r-shift);g=clamp(g+shift/4);b=clamp(b+shift);
            // Interim palette variants only; tier-specific armor shapes are a separate art task.
            int lift=Math.min(tier,5)*2;
            r=clamp(r+lift/2);g=clamp(g+lift);b=clamp(b+lift);
        }
        return a<<24|r<<16|g<<8|b;
    }
}

/** Three hand-drawn closed mechanisms and three existing deployed trap miniatures.
 * Logical inventory slots 503..508, 32x32 physical pixels at 2x. */
final class TrapInventoryArt {
    private static final String[] CASE={
        "................",
        "................",
        ".....oooooo.....",
        "....ohhhhho.....",
        "...oohssshoo....",
        "..ohsssssssho...",
        "..ohsdooodsho...",
        "..ohsodldosho...",
        "..ohsodddosho...",
        "..ohsdooodsho...",
        "..ohsssssssho...",
        "...oddssddo.....",
        "....ohdhoo......",
        ".....oooo.......",
        "................",
        "................"
    };
    private static final int[][] PALETTES={
        {0xff211c25,0xffc7a575,0xff8a563e,0xff493d32,0xffffdd9f},
        {0xff18202c,0xffb5c5ce,0xff52636c,0xff334450,0xffe6f4f3},
        {0xff27232e,0xffd9d4b8,0xff93907c,0xff55514e,0xfffff2cc}
    };
    static void install(BufferedImage source,BufferedImage out,BufferedImage towers){
        if(source.getWidth()!=256||source.getHeight()!=512||out.getWidth()!=512||out.getHeight()!=1024)
            throw new IllegalArgumentException("Expected 2x item atlas");
        if(towers==null||towers.getWidth()%48!=0||towers.getHeight()%48!=0||(towers.getWidth()/48)*(towers.getHeight()/48)<6)
            throw new IllegalArgumentException("Invalid trap atlas");
        // Identified inventory devices use the exact same finished art as their world sprites.
        if(towers.getWidth()==336&&towers.getHeight()==48)towers=ForkActorFinish.render("sprites/abyss_towers.png",towers);
        for(int k=0;k<8;k++){
            int slot=503+k,x=(slot%16)*16,y=(slot/16)*16;
            for(int j=0;j<16;j++)for(int i=0;i<16;i++)
                if((source.getRGB(x+i,y+j)>>>24)!=0)throw new IllegalArgumentException("Reserved item slot occupied: "+slot);
            if(k<3){
                int[] palette=PALETTES[k];
                for(int j=0;j<16;j++)for(int i=0;i<16;i++){
                    int idx="ohsdl".indexOf(CASE[j].charAt(i));
                    int c=idx<0?0:palette[idx];
                    for(int v=0;v<2;v++)for(int u=0;u<2;u++)out.setRGB(2*(x+i)+u,2*(y+j)+v,c);
                }
            }else if(k<6){
                int frame=2*(k-3),cols=towers.getWidth()/48,tx=(frame%cols)*48,ty=(frame/cols)*48;
                for(int j=0;j<32;j++)for(int i=0;i<32;i++)
                    out.setRGB(2*x+i,2*y+j,towers.getRGB(tx+i*48/32,ty+j*48/32));
            }else{
                BufferedImage icon=ForgeIconArt.item(k-6);
                out.setRGB(2*x,2*y,32,32,icon.getRGB(0,0,32,32,null,0,32),0,32);
            }
        }
    }
}

/** Artificer: original pixel silhouettes, articulated hammer arm, leather apron,
 * brass respirator and individually added plates by tier. The logical atlas is
 * emitted along with its HD companion; no other class texture is borrowed. */
final class ForgedHeroArt {
    private static final int W=24,H=30;
    private static final String KEYS="odlsbhkmrgca";
    private static final int[] COLORS={0xff161922,0xff34323b,0xff594943,0xff8a6c58,
        0xffa98c60,0xffe2c89b,0xff455760,0xff80969a,0xffc4c8bd,0xff4c7a80,
        0xff92d0c8,0xff702f37};
    private static final String[] HEAD={
        ".....oooo....",
        "...ooddddoo..",
        "..odlssllldo.",
        ".odssbbssldo.",
        ".odshhbhsldo.",
        ".odokkokoobo.",
        ".odkcococmbo.",
        ".odokmkmokbo.",
        "..odmkkmmdo..",
        "...odbbbdo...",
        "....ooooo...."
    };
    private static final String[] BODY={
        "..ooobbooo...",
        ".osbbssbbso..",
        "odsssoosssdo.",
        "olbbdaldsblo.",
        "odlbbaalsldo.",
        ".oldaaasldo..",
        ".olsbbbsldo..",
        ".olbosobldo..",
        ".oldblssldo..",
        ".oldllbsldo..",
        "odldslbsldo..",
        "odldblbsldo..",
        "odddlllsldo..",
        ".ooooooooo..."
    };
    private static final String[] LEG={"odddo","odlso","odlso","odddo","okmko","okmko","okmmo","ooooo"};
    private static final String[] ARM={"obbo","osso","olso","odlo","okmo","omro","oooo"};
    private static final String[] HAMMER={"ooooooo","okmmmko","omrrmko","ommkmko","ooooooo","..oso..","..odo..","..odo..","..odo..","..odo.."};
    private static final String[] BOOK={"oooooo","obbbbo","ohsbao","obsbao","obbbbo","oooooo"};
    private static final String[] PLATE={"oooo","omro","okmo","oooo"};
    private static final String[] GAUNTLET={"oooo","omro","omko","oooo"};
    private static final int[] POSE={0,1,2,3,4,5,4,3,10,10,11,11,11,6,7,8,9,12,13,14,15};
    private static int[] raster(){return new int[W*H];}
    private static void stamp(int[] dst,String[] glyph,int x,int y,int tier){
        for(int j=0;j<glyph.length;j++)for(int i=0;i<glyph[j].length();i++){
            int index=KEYS.indexOf(glyph[j].charAt(i)),px=x+i,py=y+j;
            if(index<0||px<1||px>=W-1||py<0||py>=H)continue;
            int c=COLORS[index];
            if(tier>=3&&(index==6||index==7||index==8)){
                int r=c>>16&255,g=c>>8&255,b=c&255,boost=(tier-2)*4;
                c=0xff000000|Math.min(255,r+boost)<<16|Math.min(255,g+boost)<<8|Math.min(255,b+boost);
            }
            dst[py*W+px]=c;
        }
    }
    private static int[] standing(int pose,int tier){
        int[] dst=raster();
        int bob=pose==1||pose==3||pose==5?-1:0;
        int left=pose==2||pose==4?1:0,right=pose==3||pose==5?1:0;
        if(pose==13){bob=-2;left=1;right=1;}
        stamp(dst,LEG,6-left,21+bob,tier);
        stamp(dst,LEG,12+right,21+bob,tier);
        stamp(dst,ARM,3,11+bob,tier);
        stamp(dst,BODY,5,9+bob,tier);
        if(tier>=1)stamp(dst,PLATE,5,10+bob,tier);
        if(tier>=2)stamp(dst,PLATE,13,10+bob,tier);
        if(tier>=3){stamp(dst,PLATE,8,14+bob,tier);stamp(dst,PLATE,11,14+bob,tier);}
        if(tier>=4){stamp(dst,GAUNTLET,3,15+bob,tier);stamp(dst,PLATE,7,21+bob,tier);}
        if(tier>=5){stamp(dst,PLATE,12,21+bob,tier);stamp(dst,GAUNTLET,16,15+bob,tier);}
        if(tier>=6){stamp(dst,new String[]{"ooo","oro","oko"},10,11+bob,tier);}
        stamp(dst,HEAD,5,1+bob,tier);
        if(tier>=7)stamp(dst,new String[]{"..ooo..",".omrmo.","ommmmmo"},8,1+bob,tier);
        if(pose==6){stamp(dst,ARM,16,8+bob,tier);stamp(dst,HAMMER,16,0,tier);}
        else if(pose==7){stamp(dst,new String[]{"oooooo","ommrmo","okmkoo","oosdoo","..oo.."},16,13+bob,tier);}
        else if(pose==8){stamp(dst,ARM,16,16+bob,tier);stamp(dst,HAMMER,16,19,tier);}
        else if(pose==9||pose==12){stamp(dst,ARM,16,12+bob,tier);stamp(dst,pose==9?PLATE:GAUNTLET,17,17+bob,tier);}
        else if(pose==14||pose==15){stamp(dst,BOOK,15,12+(pose==15?1:0),tier);stamp(dst,ARM,16,17+bob,tier);}
        else {stamp(dst,ARM,16,11+bob,tier);stamp(dst,HAMMER,16,6+bob,tier);}
        return dst;
    }
    private static int[] fallen(int pose,int tier){
        int[] src=standing(0,tier),dst=raster();
        if(pose==10){
            for(int y=0;y<H;y++)for(int x=1;x<W-1;x++){int c=src[y*W+x];if(c!=0){int yy=9+y*2/3;if(yy<H)dst[yy*W+x]=c;}}
        }else{
            // The final pose is horizontal, not a return to the idle silhouette.
            for(int y=0;y<H;y++)for(int x=1;x<W-1;x++){int c=src[y*W+x];if(c!=0){int xx=1+(H-1-y)*21/H,yy=15+x*13/W;if(xx<W-1&&yy<H)dst[yy*W+xx]=c;}}
        }
        return dst;
    }
    static BufferedImage frame(int slot,int tier){
        if(slot<0||slot>=POSE.length||tier<0||tier>=8)throw new IllegalArgumentException("Invalid artificer frame");
        int pose=POSE[slot];int[] pixels=pose==10||pose==11?fallen(pose,tier):standing(pose,tier);
        BufferedImage out=new BufferedImage(48,60,BufferedImage.TYPE_INT_ARGB);
        // Keep the hard pixel clusters but soften just exposed corner subpixels.
        // Fine diagonal etching in metal/bronze clusters is authored at 48x60.
        for(int y=0;y<H;y++)for(int x=0;x<W;x++){
            int c=pixels[y*W+x];if(c==0)continue;
            for(int v=0;v<2;v++)for(int u=0;u<2;u++){
                int dx=u==0?-1:1,dy=v==0?-1:1;
                boolean emptyX=x+dx<0||x+dx>=W||pixels[y*W+x+dx]==0;
                boolean emptyY=y+dy<0||y+dy>=H||pixels[(y+dy)*W+x]==0;
                int q=c;
                if(emptyX&&emptyY)q=(c&0xffffff)|0xbf000000;
                else if(u!=v&&(c==COLORS[4]||c==COLORS[7])&&(x+y)%3==0)
                    q=0xff000000|((c>>16&255)*4/5)<<16|((c>>8&255)*4/5)<<8|(c&255)*4/5;
                out.setRGB(2*x+u,2*y+v,q);
            }
        }
        return out;
    }
    static BufferedImage atlas(){
        BufferedImage out=new BufferedImage(1024,512,BufferedImage.TYPE_INT_ARGB);
        for(int row=0;row<8;row++)for(int col=0;col<21;col++){
            int[] p=frame(col,row).getRGB(0,0,48,60,null,0,48);
            out.setRGB(col*48,row*60,48,60,V4MaterialFinish.volume(p,48,60,true),0,48);
        }
        return out;
    }
    static BufferedImage logical(BufferedImage hd){
        BufferedImage out=new BufferedImage(256,128,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<128;y++)for(int x=0;x<256;x++){
            int best=0;
            for(int v=0;v<4;v++)for(int u=0;u<4;u++){
                int c=hd.getRGB(x*4+u,y*4+v);if((c>>>24)>(best>>>24))best=c;
            }
            out.setRGB(x,y,best);
        }
        return out;
    }
    static BufferedImage portrait(){return ArtificerPortrait.render();}
    static void install(Path dest)throws IOException{
        Path base=dest.resolve("sprites/abyss_artificer.png"),hd=dest.resolve("abyss_hd/sprites/abyss_artificer.png.png"),portrait=dest.resolve("splashes/abyss_artificer.png");
        Files.createDirectories(base.getParent());Files.createDirectories(hd.getParent());Files.createDirectories(portrait.getParent());
        BufferedImage atlas=atlas();
        if(!ImageIO.write(logical(atlas),"png",base.toFile())||!ImageIO.write(atlas,"png",hd.toFile())||!ImageIO.write(portrait(),"png",portrait.toFile()))throw new IOException("Artificer asset encoding failed");
        ForgeIconArt.install(dest);
    }
}

/** Dedicated icon raster atlas. No icon aliases to upstream classes. */
final class ForgeIconArt {
    private static final String[] GLYPHS={
        "...#####.../...#++*#.../...#+::#.../...#####.../.....##..../.....+#..../.....+#..../.....+#..../.....##....", // percussion
        "....###..../..##@@@##../.##@...@##./.#@.***.@#./.#@.*@*.@#./.#@.***.@#./.##@...@##./..##@@@##../....###....", // optique
        "...##.##.../..#+##+#.../.##+#+##.../.#+#+++#.../.#+++++#.../.#++::+#.../..#::::#.../...####....", // main de fer
        "..#####..../..#:::#+.../..#:::+#.../..#:::+#.../..#:::+##../..#::::+##./..#++++++#./..########.", // pas d'acier
        ".....#...../....#+#..../...#+*+#.../..#++*++#../.####*####./.....#...../..########./..#::::::#./..########.", // déploiement
        "....###..../...#+*+#.../..#++*++#../.####*####./.....#...../.....#...../..##...##../..#+++++#../..#######..", // récupération
        ".....@...../.@...@...@./..@..@..@../...@.@.@.../@@@@@*@@@@@/...@.@.@.../..@..@..@../.@...@...@./.....@.....", // givre
        "..@@....@@./.@@....@@../.@@...@@.../..@@@@@..../.....@@..../....@@...../...@@....../..@@......./..@........", // arc double
        "..#######../..#+*+++#../..#:::::#../..#:###:#../..#:#*#:#../..#:::::#../...#:::#.../....#:#..../.....#.....", // blindage
        "..#######../..#+#*#+#../..#######../.##:::::##./.#:###:::#./.#:###+::#./.#:::::::#./.#########.", // inventaire tactique
        "....###..../...#+*+#.../..#+++++#../.#++###++#./.#++#*#++#./.#++###+*#./..#+++++#../...#####...", // cadence
        ".......##../.....##*#../...##*+#.../.##*++#..../.#+*+#...../..#+#....../...#......./..##......./.##........", // charge perforante
        "..###.###../.#+##.##+#./.#++###++#./..#++#++#../...#+*+#.../..#++#++#../.#++###++#./.#+##.##+#./..###.###..", // entrave
        "....###..../..##...##../.#...@...#./.#..@@@..#./#..@@*@@..#/.#..@@@..#./.#...@...#./..##...##../....###....", // couverture
        "...#####.../..#::+::#../.#:::*:::#./.#::###::#./.#::#@#::#./..#:::::#../...#:::#.../....#:#..../.....#.....", // acier trempé
        "..#..#..#../..#######../.#+*+*+*+#./.#++###++#./##++#@#++##/.#++###++#./.#+*+*+*+#./..#######../..#..#..#..", // transmission
        "..##...##../..#++#+#.../...#++#..../....##...../....+#...../...+#....../..+#......./.+#......../##.........", // démontage rapide
        "....@@@..../..@@...@@../.@...*...@./.@..***..@./@..**@**..@/.@..***..@./.@...*...@./..@@...@@../....@@@....", // rayonnement
        "..###.###../.#++###++#./.#+*+#+*+#./..#++#++#../...#*+#..../..#++#++#../.#+*+#+*+#./.#++###++#./..###.###..", // mécanique renforcée
        "..#######../..#@@*@@#../..#@:::@@../..#@:@:@#../..#@:::@@../...#@@@#.../....#@#..../.....#.....", // protection
        ".....#...../....#@#..../...#@@@#.../..#@@*@@#../.###***###./...#***#.../..#@@@#..../.#@@@#...../..###......", // énergie héroïque
        "...#####.../..#++*++#../.#++###++#./.#++#@#++#./.#+##@##+#./..#@***@#../...#####.../..#:::::#../..#######..", // sapeur
        "..#..#..#../..#######../.#+*+*+*+#./.#++###++#./##++#*#++##/.#++###++#./.#+*+*+*+#./..#######../.....#.....", // mécaniste
        "..#####..../..#++*#..../..#####..../....+#...../....+#...../....+#...../..#@*@@@#../..#@@@@@#../..#######..", // reforge
        "...@...@.../..@.....@../.@..@@@..@./.@.@...@.@./@.@..*..@.@/.@.@...@.@./.@..@@@..@./..@.....@../...@...@...", // impulsion
        "..#######../..#@@*@@#../..#@#:#@#../..#@#@#@#../..#@#:#@#../..#@@*@@#../...#@@@#.../....#@#..../.....#.....", // blindage runique
    };
    private static final String[] ITEMS={"..##.....##./.#+##...##+#/.#++#####++#/##+:::*:::+#/#::+::+::+:#/#::+::+::+:#/.#::#@#:::#./.#::###:::#./.#::+::+::#./.#::+::+::#./.##+++++###./..########..","...###....../..#+*#....../.#+##+##..../.#++##++#.../..##+##++#../...#@@#++#../...#@@#++#../..##+##+##../.#++#..##.../.###......../............"};
    private static final String KEY="#+*:@~";
    private static final int[] COLOR={0xff171d24,0xffa98c60,0xffe6d9ac,0xff667c8b,0xff8ad1ce,0xff9e4a4b};
    static BufferedImage draw(String glyph,int scale){
        String[] rows=glyph.split("/");
        int width=0;for(String r:rows)width=Math.max(width,r.length());
        if(width>16||rows.length>16)throw new IllegalArgumentException("Invalid icon grid");
        int x0=(16-width)/2,y0=(16-rows.length)/2;
        BufferedImage out=new BufferedImage(16*scale,16*scale,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<rows.length;y++)for(int x=0;x<rows[y].length();x++){
            int key=KEY.indexOf(rows[y].charAt(x));if(key<0)continue;
            int c=COLOR[key];
            for(int v=0;v<scale;v++)for(int u=0;u<scale;u++){
                int q=c;
                if(scale==2&&key==1&&u==v&&(x+y)%3==0)q=0xffbea171;
                out.setRGB((x0+x)*scale+u,(y0+y)*scale+v,q);
            }
        }
        return out;
    }
    static BufferedImage icon(int id,int scale){return draw(GLYPHS[id],scale);}
    static BufferedImage item(int id){return draw(ITEMS[id],2);}
    static BufferedImage atlas(int scale){
        BufferedImage out=new BufferedImage(96*scale,80*scale,BufferedImage.TYPE_INT_ARGB);
        for(int i=0;i<GLYPHS.length;i++){
            int size=16*scale;
            out.setRGB(i%6*size,i/6*size,size,size,icon(i,scale).getRGB(0,0,size,size,null,0,size),0,size);
        }
        return out;
    }
    static void install(Path dest)throws IOException{
        Path base=dest.resolve("interfaces/abyss_forge_icons.png"),hd=dest.resolve("abyss_hd/interfaces/abyss_forge_icons.png.png");
        Files.createDirectories(base.getParent());Files.createDirectories(hd.getParent());
        if(!ImageIO.write(atlas(1),"png",base.toFile())||!ImageIO.write(atlas(2),"png",hd.toFile()))throw new IOException("Forge icons encoding failed");
    }
}

/** Retouch of existing engraved drawings, not a new sprite or a global darkness filter.
 * Preserve the original alpha and the brightest weapon/magic highlights.
 * Lower middle tones, slightly mute warm materials, keep class-specific cool accents. */
final class FallenPalette {
    private static int clamp(int n){return Math.max(0,Math.min(255,n));}
    static int light(int r,int g,int b){return (54*r+183*g+19*b)/256;}
    static int shade(int c,String hero){
        int a=c>>>24;if(a==0)return 0;
        int r=c>>16&255,g=c>>8&255,b=c&255,y=light(r,g,b);
        int gain=y<64?84:y<128?84+(y-64)*6/64:y<208?90+(y-128)*9/80:99;
        int chroma=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));
        boolean energy=b>r+22&&g>r+12&&y>115;
        if(energy)gain=Math.max(gain,97);
        int saturation=energy?100:hero.equals("rogue")?94:91;
        int cool=y>=208||energy?0:Math.min(7,(208-y)/20);
        r=clamp((y+(r-y)*saturation/100)*gain/100-cool);
        g=clamp((y+(g-y)*saturation/100)*gain/100);
        b=clamp((y+(b-y)*saturation/100)*gain/100+cool);
        return a<<24|r<<16|g<<8|b;
    }
}

/** Sewers: seven separately authored raster designs, rendered into the exact
 * upstream TextureFilm slots at 4x. Unknown/unused variants retain their previous
 * derivative. All geometry is deterministic and independent of gameplay RNG. */
final class CreatureArt {
    // width, height, atlas width, atlas height, variants: first slot, frame count
    private static final Map<String,int[]> SPECS=Map.ofEntries(
        Map.entry("rat",new int[]{16,15,256,64,0,15,16,15}),
        Map.entry("gnoll",new int[]{12,15,256,64,0,11,42,11}),
        Map.entry("crab",new int[]{16,16,256,64,0,14,32,14}),
        Map.entry("snake",new int[]{12,11,256,16,0,14}),
        Map.entry("slime",new int[]{14,12,128,32,0,8,9,8}),
        Map.entry("swarm",new int[]{16,16,256,16,0,15}),
        Map.entry("goo",new int[]{20,14,256,16,0,11}),
        Map.entry("skeleton",new int[]{12,15,256,32,0,17}),
        Map.entry("thief",new int[]{12,13,256,32,0,13,21,13}),
        Map.entry("dm100",new int[]{16,14,256,32,0,16,16,16}),
        Map.entry("guard",new int[]{12,16,256,16,0,15}),
        Map.entry("necromancer",new int[]{16,16,256,64,0,13,16,13}),
        Map.entry("tengu",new int[]{14,16,256,16,0,11}),
        Map.entry("bat",new int[]{15,15,128,16,0,7}),
        Map.entry("brute",new int[]{12,16,256,32,0,11,21,11}),
        Map.entry("shaman",new int[]{12,15,256,64,0,11,21,11,42,11,63,11}),
        Map.entry("spinner",new int[]{16,16,256,16,0,10}),
        Map.entry("dm200",new int[]{21,18,256,64,0,12,12,12,24,12}),
        Map.entry("dm300",new int[]{25,22,256,64,0,8,10,6}),
        Map.entry("ghoul",new int[]{12,14,256,16,0,14}),
        Map.entry("monk",new int[]{15,14,256,32,0,17}),
        Map.entry("warlock",new int[]{12,15,256,16,0,11}),
        Map.entry("golem",new int[]{17,19,256,32,0,14}),
        Map.entry("elemental",new int[]{12,14,512,32,0,14,14,14,28,14,42,14,56,14}),
        Map.entry("king",new int[]{16,16,256,16,0,16}),
        Map.entry("succubus",new int[]{12,15,256,16,0,13}),
        Map.entry("eye",new int[]{16,18,256,32,0,10}),
        Map.entry("scorpio",new int[]{17,17,256,64,0,11}),
        Map.entry("ripper",new int[]{15,14,256,16,0,17}),
        Map.entry("spawner",new int[]{16,16,256,16,0,16}),
        Map.entry("yog",new int[]{20,19,256,32,0,10}),
        Map.entry("yog_fists",new int[]{24,17,256,128,0,7,10,7,20,7,30,7,40,7,50,7})
    );
    private static String key(String path){return path.startsWith("sprites/")&&path.endsWith(".png")?path.substring(8,path.length()-4):"";}
    static boolean supports(String path){return SPECS.containsKey(key(path));}
    static int[] spec(String path){return SPECS.get(key(path)).clone();}
    static boolean authored(int[] spec,int slot){
        for(int i=4;i<spec.length;i+=2)if(slot>=spec[i]&&slot<spec[i]+spec[i+1])return true;
        return false;
    }
    static BufferedImage render(String path,BufferedImage source){
        String name=key(path);int[] spec=SPECS.get(name);
        if(spec==null||source.getWidth()!=spec[2]||source.getHeight()!=spec[3])
            throw new IllegalArgumentException("Unexpected creature atlas: "+path);
        int w=spec[0]*4,h=spec[1]*4,cols=spec[2]/spec[0];
        // Preserve all unowned cells (including any legacy variant) at the same UV.
        BufferedImage previous=AbyssArt.transform(source,path);
        BufferedImage out=new BufferedImage(spec[2]*4,spec[3]*4,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)
            out.setRGB(x,y,previous.getRGB(x*previous.getWidth()/out.getWidth(),y*previous.getHeight()/out.getHeight()));
        for(int v=4;v<spec.length;v+=2)for(int f=0;f<spec[v+1];f++){
            int slot=spec[v]+f;
            BufferedImage frame=frame(name,f,(v-4)/2,w,h);
            out.setRGB((slot%cols)*w,(slot/cols)*h,w,h,frame.getRGB(0,0,w,h,null,0,w),0,w);
        }
        return out;
    }
    private static int rgb(int c){return 0xff000000|c;}
    private static final int INK=0x171d24, BONE=0xc4baa1, RED=0xe99172;
    private static final class Ink implements AutoCloseable{
        final BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);
        final java.awt.Graphics2D g=im.createGraphics();
        Ink(){g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_OFF);g.setStroke(new java.awt.BasicStroke(1));}
        void color(int c){g.setColor(new java.awt.Color(rgb(c),true));}
        void poly(int c,int... p){int[] x=new int[p.length/2],y=x.clone();for(int i=0;i<x.length;i++){x[i]=p[2*i];y[i]=p[2*i+1];}color(c);g.fillPolygon(x,y,x.length);color(INK);g.drawPolygon(x,y,x.length);}
        void patch(int c,int... p){int[] x=new int[p.length/2],y=x.clone();for(int i=0;i<x.length;i++){x[i]=p[2*i];y[i]=p[2*i+1];}color(c);g.fillPolygon(x,y,x.length);}
        void line(int c,int width,int... p){color(c);g.setStroke(new java.awt.BasicStroke(width,java.awt.BasicStroke.CAP_ROUND,java.awt.BasicStroke.JOIN_ROUND));for(int i=2;i<p.length;i+=2)g.drawLine(p[i-2],p[i-1],p[i],p[i+1]);g.setStroke(new java.awt.BasicStroke(1));}
        void dot(int c,int x,int y,int size){color(c);g.fillRect(x,y,size,size);}
        void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);color(INK);g.drawOval(x,y,w,h);}
        public void close(){g.dispose();}
    }
    private static BufferedImage frame(String name,int f,int variant,int w,int h){
        int death=-1;
        switch(name){
            case "rat":if(f>=11)death=f-11;break;
            case "gnoll":if(f>=8)death=f-8;break;
            case "crab":if(f>=10)death=f-10;break;
            case "snake":if(f>=11)death=f-11;break;
            case "slime":if(f==7)death=3;break; // 5/6 are attack frames too
            case "swarm":if(f>=10)death=f-10;break;
            case "goo":if(f>=5&&f<=7)death=f-5;break; // frame 7 also pump burst
            case "skeleton":if(f>=10&&f<=13)death=f-10;break;
            case "thief":if(f>=5&&f<=9)death=f-5;break;
            case "dm100":if(f>=10)death=f-10;break;
            case "guard":if(f>=11)death=f-11;break;
            case "necromancer":if(f>=9)death=f-9;break;
            case "tengu":if(f>=8)death=f-8;break;
            case "brute":case "shaman":if(f>=8)death=f-8;break;
        }
        try(Ink a=new Ink()){
            switch(name){
                case "rat":rat(a,death<0?f:0,variant);break;
                case "gnoll":gnoll(a,death<0?f:0,variant);break;
                case "crab":crab(a,death<0?f:0,variant);break;
                case "snake":snake(a,death<0?f:0);break;
                case "slime":slime(a,f,variant,false);break;
                case "swarm":swarm(a,f);break;
                case "goo":slime(a,f,1,true);break;
                case "skeleton":skeleton(a,f);break;
                case "thief":prisoner(a,death<0?f:0,variant);break;
                case "dm100":machine(a,f,variant);break;
                case "guard":guard(a,death<0?f:0);break;
                case "necromancer":necro(a,f,variant);break;
                case "tengu":tengu(a,f);break;
                case "bat":bat(a,f);break;
                case "brute":brute(a,death<0?f:0,variant);break;
                case "shaman":shaman(a,death<0?f:0,variant);break;
                case "spinner":spinner(a,f);break;
                case "dm200":miningEngine(a,f,variant,false);break;
                case "dm300":miningEngine(a,f,variant,true);break;
                case "ghoul":cityUndead(a,f,0);break;
                case "monk":cityUndead(a,f,1);break;
                case "warlock":cityUndead(a,f,2);break;
                case "king":cityUndead(a,f,3);break;
                case "golem":stoneGolem(a,f);break;
                case "elemental":elemental(a,f,variant);break;
                case "succubus":succubus(a,f);break;
                case "eye":abyssEye(a,f,false);break;
                case "yog":abyssEye(a,f,true);break;
                case "scorpio":scorpio(a,f);break;
                case "ripper":ripper(a,f);break;
                case "spawner":spawner(a,f);break;
                case "yog_fists":fist(a,f,variant);break;
                default:throw new IllegalArgumentException(name);
            }
            BufferedImage src=name.equals("crab")||name.equals("spinner")
                    ?V4ChitinArt.render(name,death<0?f:0,variant)
                    :name.equals("eye")||name.equals("yog")||name.equals("yog_fists")
                    ?V4BossArt.render(name,f,variant):a.im;
            // Species-specific living poses; collapse/dissolution is limited to death slots.
            if(death>=0&&Set.of("rat","gnoll","crab","snake","thief","guard","brute","shaman").contains(name)){
                BufferedImage fallen=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);
                java.awt.Graphics2D g=fallen.createGraphics();
                g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                int height=death==0?43:death==1?28:name.equals("rat")&&death==3?11:16;
                g.drawImage(src,1,60-height,62,height,null);g.dispose();
                src=fallen;
            }
            // M6c2: each material has a different interior cluster pattern.
            int[] p=src.getRGB(0,0,64,64,null,0,64),q=CreatureMaterialFinish.finish(name,p,64,64);
            q=V4MaterialFinish.volume(q,64,64,false);
            BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
            for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){
                int xx=x*64/w,yy=y*64/h,c=q[yy*64+xx];
                if((c>>>24)==0)continue;
                int empty=0;
                for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){
                    int nx=xx+d[0],ny=yy+d[1];
                    if(nx<0||nx>=64||ny<0||ny>=64||(q[ny*64+nx]>>>24)==0)empty++;
                }
                if(empty>=2)c=(c&0xffffff)|0xbf000000;
                out.setRGB(x,y,c);
            }
            return out;
        }
    }

    private static void skeleton(Ink a,int f){
        int bone=0xc4baa1,dark=0x6f6b66,iron=0x52636c;
        if(f>=10&&f<=13){
            int stage=f-10;
            a.oval(bone,8+stage*3,45+stage*2,15,11);
            a.line(INK,5,21,52,43,52);a.line(bone,3,21,52,43,52);
            a.line(bone,3,29,44+stage,35,55,50,53);
            a.line(iron,3,42,42+stage*3,58,51);
            if(stage<2)a.line(bone,4,22,44,31,34+stage*7);
            return;
        }
        int step=f>=4&&f<=9?(f%3-1)*5:0,bob=f%2;
        for(int k=0;k<2;k++){
            int x=28+k*10,d=k==0?step:-step;
            a.line(INK,7,x,36,x+d,48,x+d+3,57);a.line(bone,4,x,36,x+d,48,x+d+3,57);
            a.line(dark,3,x+d-3,58,x+d+8,58);
        }
        a.line(INK,8,33,18,33,38);a.line(dark,5,33,18,33,38);
        a.poly(dark,23,20,39,20,43,27,38,34,27,34,22,29);
        for(int k=0;k<4;k++)a.line(bone,2,24,21+k*3,29,23+k*3,37,23+k*3,41,20+k*3);
        a.poly(bone,26,34,39,34,40,39,34,42,25,39);
        a.line(bone,5,23,21,15,30,18,39);
        int hx=f>=14?48+(f-14)*3:44,hy=f==14?23:f==15?27:36;
        a.line(INK,7,40,22,43,28,hx,hy);a.line(bone,4,40,22,43,28,hx,hy);
        a.line(INK,5,hx,hy,hx-6,hy-19);a.line(iron,3,hx,hy,hx-6,hy-19);a.line(0xa6b8bf,1,hx-1,hy-4,hx-6,hy-19);
        a.oval(bone,23,4+bob,21,18);a.poly(bone,28,17+bob,40,16+bob,38,23+bob,30,23+bob);
        a.dot(INK,28,11+bob,5);a.dot(INK,38,11+bob,4);a.dot(RED,30,12+bob,2);
        a.line(dark,1,29,19+bob,37,19+bob);a.line(INK,1,33,15+bob,33,17+bob);
    }
    private static void prisoner(Ink a,int f,int v){
        int cloth=v==0?0x55464a:0x544d65,skin=0xa2907a,leather=0x453b3c;
        int bob=f%2,step=f>=2&&f<=4?(f%3-1)*5:0;
        a.poly(cloth,22,14,34,16,40,30,32,45,14,51,17,34,15,23);
        a.line(0x87717b,1,21,20,19,35,15,48);
        a.poly(leather,21,34,30,33,28+step,50,34+step,57,20+step,58,17+step,48);
        a.poly(0x605752,32,34,40,36,37-step,49,44-step,57,32-step,58,27-step,48);
        a.poly(leather,23,19+bob,34,17+bob,43,25,39,35,28,39,19,32);
        a.patch(0x7d6c5a,23,21,31,19,35,23,30,30,22,29);
        a.line(0xa28b6e,2,24,21,36,32);a.line(INK,3,21,34,39,35);
        a.poly(cloth,17,11+bob,22,3+bob,33,4+bob,40,11+bob,39,20+bob,29,23+bob,19,18+bob);
        a.poly(INK,24,9+bob,34,8+bob,38,13+bob,35,19+bob,27,18+bob);
        a.patch(skin,29,11+bob,35,11+bob,35,15+bob,31,18+bob);
        a.dot(0xddbc90,33,12+bob,2);
        a.line(leather,6,22,23,15,32,19,39);
        a.oval(0x8c785f,12,35,13,14);a.line(0xc3ac83,1,16,37,22,37);
        int hx=f==10?44:f==11?53:f==12?49:46,hy=f==10?14:f==11?28:f==12?42:37;
        a.line(INK,7,39,24,42,30,hx,hy);a.line(skin,4,39,24,42,30,hx,hy);
        a.line(0xb7b8b2,3,hx,hy,Math.min(61,hx+8),Math.max(3,hy-12));
        if(v==1)a.line(0xbfb5aa,1,22,6,31,5,37,10);
    }
    private static void machine(Ink a,int f,int v){
        int iron=v==0?0x52636c:0x6a626c,bright=v==0?0xa4b4ba:0xa99eb9;
        if(f>=10){int q=f-10;for(int k=0;k<6-q/2;k++){int x=8+(k*11+q*3)%48,y=45+(k*5+q)%13;a.poly(iron,x,y,x+7,y-3,x+10,y+3,x+3,y+5);a.dot(bright,x+2,y,2);}return;}
        int step=f>=6?(f%3-1)*3:0;
        a.poly(0x343b43,10,40,23,38,27,53,19,58,7,55);
        a.poly(0x343b43,38,38,53,40,57,54,46,58,35,53);
        for(int k=0;k<4;k++){a.line(iron,2,10+k*3,45+step,11+k*3,53);a.line(iron,2,41+k*3,45-step,41+k*3,53);}
        a.poly(iron,12,25,20,17,43,17,52,26,49,44,40,50,23,50,14,43);
        a.patch(0x344653,21,28,42,28,45,42,39,47,24,45);
        a.line(bright,2,15,25,23,19,40,19,48,25);
        a.poly(iron,21,8,29,4,40,6,44,15,38,23,26,23,20,17);
        a.patch(INK,25,10,40,10,40,17,25,17);a.dot(f==5?0xcfffe1:0x80d4c0,31,11,f==5?6:4);
        for(int k=0;k<3;k++)a.line(0x829398,2,25,33+k*4,40,33+k*4);
        for(int x:new int[]{21,43}){a.dot(INK,x,30,3);a.dot(0xa98c60,x,30,1);}
        int y=f>=2&&f<=4?22:34;
        a.line(INK,9,48,29,56,y);a.line(iron,5,48,29,56,y);a.dot(bright,55,y-2,4);
        if(f==5){a.line(0xa1e9e1,1,36,11,48,5,55,10,61,5);a.line(0xa1e9e1,1,39,15,49,20,59,16);}
    }
    private static void guard(Ink a,int f){
        int steel=0x52636c,light=0xa2adb1,cloth=0x473b45;
        int step=f>=2&&f<=7?(f%3-1)*4:0;
        a.poly(cloth,24,12,33,13,37,34,31,52,11,56,17,34);
        a.poly(0x303743,22,35,30,35,29+step,49,35+step,57,21+step,58);
        a.poly(steel,33,35,42,35,39-step,49,45-step,57,33-step,58);
        a.poly(steel,21,16,32,13,42,17,46,28,39,39,26,40,19,31);
        a.line(light,2,23,20,31,16,40,20);a.line(0x333943,2,32,18,32,36);
        a.line(0x879a9e,1,25,26,30,29,25,32);a.dot(0xa98c60,36,29,2);
        a.poly(0x414c58,23,4,32,1,41,6,44,13,38,20,26,20,21,12);
        a.patch(INK,24,10,40,10,38,14,26,14);a.dot(RED,34,11,3);
        a.poly(steel,10,22,23,19,29,25,27,44,20,52,12,44,8,31);
        a.line(light,2,12,25,22,22,26,26);a.line(0x987b58,2,18,27,18,42);a.line(0x987b58,2,13,33,23,33);
        int hx=f>=8?48+(f-8)*3:46,hy=f==8?13:f==9?24:35;
        a.line(INK,8,41,22,hx,hy);a.line(steel,5,41,22,hx,hy);
        a.line(INK,4,hx,hy,hx-4,Math.max(3,hy-25));a.line(light,2,hx,hy,hx-4,Math.max(3,hy-25));
    }
    private static void necro(Ink a,int f,int v){
        int robe=v==0?0x4d4054:0x415967,trim=v==0?0x9b8064:0x8ec0b9,energy=v==0?0xb7a6ce:0xa7e3d9;
        if(f>=9){int q=f-9;a.poly(robe,16+q*3,39+q*3,30,37+q*5,45-q,44+q*2,50,56,15,56);a.line(trim,1,24,49,38,51);return;}
        int bob=f%2,step=f>=2&&f<=4?f%2*4:0;
        a.poly(robe,22,14+bob,35,13+bob,43,25,40,41,48+step,56,10+step,56,20,39,15,25);
        a.patch(0x282e3a,26,23,33,20,36,39,42,54,23,54);
        a.line(trim,2,20,19,23,35,17,53);a.line(trim,1,37,19,38,39,43,54);
        a.poly(robe,18,10+bob,24,3+bob,35,3+bob,42,10+bob,39,22+bob,28,23+bob,19,18+bob);
        a.patch(INK,24,10+bob,36,8+bob,38,16+bob,32,20+bob,25,18+bob);
        a.dot(energy,28,13+bob,3);a.dot(energy,35,13+bob,2);
        int hy=f>=5?20-(f-5)*2:35;
        a.line(INK,7,39,22,48,hy);a.line(robe,4,39,22,48,hy);
        a.line(INK,5,50,7,50,57);a.line(trim,2,50,7,50,57);
        a.oval(0x343343,44,2,12,13);a.dot(energy,48,5,5);
        if(f>=5){for(int k=0;k<4;k++){int x=6+k*4,y=16+(k*7+f)%17;a.dot(energy,x,y,2);}}
    }
    private static void tengu(Ink a,int f){
        if(f>=8){int q=f-8;a.poly(0x55414b,12,32+q*7,26,29+q*8,40,37+q*5,54,54,12,57);a.oval(BONE,18+q*5,39+q*4,14,12);return;}
        int step=f>=2&&f<=5?(f%3-1)*7:0;
        a.poly(0x513742,21,13,32,14,39,28,30,48,7,52,14,32,12,22);
        a.poly(0x333743,21,33,31,33,28+step,47,35+step,56,20+step,58);
        a.poly(0x4e5059,33,33,42,35,39-step,47,45-step,56,32-step,58);
        a.poly(0x454954,19,19,30,14,42,18,45,27,38,36,26,38,18,28);
        a.line(0x948080,2,22,21,31,16,40,21);a.line(0x82545c,3,22,33,40,34);
        a.poly(0x252b37,21,5,31,1,42,5,46,13,40,22,28,23,20,16);
        a.poly(0xbfb4a0,25,8,35,6,42,10,41,17,35,21,27,17);
        a.patch(0x673e48,27,10,31,11,31,14,26,13);a.patch(INK,35,10,39,11,38,14,34,13);a.poly(0xc6b4a0,32,12,37,15,32,18,29,16);
        a.line(0x343a44,6,21,22,14,29,17,36);
        int x=f==6?47:f==7?56:45,y=f==6?14:f==7?26:34;
        a.line(INK,7,40,22,x,y);a.line(0x64727a,4,40,22,x,y);
        a.poly(0x9eafb4,x-5,y,x-1,y-2,x,y-6,x+2,y-2,x+6,y,x+2,y+2,x,y+6,x-2,y+2);
    }

    private static void bat(Ink a,int f){
        int skin=0x5d4751,membrane=0x674957,fur=0x33303c,edge=0xa58381;
        if(f>=4){
            int d=f-4,y=43+d*4;
            a.poly(skin,5,y+5,16,y-3,26,y,33,y+4,42,y-1,57,y+5,49,58,14,58);
            a.oval(fur,25,y-3,14,12);a.line(edge,1,13,y+4,22,y+1,28,y+4);return;
        }
        int rise=f==0?0:f==1?14:f==2?5:10;
        for(int side:new int[]{-1,1}){
            int x=32+side*28;
            a.poly(membrane,32,27,32+side*10,13+rise,x,4+rise,x-side*2,36+rise/2,32+side*17,29+rise,32+side*11,43,32,37);
            a.patch(skin,32+side*3,26,32+side*10,17+rise,x-side*3,9+rise,32+side*17,27+rise,32+side*9,33);
            a.line(edge,2,32,28,32+side*10,14+rise,x,4+rise);
            a.line(0x392c36,2,32+side*10,15+rise,32+side*17,29+rise);
            a.line(0x392c36,1,32,29,32+side*11,42);
        }
        a.oval(fur,25,24,15,24);a.poly(fur,23,22,23,10,29,18,36,17,42,10,41,23,38,31,26,31);
        a.dot(RED,27,22,3);a.dot(RED,35,22,3);
        if(f>=2){a.patch(INK,28,28,37,28,35,35,30,35);a.dot(BONE,29,29,2);a.dot(BONE,35,29,2);}
        a.line(0x91746b,2,28,42,25,49);a.line(0x91746b,2,36,42,39,49);
    }
    private static void brute(Ink a,int f,int v){
        int fur=0x766354,leather=0x493637,steel=0x5e6f77,edge=0xaeb4a9;
        int step=f>=4?(f%3-1)*4:0,bob=f%2;
        a.poly(leather,14,22,25,18,33,23,29,43,12,51,9,38);
        a.poly(0x423e40,16,36,28,35,25+step,49,31+step,57,15+step,58);
        a.poly(fur,33,35,46,36,42-step,50,48-step,57,33-step,58);
        a.poly(fur,13,16+bob,24,11+bob,41,12+bob,51,23,46,37,33,43,18,37);
        a.patch(0x96806a,18,17+bob,26,14+bob,37,15+bob,43,21,30,23,18,25);
        a.poly(leather,17,31,44,31,45,38,32,43,20,38);
        a.poly(steel,23,27,30,24,36,28,33,35,25,35);
        a.poly(0x4c423c,25,9+bob,27,2+bob,34,6+bob,44,2+bob,46,13+bob,49,18+bob,44,25+bob,31,23+bob,24,16+bob);
        a.poly(fur,28,9+bob,35,8+bob,43,13+bob,47,18+bob,43,22+bob,32,21+bob);
        a.dot(RED,39,14+bob,3);a.dot(INK,46,18+bob,2);a.line(BONE,2,41,21,42,25);
        if(v==1){
            a.poly(steel,7,23,19,19,28,24,27,43,18,55,8,45,4,32);
            a.line(edge,2,8,25,19,21,25,25);a.line(0x9a7850,2,17,26,17,44);
            a.poly(steel,39,15,46,17,51,24,46,29,40,25);
        }else{
            a.line(INK,10,16,21,10,33,15,41);a.line(fur,6,16,21,10,33,15,41);
        }
        int hx=f==2?46:f==3?53:47,hy=f==2?22:f==3?34:39;
        a.line(INK,12,45,23,hx,hy);a.line(fur,8,45,23,hx,hy);
        a.line(INK,7,hx,hy,hx-5,Math.max(3,hy-19));a.line(0x725542,4,hx,hy,hx-5,Math.max(3,hy-19));
        int y=Math.max(2,hy-24);
        a.poly(steel,hx-12,y+6,hx-6,y,hx+3,y+1,Math.min(61,hx+6),y+9,hx-7,y+11);
        a.line(edge,2,hx-10,y+6,hx-6,y+2,hx+2,y+3);
    }
    private static void shaman(Ink a,int f,int v){
        int[] hue={0xa24b4c,0x597ca6,0x9265ab,0xb88955};
        int[] glow={0xf0a09b,0x9fd9f4,0xd1a6f1,0xf5c38b};
        int cloth=hue[v],energy=glow[v],bob=f%2,step=f>=4?(f%3-1)*3:0;
        a.poly(0x332e37,23,15,35,14,44,24,39,39,48+step,56,11+step,56,20,39,15,25);
        a.poly(cloth,22,17,35,16,38,26,34,38,40+step,53,19+step,53,24,37,18,25);
        a.line(0x9b8064,2,22,18,26,34,22,49);a.line(energy,1,34,19,32,37,37,51);
        a.poly(0x51483e,22,9+bob,25,2+bob,32,7+bob,40,3+bob,42,13+bob,46,20+bob,39,25+bob,27,23+bob,21,17+bob);
        a.poly(BONE,25,10+bob,33,8+bob,41,13+bob,43,19+bob,37,23+bob,27,20+bob);
        a.dot(INK,29,13+bob,4);a.dot(INK,37,13+bob,4);a.dot(energy,30,14+bob,2);a.dot(energy,38,14+bob,2);
        a.line(cloth,2,28,20+bob,35,22+bob,40,19+bob);
        a.line(0x685744,6,17,24,12,34,17,41);
        int hx=f==3?50:46,hy=f==2?18:f==3?23:36;
        a.line(INK,8,39,23,hx,hy);a.line(0x806a54,5,39,23,hx,hy);
        a.line(INK,5,51,8,50,57);a.line(0x8c785a,3,51,8,50,57);
        a.poly(cloth,46,8,51,1,57,8,51,17);a.poly(energy,48,8,51,4,54,8,51,13);
        if(f==2||f==3){a.line(energy,1,45,8,40,4,43,1);a.dot(energy,56,18,2);a.dot(energy,43,15,2);}
    }
    private static void spinner(Ink a,int f){
        int carapace=0x515c51,shade=0x303a39,edge=0x9a9e77;
        int collapse=f>=6?f-5:0,step=f==2?-4:f==3?4:0;
        int y0=collapse>0?36+collapse*2:29;
        for(int side:new int[]{-1,1})for(int k=0;k<4;k++){
            int y=y0-8+k*7,x=32+side*(11+k%2*3),tip=32+side*(24+k%2*3);
            int joint=collapse>0?y+3:y-8+step*(k%2==0?1:-1);
            a.line(INK,5,x,y,32+side*21,joint,tip,Math.min(60,y+7+collapse*2));
            a.line(shade,3,x,y,32+side*21,joint,tip,Math.min(60,y+7+collapse*2));
            a.line(edge,1,x,y,32+side*21,joint);
        }
        int top=collapse>0?y0-9:10;
        a.oval(carapace,18,top,29,Math.max(12,y0-top+9));
        a.patch(0x7d886c,23,top+4,32,top+2,40,top+6,37,top+12,26,top+10);
        a.line(shade,2,22,top+14,31,top+17,42,top+13);
        a.oval(shade,22,y0+1,22,16);a.dot(RED,26,y0+6,3);a.dot(RED,35,y0+6,3);
        if(collapse==0){int bite=f==4||f==5?5:0;a.line(BONE,2,27,y0+11,24-bite,y0+17);a.line(BONE,2,38,y0+11,41+bite,y0+17);}
    }
    private static void miningEngine(Ink a,int f,int v,boolean boss){
        int steel=v==0?0x52636c:v==1?0x75616a:0x696e80;
        int light=v==0?0x9daeb1:v==1?0xc0a1a1:0xadafc6;
        int core=boss?(v==0?0x9fca7a:0xf2a155):v==0?0xa9d28a:v==1?0xe1b078:0xc9a3df;
        if(!boss&&f>=9){
            int q=f-9;
            for(int k=0;k<6-q;k++){int x=4+(k*11+q*7)%46,y=44+(k*7+q)%12;a.poly(steel,x,y,x+8,y-4,x+12,y+3,x+3,y+5);a.line(light,1,x+1,y,x+8,y-2);}
            a.dot(core,30,49,Math.max(1,5-q*2));return;
        }
        int step=(f%2)*2;
        a.poly(0x303940,5,40,18,37,26,47,23,57,5,57,2,51);
        a.poly(0x303940,38,40,53,37,61,46,59,57,39,57,35,50);
        for(int k=0;k<5;k++){a.line(steel,3,6+k*3,44+step,7+k*3,54);a.line(steel,3,40+k*3,44-step,41+k*3,54);}
        int top=boss?5:12;
        a.poly(steel,10,24,18,top+5,42,top,52,top+7,56,24,52,43,43,49,20,49,10,40);
        a.patch(0x303c45,19,26,43,26,48,40,42,46,22,46);
        a.line(light,2,13,24,20,top+7,40,top+3,49,top+8,54,24);
        a.poly(steel,20,top+8,40,top+5,46,top+17,40,top+23,22,top+23,17,top+16);
        a.patch(INK,23,top+11,39,top+10,41,top+17,23,top+18);
        a.dot(core,28,top+12,9);a.dot(0xe4ddbd,30,top+13,3);
        for(int k=0;k<4;k++)a.line(steel,2,24,31+k*3,41,31+k*3);
        for(int x:new int[]{20,43}){a.dot(INK,x,42,3);a.dot(0xa98c60,x,42,1);}
        boolean attack=boss?f>=3&&f<=5:f>=4&&f<=6;
        boolean vent=boss?f>=6:f>=7&&f<=8;
        int armY=attack?20+(f%3)*8:35,armX=attack?51:45;
        a.line(INK,10,47,27,armX,armY);a.line(steel,7,47,27,armX,armY);
        a.poly(steel,armX-4,armY-4,armX+5,armY-6,Math.min(61,armX+10),armY+1,armX+6,armY+8,armX-4,armY+5);
        a.line(light,2,armX-2,armY-3,armX+5,armY-4);
        if(boss){a.poly(steel,3,17,10,9,16,17,15,30,6,34,2,26);a.line(light,2,5,18,10,12,14,18);}
        if(vent){for(int k=0;k<5;k++){int x=3+k*4,y=13+(f+k*3)%11;a.oval(core,x,y,3+k%2,3+k%2);}}
        if(boss&&v==1){a.line(core,2,12,24,18,18,22,23);a.line(core,2,42,24,47,18,53,26);a.dot(core,20,40,3);a.dot(core,43,40,3);}
    }

    /** Distinct dwarf silhouettes with native crumple, kick, cast and death slots. */
    private static void cityUndead(Ink a,int f,int type){
        int skin=type==0?0x887d70:type==1?0xa29379:0x9b9880;
        int cloth=new int[]{0x48433f,0x64584d,0x3e344e,0x542f43}[type];
        int trim=new int[]{0x877361,0x9c8060,0x8c779f,0xa18b58}[type];
        int last=type==0?10:type==1?7:type==2?7:12;
        boolean dead=type==1?f>=7&&f<=10:f>=last;
        if(dead){
            int stage=f-last,y=30+Math.min(4,stage)*6;
            a.poly(cloth,10,y+12,21,y,33,y+4,43,y+13,55,56,9,57);
            a.oval(skin,17+stage*3,Math.min(47,y-6),15,12);
            a.line(trim,1,14,Math.min(55,y+13),28,Math.min(56,y+16),43,55);
            if(type==3)a.poly(0x9d8451,40,47,44,41,48,46,53,42,55,52,40,54);
            if(type==2)a.line(0x6d5969,3,33,51,55,44);
            return;
        }
        int bob=f%2,step=(f%3-1)*4;
        boolean walk=type==0?f>=2&&f<=7:type==1?f>=11:type==2?f>=2&&f<=4:f>=3&&f<=8;
        if(!walk)step=0;
        a.poly(cloth,17,18,29,13,39,20,41,36,32,46,14,55,11,45);
        a.poly(0x36333b,21,34,30,35,27+step,49,32+step,57,20+step,58,16+step,49);
        a.poly(type==1?0x67554a:0x4f4b4c,32,34,40,36,38-step,49,43-step,57,31-step,58);
        if(type==1&&(f==5||f==6)){
            a.poly(0x6f5947,32,34,38,33,46,24,55,26,60,31,53,35,42,34,38,46);
            a.line(trim,2,39,34,48,27,56,28);
        }
        a.poly(cloth,18,18+bob,31,14+bob,42,20+bob,45,29,39,37,28,40,18,33);
        a.patch(type==0?0x62584d:type==1?0x84715a:type==2?0x655775:0x70495a,22,19,30,16,39,21,35,30,26,32,20,26);
        a.line(trim,2,22,20,27,32,23,37);a.line(trim,1,36,20,36,33);
        a.line(0x292a31,3,19,34,40,35);a.dot(trim,29,33,4);
        if(type==0){
            a.poly(skin,23,8+bob,29,3+bob,38,5+bob,43,12+bob,40,21+bob,29,24+bob,22,17+bob);
            a.patch(0x514b44,25,9+bob,29,6+bob,35,7+bob,32,11+bob);
            a.dot(0x9bc7a2,33,12+bob,3);a.dot(INK,39,12+bob,2);
            a.line(BONE,1,32,19+bob,39,18+bob);
            a.line(skin,6,19,22,12,31,16,40);
            int x=f==8?48:f==9?55:45,y=f==8?25:f==9?33:39;
            a.line(INK,8,40,23,x,y);a.line(skin,5,40,23,x,y);
            for(int k=0;k<3;k++)a.line(BONE,1,x,y+k,x+4,y-2+k);
        }else if(type==1){
            a.oval(skin,23,3+bob,20,20);a.patch(0x50443d,24,9+bob,27,5+bob,39,5+bob,42,9+bob,37,9+bob);
            a.line(0xc3b29a,2,25,13+bob,41,13+bob);
            a.dot(INK,29,12+bob,2);a.dot(INK,36,12+bob,2);
            a.line(INK,8,19,23,12,31,21,35);a.line(skin,5,19,23,12,31,21,35);
            int x=f==3?49:f==4?57:47,y=f==3?23:f==4?26:34;
            a.line(INK,8,40,23,x,y);a.line(skin,5,40,23,x,y);a.oval(trim,x-3,y-3,7,7);
            a.line(0xbcb2a0,1,x-3,y-1,x+2,y-1);
        }else{
            a.poly(type==2?cloth:0x393039,21,10+bob,26,2+bob,39,3+bob,45,11+bob,41,22+bob,30,25+bob,22,20+bob);
            a.patch(0x20232b,25,10+bob,39,9+bob,41,16+bob,34,21+bob,26,18+bob);
            a.dot(type==2?0xc0a1e2:0xde9176,29,13+bob,3);a.dot(type==2?0xc0a1e2:0xde9176,37,13+bob,3);
            int y=(type==2?f>=5:f>=9)?21:35;
            a.line(INK,8,40,23,49,y);a.line(cloth,5,40,23,49,y);
            a.line(INK,6,53,8,50,57);a.line(trim,3,53,8,50,57);
            if(type==2){
                a.poly(0x675178,46,8,53,1,59,8,53,16);a.dot(0xc3a3db,51,6,4);
                if(f>=5){a.dot(0xc3a3db,44,15,2);a.dot(0x9a8abe,60,18,2);}
            }else{
                a.poly(0xa58b54,22,6,21,0,28,5,33,0,38,5,44,1,43,11,23,11);
                a.dot(0x9f4b54,32,5,3);
                a.poly(0xa58b54,47,9,49,2,53,6,57,2,59,10,53,16);a.dot(0xd0b77a,52,7,3);
                a.poly(0x6d4357,15,22,20,20,25,27,20,33,14,29);
                a.line(trim,1,15,24,20,23,23,27);
            }
        }
    }
    private static void stoneGolem(Ink a,int f){
        int stone=0x607583,shadow=0x303d48,edge=0x8da4ad,energy=0xa7d6bc;
        if(f>=9){
            int stage=f-9;
            for(int k=0;k<7-stage;k++){
                int x=5+(k*13+stage*3)%45,y=42+(k*5+stage*2)%12;
                a.poly(stone,x,y,x+8,y-5,x+13,y+1,x+7,y+6,x+1,y+5);
                a.line(edge,1,x+1,y,x+7,y-3);
            }
            if(stage<3)a.dot(energy,31,50,3-stage);
            return;
        }
        int step=f>=2&&f<=5?(f%3-1)*4:0;
        a.poly(shadow,17,36,28,36,28+step,47,31+step,57,15+step,58,11+step,49);
        a.poly(stone,34,36,45,36,45-step,47,50-step,57,33-step,58,30-step,49);
        a.poly(stone,13,19,23,13,42,14,51,22,47,39,36,46,22,43,12,34);
        a.patch(edge,17,21,24,16,40,17,45,22,35,24,22,23);
        a.poly(shadow,23,25,39,24,44,33,37,40,26,39,20,33);
        a.poly(0x54786d,27,28,34,25,39,31,34,37,27,35);a.dot(energy,31,29,4);
        a.line(shadow,2,21,19,27,25,22,35);a.line(shadow,2,40,19,37,26,44,34);
        a.line(edge,1,18,29,20,32,18,35);a.line(shadow,1,29,17,31,21,30,24);
        a.poly(stone,19,5,27,1,40,4,45,12,38,20,24,20,18,13);
        a.patch(INK,23,9,40,9,39,14,25,14);a.dot(energy,27,10,3);a.dot(energy,35,10,3);
        a.poly(stone,6,20,14,17,21,26,17,39,9,45,3,36);
        a.line(edge,2,7,22,13,19,17,25);
        int x=f==6?51:f==7?56:48,y=f==6?18:f==7?31:39;
        a.poly(stone,42,19,51,20,x+4,y-4,Math.min(61,x+7),y+7,x-5,y+10,41,32);
        a.line(edge,2,44,21,50,23,x+1,y);
    }
    private static void elemental(Ink a,int f,int v){
        int[] body={0x9c4a31,0x447f65,0x476d8a,0x6f6895,0x655071};
        int[] light={0xf0ad61,0xa2e3bc,0xb5e1ed,0xd4c0f1,0xc992c6};
        int[] core={0xffdb9c,0xd1f3cf,0xe2f3ef,0xf0e3ff,0xe1b4e2};
        int b=body[v],l=light[v],c=core[v];
        if(f>=7){
            int stage=f-7,n=Math.max(1,8-stage);
            for(int k=0;k<n;k++){int x=10+(k*17+stage*3)%45,y=23+(k*9+stage*6)%33;a.poly(b,x,y,x+3,y-4,x+7,y+1,x+3,y+5);a.dot(l,x+3,y,2);}
            return;
        }
        int sway=(f%3-1)*3,top=5+(f%2)*2;
        a.poly(b,32,top,41,13,44,22,53+sway,30,48,43,38,48,34,58,25,48,13,42,10,30,21,20,23,11);
        a.patch(l,31,top+7,38,17,37,26,44,34,37,43,31,49,24,39,20,30,26,23);
        a.poly(b,22,20,28,15,37,18,41,28,34,38,25,34,20,27);
        a.dot(c,27,24,3);a.dot(c,35,24,3);
        a.patch(c,29,36,34,34,37,39,32,46,28,41);
        int reach=f>=4?8:0;
        a.poly(b,15,24,8,22,3,32,11,39,19,35);a.line(l,2,10,25,7,31,12,34);
        a.poly(b,44,24,51,22,Math.min(61,56+reach),30,52,39,44,35);
        a.line(l,2,50,25,Math.min(61,54+reach),30,51,34);
        if(v==2){a.line(c,2,23,12,20,4,27,10);a.line(c,2,42,19,48,8,47,20);}
        if(v==3){a.line(c,1,7,17,16,13,12,7,23,5);a.line(c,1,45,9,53,15,49,20,59,22);}
        if(v==4){a.dot(c,9,11,2);a.dot(0x84a4b9,55,13,3);a.dot(0xb5aa75,20,48,2);}
    }

    private static void succubus(Ink a,int f){
        int skin=0x9b7670,cloth=0x473343,wing=0x674755;
        if(f==12){a.poly(cloth,5,50,20,39,35,42,45,48,59,55,17,58);a.oval(skin,17,41,14,12);a.line(wing,3,33,45,52,48);return;}
        int step=f>=3&&f<=8?(f%3-1)*4:0,bob=f%2;
        for(int side:new int[]{-1,1}){
            int x=32+side*24;
            a.poly(wing,32,22,32+side*11,9+bob,x,13+bob,x-side*4,32,32+side*10,24,32+side*8,43,32,32);
            a.line(0xa17a7b,1,32,22,32+side*11,9+bob,x,13+bob);
        }
        a.line(INK,5,28,40,15,46,8,42,7,33);a.line(skin,2,28,40,15,46,8,42,7,33);
        a.poly(cloth,22,20,33,16,41,23,37,35,40,44,26,45,19,34);
        a.poly(skin,23,20,29,18,35,22,33,30,25,30);a.line(0xb89c89,1,25,21,32,20,35,24);
        a.poly(cloth,23,38,30,37,28+step,49,33+step,58,21+step,58);
        a.poly(cloth,33,38,39,38,36-step,48,43-step,58,32-step,58);
        a.poly(0x302a35,23,8+bob,28,2+bob,37,3+bob,43,9+bob,40,20+bob,29,23+bob,22,16+bob);
        a.poly(skin,26,8+bob,36,7+bob,40,12+bob,36,19+bob,28,18+bob);
        a.line(BONE,2,25,9+bob,21,2,22,12);a.line(BONE,2,39,9+bob,44,3,42,12);
        a.dot(RED,29,12+bob,2);a.dot(RED,35,12+bob,2);
        a.line(INK,7,22,24,14,33,17,40);a.line(skin,4,22,24,14,33,17,40);
        int x=f==9?45:f==10?57:f==11?49:44,y=f==9?17:f==10?29:38;
        a.line(INK,7,39,24,x,y);a.line(skin,4,39,24,x,y);
        a.line(0xb8a5a1,2,x,y,Math.min(61,x+5),y-6);
    }
    private static void abyssEye(Ink a,int f,boolean boss){
        int shell=boss?0x554050:0x69505a,shade=0x352b3b,edge=0xa28189;
        int death=boss?7:7;
        if(f>=death){
            int stage=f-death;
            a.poly(shell,5,50,18,34+stage*5,32,39+stage*4,45,36+stage*5,59,51,49,58,15,58);
            for(int k=0;k<4-stage;k++){int x=13+k*11;a.oval(shade,x,43+stage*3,8,9);a.dot(edge,x+2,46+stage*3,2);}
            return;
        }
        int bob=f%2,cy=boss?28:27+bob;
        for(int k=0;k<7;k++){
            int x=9+k*7,y=cy+13+k%3*3,tip=x+(k%2==0?-3:3);
            a.line(INK,5,x,y,x+(k%3-1)*4,49,tip,57);
            a.line(shell,3,x,y,x+(k%3-1)*4,49,tip,57);
            a.line(edge,1,x,y,x+(k%3-1)*4,49);
        }
        a.oval(shade,boss?3:7,cy-20,boss?58:50,43);
        a.oval(shell,boss?6:11,cy-18,boss?52:42,36);
        a.line(edge,2,14,cy-12,22,cy-17,38,cy-16,48,cy-11);
        int slit=boss?(f==1||f==3||f==5?12:f==2||f==4||f==6?6:20):f==1?14:22;
        a.oval(0xbaa99a,14,cy-slit/2,36,slit);
        int px=boss?(f==3||f==4?25:f==5||f==6?38:32):32;
        boolean charging=!boss&&(f==3||f==4);
        a.oval(charging?0xe8a05f:boss?0xa64a57:0xb67150,px-6,cy-slit/2+1,12,Math.max(3,slit-2));
        if(slit>7){a.oval(INK,px-3,cy-5,6,10);a.dot(charging?0xffe6a8:0xe9ddd0,px-3,cy-4,2);}
        if(charging){a.line(0xe4b67b,2,10,cy-9,6,cy-14,10,cy-20);a.line(0xe4b67b,2,53,cy+2,60,cy-4,56,cy-12);}
        if(boss){a.line(0x9b666e,2,16,cy-16,20,cy-24,28,cy-18);a.line(0x9b666e,2,43,cy-17,47,cy-24,51,cy-14);}
    }
    private static void scorpio(Ink a,int f){
        int shell=0x67524d,dark=0x342f38,edge=0xa98c70;
        int stage=f>=7?f-6:0,step=f==5?-4:f==6?4:0,y0=stage>0?36+stage*2:34;
        for(int side:new int[]{-1,1})for(int k=0;k<4;k++){
            int x=32+side*11,y=y0-4+k*5,tip=32+side*(23+k%2*4);
            a.line(INK,5,x,y,32+side*20,y-8+step,tip,Math.min(60,y+5));
            a.line(dark,3,x,y,32+side*20,y-8+step,tip,Math.min(60,y+5));
            a.line(edge,1,x,y,32+side*20,y-8+step);
        }
        a.oval(shell,18,y0-14,28,25);
        a.patch(0x806950,22,y0-10,32,y0-12,41,y0-7,35,y0,25,y0-2);
        for(int k=0;k<3;k++)a.line(dark,2,21,y0-6+k*5,32,y0-4+k*5,42,y0-6+k*5);
        int tx=f==3?49:f==4?58:42,ty=f==3?9:f==4?18:6;
        if(stage==0){
            a.line(INK,11,32,y0-13,30,16,tx-7,ty,tx,ty+8);a.line(shell,7,32,y0-13,30,16,tx-7,ty,tx,ty+8);
            a.line(edge,2,30,y0-13,28,16,tx-7,ty);a.poly(0x998473,tx-4,ty+5,tx+3,ty+5,Math.min(61,tx+6),ty+12,tx,ty+11);
        }else a.line(dark,6,32,y0-8,43,y0-11,52,y0-8);
        for(int side:new int[]{-1,1}){
            int x=32+side*19,y=Math.min(53,y0+10);
            a.line(shell,5,32+side*9,y0+4,x,y);a.poly(shell,x-5,y-3,x+4,y-5,x+6,y+4,x+1,y+1,x-4,y+6);
        }
        a.dot(RED,26,y0+5,3);a.dot(RED,36,y0+5,3);
    }
    private static void ripper(Ink a,int f){
        int skin=0x8e6e64,shadow=0x43333a,edge=0xb99d86;
        if(f>=13){
            int stage=f-13;
            a.poly(shadow,9,47,22,30+stage*5,35,35+stage*4,53,50,58,57,14,58);
            a.oval(skin,16+stage*3,40+stage*2,15,12);a.line(BONE,2,37,48,54,55);return;
        }
        int step=f>=3&&f<=8?(f%3-1)*5:0,bob=f==12?-7:f%2;
        a.poly(shadow,20,30,29,34,25+step,47+bob,30+step,55+bob,18+step,58+bob,15+step,49+bob);
        a.poly(skin,32,32,41,35,39-step,47+bob,46-step,56+bob,34-step,58+bob);
        a.poly(skin,16,22+bob,25,13+bob,41,15+bob,47,28+bob,38,39+bob,24,37+bob);
        a.patch(edge,21,22+bob,29,16+bob,38,19+bob,36,25+bob,26,27+bob);
        a.line(shadow,2,24,29+bob,30,34+bob,39,31+bob);
        a.poly(shadow,23,11+bob,29,3+bob,38,4+bob,46,15+bob,42,22+bob,30,24+bob,23,19+bob);
        a.poly(skin,27,9+bob,36,8+bob,43,15+bob,39,21+bob,31,20+bob);
        a.dot(RED,36,12+bob,3);a.line(BONE,2,39,19+bob,43,25+bob);
        a.line(INK,9,20,23+bob,12,31+bob,9,43+bob);a.line(skin,6,20,23+bob,12,31+bob,9,43+bob);
        a.poly(BONE,6,40+bob,9,37+bob,17,49+bob,11,47+bob);
        int x=f==10?56:f==11?52:f==9?47:44,y=(f==9?18:f==10?28:f==11?35:39)+bob;
        a.line(INK,9,40,23+bob,x,y);a.line(skin,6,40,23+bob,x,y);
        a.poly(BONE,x-4,y-3,x+2,y-4,Math.min(61,x+7),y+9,x-1,y+5);
    }
    private static void spawner(Ink a,int f){
        int body=0x563b47,mid=0x83515e,edge=0xb48185;
        int pulse=(int)Math.round(4*Math.sin(f*Math.PI/8)),top=10-pulse;
        for(int k=0;k<6;k++){int x=10+k*8;a.line(INK,5,32,37,x,48,x+(k%2==0?-3:3),58);a.line(body,3,32,37,x,48,x+(k%2==0?-3:3),58);}
        a.poly(body,9,46,15,top+15,22,top+4,32,top,44,top+5,50,top+17,56,46,48,55,15,55);
        a.patch(mid,16,43,19,top+16,26,top+6,35,top+5,44,top+13,49,42,38,50,24,49);
        a.line(edge,2,22,top+12,28,top+7,36,top+9,43,top+16);
        a.oval(0x342934,21,top+13,23,23+pulse);a.oval(0xa46771,26,top+18,13,12+pulse);
        a.dot(0xddb0a1,30,top+20,4);
        for(int k=0;k<5;k++){int x=16+k*7,y=42+(k+f)%4;a.line(body,2,x,y,x+3,y+5);}
    }
    private static void fist(Ink a,int f,int v){
        int[] body={0x9a4935,0x69764a,0x786052,0x69747e,0xb7ac83,0x50435e};
        int[] edge={0xe4a063,0xa7b878,0xb69379,0xb0a09c,0xf0dfae,0xa89bc2};
        int[] energy={0xffbe6d,0xc0d68e,0xc9a083,0xc19b72,0xffefbf,0xc3a3e4};
        int b=body[v],l=edge[v],c=energy[v];
        if(f>=2&&f<=4){
            int stage=f-2;
            for(int k=0;k<5-stage;k++){int x=6+(k*13+stage*3)%48,y=44+(k*5+stage*3)%12;a.poly(b,x,y,x+8,y-5,x+12,y+1,x+5,y+5);a.line(l,1,x+1,y,x+7,y-3);}
            a.dot(c,32,52,Math.max(1,4-stage));return;
        }
        int shift=f==1?2:0,reach=f>=5?f-4:0;
        a.poly(0x36303b,12,30,19,19,27,16,35,18,42,17,50,22,54,33,48,48,38,56,21,55,11,45);
        a.poly(b,12,30,18,18,25,16,28,23,34,15,41,17,43,24,49,19,56,27,53,39,46,49,32,54,17,48);
        for(int k=0;k<4;k++){
            int x=16+k*9,y=20+(k%2)*2-shift;
            a.poly(b,x,y,x+6,y-3,x+11,y+2,x+10,y+13,x+3,y+16,x-2,y+9);
            a.line(l,2,x+1,y,x+6,y-2,x+9,y+2);a.line(INK,1,x+3,y+13,x+8,y+12);
        }
        a.poly(b,8,38,11,29,19,29,25,36,24,44,16,47,10,44);
        a.line(l,2,10,34,15,31,20,34);
        a.line(0x392f38,2,25,41,33,46,42,42,48,39);a.line(l,1,22,48,32,51,43,47);
        if(v==0||v==4||v==5){a.line(c,2,24,30,29,34,26,41,33,45);a.line(c,1,40,27,37,34,43,37);}
        else if(v==1||v==2){for(int k=0;k<4;k++){a.oval(l,19+k*7,33+k%2*7,5,6);a.dot(b,20+k*7,35+k%2*7,2);}}
        else {for(int k=0;k<3;k++){a.dot(l,23+k*9,41,3);a.line(c,1,21+k*9,34,24+k*9,38);}}
        if(reach>0){a.line(c,2,48,24,54,17-reach,60,23);a.dot(c,58,14-reach,2);}
    }
    // Small sewer actors use the existing UVs and clocks. Each stance has its own
    // support points. Only the raised paw leaves the baseline during a stride.
    private static void trace(Ink a,Shape path,int color,float width){
        a.g.setStroke(new BasicStroke(width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        a.color(color);a.g.draw(path);
    }
    private static void rat(Ink a,int f,int v){
        int fur=v==0?0x574236:0xb3a99a,shade=v==0?0x2d2627:0x66606a,light=v==0?0xbb9268:0xffe6c6;
        int skin=v==0?0xb5725a:0xdfa797;
        int step=new int[]{0,0,-1,1,3,1,-4,-1,3,4,0}[f];
        int reach=new int[]{0,0,-3,1,5,3,0,1,2,1,-1}[f];
        int lift=new int[]{0,-1,3,-2,-3,0,1,-2,0,2,1}[f];
        int hx=40+reach,hy=33+lift;
        a.g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Path2D tail=new Path2D.Double();
        tail.moveTo(20,41+lift);
        tail.curveTo(7,53,0,42-step,6,35-step);
        tail.quadTo(10,30-step,5,26-step);
        trace(a,tail,INK,4);trace(a,tail,skin,1.8f);
        a.line(shade,3,25,43,23-step,51,26-step,56,30-step,57);
        a.line(shade,3,39,42,37+step,53,43+step,57);
        Path2D back=new Path2D.Double();
        back.moveTo(13,42+lift);
        back.curveTo(14,26+lift,26,19+lift,hx+3,hy-3);
        back.lineTo(hx+5,hy+10);
        back.quadTo(25,55+lift,13,42+lift);
        a.g.setPaint(new GradientPaint(24,22+lift,new Color(light),31,48+lift,new Color(shade)));
        a.g.fill(back);trace(a,back,INK,1.4f);
        for(int i=0;i<8;i++){
            int x=17+i*3,y=24+lift+(i-4)*(i-4)/3;
            a.poly(i%3==0?light:fur,x,y+5,x-3,y-3-i%2,x+3,y+1);
            a.line(light,1,x,y+6,x-3,y+9);
            a.line(shade,1,x+1,y+7,x-2,y+12);
        }
        // Hindquarters, wrist and toes share the same floor in both palettes.
        a.oval(fur,16,36+lift,13,13);
        a.line(light,1,18,42+lift,21,38+lift,25,39+lift);
        int paw=24+step,toe=45-step,dy=(f==7||f==8||f==4)?4:0;
        a.line(INK,5,23,47+lift,19+step,52,paw,56);
        a.line(fur,3,23,47+lift,19+step,52,paw,56);
        a.line(INK,5,hx,40+lift,toe-5,51-dy,toe,56-dy);
        a.line(fur,3,hx,40+lift,toe-5,51-dy,toe,56-dy);
        a.line(skin,2,paw,57,paw+5,58);a.line(skin,2,toe,57-dy,toe+5,58-dy);
        a.poly(fur,hx-6,hy-4,hx+3,hy-6,hx+13,hy+2,hx+16,hy+6,hx+9,hy+10,hx-1,hy+9,hx-6,hy+5);
        a.oval(shade,hx-6,hy-12,9,12);a.oval(skin,hx-4,hy-10,6,8);
        a.line(light,1,hx+3,hy-5,hx+8,hy-2,hx+13,hy+3);
        a.oval(INK,hx+5,hy-2,5,5);a.dot(0xff9643,hx+6,hy-1,3);a.dot(0xffefb8,hx+7,hy-1,1);
        a.dot(INK,hx+14,hy+4,3);
        int jaw=f==3?3:f==4?5:f==5?2:0;
        a.line(INK,2,hx+6,hy+7,hx+13,hy+7+jaw);
        a.line(BONE,1,hx+12,hy+7,hx+12,hy+10);
        a.line(light,1,hx+12,hy+5,hx+3,hy+4);
        a.line(BONE,1,hx+11,hy+6,hx+4,hy+9);
    }
    private static void gnoll(Ink a,int f,int v){
        int fur=v==0?0x686052:0x7d7267,shadow=0x38343a,steel=0x52636c,cloth=v==0?0x463139:0x343b55,highlight=0xa79981;
        int bob=f==1||f==5||f==7?-1:0,step=f>=4?((f-4)%3-1)*4:0;
        a.poly(cloth,22,17,31,16,35,32,30,48,12,55,15,38,14,26);
        a.line(0x86616a,1,22,21,20,33,14,49);
        a.poly(shadow,21,36,30,35,27+step,49,34+step,55,33+step,58,22+step,58,19+step,49);
        a.poly(fur,32,35,42,36,37-step,48,42-step,55,48-step,57,35-step,58,30-step,48);
        a.line(highlight,2,34,40,34-step,48,39-step,54);
        a.poly(fur,21,18+bob,30,15+bob,41,20+bob,44,27,39,36,34,41,24,38,18,30);
        a.poly(steel,20,22,26,18,36,19,40,23,36,29,26,29);
        a.line(0xa6b5b6,2,23,23,28,20,35,21);
        a.dot(0xa98c60,27,25,2);a.dot(0xa98c60,34,25,2);
        a.poly(cloth,21,32,39,31,42,35,24,40);
        a.patch(0x99805a,29,33,35,33,35,37,29,37);
        a.poly(fur,20,23,14,27,11,37,16,40,22,34,24,29);
        a.poly(shadow,12,35,19,35,19,42,14,44,10,40);
        a.poly(shadow,25,8+bob,27,2+bob,35,7+bob,42,3+bob,44,13+bob,48,17+bob,50,23+bob,44,27,34,24,26,18);
        a.poly(fur,29,9+bob,36,8+bob,43,14+bob,47,19+bob,43,24+bob,34,22+bob,28,17+bob);
        a.line(highlight,2,29,10+bob,35,9+bob,40,13+bob);
        a.dot(RED,40,15+bob,3);a.dot(INK,47,19+bob,3);a.line(BONE,2,43,23,45,26);
        int hx=f==2?44:f==3?51:47,hy=f==2?28:f==3?31:37;
        a.poly(fur,38,23,42,23,45,28,hx+2,hy,hx,hy+5,41,hy+3,36,29);
        if(v==0){
            a.line(INK,5,hx,hy+2,hx-2,hy-19);a.line(0x8b6a49,3,hx,hy+2,hx-2,hy-19);
            a.poly(steel,hx-8,hy-18,hx-2,hy-25,hx+5,hy-20,hx+5,hy-15,hx-5,hy-14);
            a.line(0xbcc7c5,2,hx-6,hy-18,hx-2,hy-23,hx+3,hy-20);
        }else{
            a.line(INK,4,hx-3,hy+19,hx+1,Math.max(3,hy-26));
            a.line(0x786052,2,hx-3,hy+19,hx+1,Math.max(3,hy-26));
            a.oval(0x52667c,hx-4,Math.max(2,hy-28),10,10);a.dot(0xa4e1d4,hx,Math.max(4,hy-25),3);
        }
    }
    private static void crab(Ink a,int f,int v){
        int shell=v==0?0x67504b:0x51616a,light=v==0?0xa58063:0x93aeb3,dark=v==0?0x392d36:0x2d3747;
        int wave=(f%3-1)*3,claw=f>=7&&f<=9?7:0;
        for(int side:new int[]{-1,1})for(int k=0;k<3;k++){
            int x=32+side*(12+k*2),y=35+k*4,tip=32+side*(23+k*2);
            a.line(INK,5,x,y,32+side*(18+k*3),y-6+wave*(k%2==0?1:-1),tip,52-k*2);
            a.line(dark,3,x,y,32+side*(18+k*3),y-6+wave*(k%2==0?1:-1),tip,52-k*2);
            a.line(light,1,x,y-1,32+side*(18+k*3),y-7+wave*(k%2==0?1:-1));
        }
        a.poly(dark,13,28,20,20,32,17,45,21,51,30,47,44,36,50,24,49,15,40);
        a.poly(shell,13,28,21,20,32,18,44,22,50,30,45,39,33,44,23,42,16,35);
        a.patch(light,18,28,23,22,32,20,39,23,33,25,27,24,21,30);
        for(int k=0;k<3;k++){a.line(dark,2,19+k*6,33+k,24+k*5,36+k,29+k*5,35+k);a.line(light,1,20+k*6,32+k,25+k*5,35+k);}
        for(int side:new int[]{-1,1}){
            int x=32+side*21,y=25-claw+(side==1?v*2:0);
            a.line(INK,7,32+side*15,34,x,y+8);a.line(shell,4,32+side*15,34,x,y+8);
            a.poly(shell,x-8,y+7,x-8,y-2,x-3,y-9,x+1,y-4,x+2,y+2,x+7,y-6,x+9,y,x+7,y+9,x+1,y+13);
            a.line(light,2,x-6,y-2,x-3,y-7,x,y-3);a.line(light,1,x+6,y-3,x+7,y+1);
        }
        a.dot(INK,24,41,5);a.dot(INK,35,41,5);a.dot(RED,25,42,3);a.dot(RED,36,42,3);
        if(v==1){a.line(BONE,2,21,20,24,15,27,20);a.line(BONE,2,40,22,44,15,46,24);}
    }
    private static void snake(Ink a,int f){
        // A loop travels through the body during movement. The head winds up,
        // advances and then strikes on the existing 8,9,10,9,0 attack timeline.
        int sway=new int[]{0,0,0,0,-5,0,5,2,-3,1,4}[f];
        int x=new int[]{34,33,32,31,31,34,37,35,27,36,45}[f];
        int y=new int[]{21,17,15,14,20,18,20,22,18,20,27}[f];
        a.g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Path2D coil=new Path2D.Double();
        coil.moveTo(7,40-sway);
        coil.curveTo(18,30-sway,28,44,41,43);
        coil.curveTo(61,42,55,59,25+sway,54);
        coil.curveTo(7+sway,52,10,40,28,38);
        coil.curveTo(45,34,16+sway,26,x,y);
        trace(a,coil,0x101d20,11);
        trace(a,coil,0x33564e,8);
        trace(a,coil,0x77977d,4);
        trace(a,coil,0xb9b57a,1.3f);
        // Place the scale edges in the local normal direction along the spine.
        java.awt.geom.PathIterator it=coil.getPathIterator(null,.13);
        double[] xy=new double[6];
        double ax=0,ay=0,next=2;
        for(;!it.isDone();it.next()){
            int kind=it.currentSegment(xy);
            if(kind==java.awt.geom.PathIterator.SEG_LINETO){
                double length=Math.hypot(xy[0]-ax,xy[1]-ay);
                if(length==0)continue;
                double u=(xy[0]-ax)/length,v=(xy[1]-ay)/length;
                for(;next<length;next+=4){
                    double px=ax+u*next,py=ay+v*next;
                    trace(a,new java.awt.geom.QuadCurve2D.Double(px-3*v,py+3*u,px-3*u,py-3*v,px+3*v,py-3*u),
                            0x213835,1.1f);
                }
                next-=length;
            }
            ax=xy[0];ay=xy[1];
        }
        a.poly(0x476554,x-7,y+3,x-11,y-10,x-5,y-7,x+2,y-9,x+13,y-4,x+14,y+3,x+8,y+7,x,y+6);
        for(int j=0;j<3;j++){
            int dx=x-7+j*4;
            a.line(0xcbb47d,1,dx,y-4,dx-2,y-9,dx+2,y-6);
        }
        a.line(0x9dae7e,2,x-4,y-5,x+4,y-6,x+11,y-3);
        a.oval(INK,x+3,y-5,6,5);a.dot(0xffb94c,x+4,y-4,3);a.dot(0xffebaa,x+5,y-4,1);
        a.line(INK,2,x+3,y+4,x+13,y+2);
        if(f==2||f==3||f==9||f==10){
            int tip=Math.min(61,x+(f==2?18:24)),dy=f==2?3:6;
            // Keep the fork on the sheet at full extension.
            a.line(0xd47762,1,x+12,y+3,tip-2,y+dy,tip,y+dy-2);
            a.line(0xd47762,1,tip-2,y+dy,tip,y+dy+2);
            a.line(BONE,1,x+9,y+3,x+10,y+8);
        }
    }
    private static void slime(Ink a,int f,int v,boolean boss){
        int width=boss?49:42,height=boss?35:30;
        int spread=f==2||f==3||f==4?5:0;
        if(!boss&&f==7||boss&&f>=5&&f<=7){height=9+(boss?7-f:0)*5;spread=7;}
        if(boss&&f>=8){spread=5;height=28+(f%2)*4;}
        int left=Math.max(2,32-width/2-spread),right=Math.min(61,32+width/2+spread),top=56-height;
        int body=boss?0x303743:v==0?0x475e4e:0x615e39,mid=boss?0x485267:v==0?0x6a8a66:0x8e9450,glow=boss?0x907b9f:v==0?0xa4c18e:0xd5cc76;
        a.poly(body,left,49,left+4,top+8,left+11,top+1,32,top,right-10,top+3,right-4,top+10,right,49,right-4,56,left+5,56);
        a.patch(mid,left+4,46,left+8,top+10,left+14,top+4,31,top+3,right-14,top+6,right-8,top+15,right-4,48,40,48,32,50,20,47);
        a.line(glow,2,left+10,top+10,left+16,top+6,30,top+5);
        for(int k=0;k<4;k++){int x=left+9+(k*(right-left-18))/4,y=top+11+(k*7+f)%Math.max(3,height-11);a.oval(body,x,y,5+k%2*3,5+k%2*2);a.dot(glow,x+1,y+1,1);}
        if(height>20){
            if(boss){a.patch(INK,18,top+16,27,top+13,29,top+22,21,top+24);a.patch(INK,35,top+13,46,top+16,43,top+24,36,top+22);a.dot(0xc5a5d1,24,top+17,3);a.dot(0xc5a5d1,39,top+17,3);a.line(INK,3,26,top+29,32,top+25,39,top+29);}
            else {a.dot(INK,26,top+16,4);a.dot(INK,36,top+16,4);a.dot(glow,26,top+16,2);a.dot(glow,36,top+16,2);}
        }
        a.line(body,2,left+4,52,left+13,50,left+21,54,right-10,51,right-4,53);
        if(boss&&f==4){a.line(0x9b7cba,2,14,top+4,18,top,22,top+2);a.line(0x9b7cba,2,44,top+3,48,top,51,top+5);}
    }
    private static void swarm(Ink a,int f){
        int n=f>=10?Math.max(1,14-f):7;
        for(int k=0;k<n;k++){
            int x=12+(k*19+f*3)%40,y=12+(k*13+f*5)%37;
            if(f>=10)y=Math.min(56,y+(f-9)*4);
            int wing=(k+f)%3;
            a.poly(0x7c9a9a,x-7,y-2,x-3,y-6-wing,x+1,y-3,x-1,y+1);
            a.poly(0x71898e,x+1,y-3,x+6,y-7+wing,x+8,y-3,x+3,y+1);
            a.line(0xadc2bb,1,x-5,y-3,x-2,y-2);a.line(0xadc2bb,1,x+3,y-3,x+6,y-4);
            a.oval(0x3b4146,x-2,y-3,5,9);a.dot(0x9d8b63,x-1,y+1,3);
            a.dot(0xdebd74,x,y-3,2);
        }
    }
}

/** Authored armor shapes for the three coordinate-controlled raster heroes.
 * Fits each animation's articulated torso and never paints transparent pixels.
 * Tier 0 bare / 1 cloth / 2 leather / 3 mail / 4 scale / 5 plate / 6 class armor.
 * The reserved seventh row has additional etched trim, not new gameplay. */
final class FallenArmorArt {
    private static final int W=48,H=60;
    private static final int[] BOB={0,-1,0,-1,0,-1,1,1,0,0,8,0};
    private static int[] colors(String hero){
        if(hero.equals("huntress"))return new int[]{0x202c2e,0x40564f,0x789487,0xb2c0ad,0x8c6b4c,0xa98c60};
        if(hero.equals("duelist"))return new int[]{0x20232b,0x42505b,0x81949e,0xb7c4c6,0x76454b,0xb5a6a2};
        return new int[]{0x252731,0x494850,0x797b73,0xa7a695,0x887653,0xc0ad78};
    }
    private static java.awt.Polygon shape(int... p){
        int[] x=new int[p.length/2],y=x.clone();for(int i=0;i<x.length;i++){x[i]=p[2*i];y[i]=p[2*i+1];}
        return new java.awt.Polygon(x,y,x.length);
    }
    private static final java.awt.Polygon CHEST=shape(16,22,23,21,27,25,25,30,21,33,16,30,15,26);
    private static final java.awt.Polygon LEFT=shape(13,17,18,14,22,16,21,20,16,23,12,20);
    private static final java.awt.Polygon RIGHT=shape(22,15,27,16,30,19,28,23,23,21);
    private static final java.awt.Polygon WAIST=shape(15,35,26,35,27,39,23,41,17,40);
    private static final java.awt.Polygon FALLEN=shape(20,49,26,48,32,51,33,55,24,55,20,53);
    private static boolean contains(java.awt.Polygon p,int x,int y){return p.contains(x+.5,y+.5);}
    private static boolean edge(java.awt.Polygon p,int x,int y){return !contains(p,x-1,y)||!contains(p,x,y-1)||!contains(p,x+1,y)||!contains(p,x,y+1);}
    private static int tint(int c,int v){
        return Math.max(0,Math.min(255,(c>>16&255)+v))<<16|Math.max(0,Math.min(255,(c>>8&255)+v))<<8|Math.max(0,Math.min(255,(c&255)+v));
    }
    private static int plate(java.awt.Polygon p,int x,int y,int tier,int[] c,String hero){
        if(edge(p,x,y))return contains(p,x,y-1)&&contains(p,x-1,y)?c[0]:c[2];
        if(tier==1)return (x+2*y)%6==0?c[4]:-1; // stitched cloth, retain underlying drawing
        if(tier==2)return (x+2*y)%7==0?c[5]:(x+y)%5==0?c[0]:tint(c[1],-6);
        if(tier==3){ // interlocking mail rings
            int a=(x+2*(y/3))%4,b=y%3;
            return b==0?c[2]:a==0?c[0]:a==1?c[2]:c[1];
        }
        if(tier==4){ // overlapping scales, alternating seams
            int a=(x+2*(y/3))%5,b=y%3;
            return b==0?c[0]:a==0?c[0]:b==1?c[2]:c[1];
        }
        // forged plate with a separate raised centre ridge and engraved trim
        int ridge=hero.equals("huntress")?20:hero.equals("duelist")?21:22;
        int result=x==ridge?c[3]:x<ridge?c[2]:c[1];
        if((x+y)%9==0)result=tint(result,-12);
        if(tier>=6){
            // Distinct emblems, etched into the chest plate rather than overlaid UI icons.
            boolean mark=hero.equals("huntress")?(y>=24&&y<=28&&Math.abs(x-21)==28-y)
                :hero.equals("duelist")?(x==21&&y>=23&&y<=29||y==26&&x>=18&&x<=24)
                :(x==22&&y>=22&&y<=30||y==25&&x>=18&&x<=26);
            if(mark)result=c[5];
            if(tier==7&&x<ridge&&y%4==0)result=tint(result,9);
        }
        return result;
    }
    static void apply(int[] pixels,String hero,int pose,int tier){
        if(tier<=0)return;
        if(tier>7||pose<0||pose>=BOB.length||pixels.length!=W*H)throw new IllegalArgumentException("Invalid armor frame");
        int dx=pose>=5&&pose<=7?1:0,dy=BOB[pose];
        int[] c=colors(hero);
        for(int y=1;y<H-1;y++)for(int x=1;x<W-1;x++){
            int i=y*W+x,alpha=pixels[i]>>>24;if(alpha<170)continue;
            int px=x-dx,py=y-dy,value=-1;
            java.awt.Polygon p=null;
            if(pose==11){if(contains(FALLEN,x,y))p=FALLEN;px=x;py=y;}
            else if(contains(CHEST,px,py))p=CHEST;
            else if(tier>=2&&contains(LEFT,px,py))p=LEFT;
            else if(tier>=4&&contains(RIGHT,px,py))p=RIGHT;
            else if(tier>=5&&pose!=10&&contains(WAIST,px,py))p=WAIST;
            if(p!=null)value=plate(p,px,py,tier,c,hero);
            if(value>=0)pixels[i]=(alpha<<24)|value;
        }
    }
}

/** Pose-specific armor motifs on the original engraved sprites.
 * Restrict to torso materials, preserve alpha and pale highlights. */
final class EngravedArmorArt {
    // x/y centres measured on the 48x60 authored sheets, excluding head and weapon.
    private static final Map<String,int[][]> CENTERS=Map.of(
        "warrior",new int[][]{{21,25},{21,25},{22,25},{20,26},{21,25},{21,25},{22,27},{21,29},{21,26},{22,25},{23,35},{24,51}},
        "mage",new int[][]{{21,24},{21,24},{22,25},{22,25},{22,25},{21,25},{22,30},{21,34},{21,24},{22,24},{22,37},{24,51}},
        "rogue",new int[][]{{21,25},{21,25},{22,25},{22,25},{21,25},{21,25},{22,28},{22,31},{21,25},{22,25},{23,38},{25,51}}
    );
    private static final Map<String,int[]> COLORS=Map.of(
        "warrior",new int[]{0x29333b,0x52636c,0x899da2,0xc4c8bd,0xa98c60},
        "mage",new int[]{0x273440,0x425b68,0x7796a4,0xb1c3c4,0x87a9ad},
        "rogue",new int[]{0x29272e,0x4b444b,0x79727a,0xa7a0a0,0x8c5359}
    );
    static void apply(int[] p,String hero,int pose,int tier){
        if(tier==0)return;
        if(p.length!=2880||tier<0||tier>7||pose<0||pose>11||!CENTERS.containsKey(hero))throw new IllegalArgumentException("Invalid engraved armor");
        int[] center=CENTERS.get(hero)[pose],c=COLORS.get(hero);
        int cx=center[0],cy=center[1],ry=pose==11?3:6,rx=pose==11?9:hero.equals("mage")?5:6;
        for(int y=Math.max(1,cy-ry);y<=Math.min(58,cy+ry);y++)for(int x=Math.max(1,cx-rx-3);x<=Math.min(46,cx+rx+3);x++){
            int dx=x-cx,dy=y-cy,i=y*48+x,a=p[i]>>>24;
            if(a<180)continue;
            int lum=FallenPalette.light(p[i]>>16&255,p[i]>>8&255,p[i]&255);
            if(lum>188||lum<26)continue;
            boolean chest=Math.abs(dx)*ry+Math.abs(dy)*rx<=rx*ry+ry;
            boolean shoulder=tier>=4&&pose!=11&&dy>=-ry&&dy<=-ry+3&&Math.abs(dx)>=rx-2&&Math.abs(dx)<=rx+2;
            if(!chest&&!shoulder)continue;
            int v=-1;
            if(tier==1){if((x+2*y)%7==0)v=c[4];}
            else if(tier==2){v=(x+2*y)%7==0?c[4]:(x+y)%5==0?c[0]:c[1];}
            else if(tier==3){v=y%3==0?c[2]:(x+2*(y/3))%4==0?c[0]:c[1];}
            else if(tier==4){v=y%3==0?c[0]:(x+2*(y/3))%5==0?c[0]:y%3==1?c[2]:c[1];}
            else {
                v=Math.abs(dx)==rx||Math.abs(dy)==ry?c[0]:dx==0?c[3]:dx<0?c[2]:c[1];
                if(tier>=6&&(hero.equals("mage")?Math.abs(dx)+Math.abs(dy)==3:hero.equals("rogue")?Math.abs(dx)==Math.abs(dy)&&Math.abs(dx)<=3:dx==0&&Math.abs(dy)<=3||dy==0&&Math.abs(dx)<=3))v=c[4];
                if(tier==7&&dy<0&&(x+2*y)%6==0)v=c[3];
                // Upper-left etched edge, not an all-over checkerboard.
                if(tier>=5&&dx<0&&dy==-ry+1)v=c[2];
            }
            if(v>=0){
                int old=p[i],mix= tier==1?65:82;
                int r=((old>>16&255)*(100-mix)+(v>>16&255)*mix)/100;
                int g=((old>>8&255)*(100-mix)+(v>>8&255)*mix)/100;
                int b=((old&255)*(100-mix)+(v&255)*mix)/100;
                p[i]=a<<24|r<<16|g<<8|b;
            }
        }
    }
}

/** Regional material pass. Native 16x16 tile geometry and all alpha masks survive.
 * New stonework is drawn in the interiors of plain-floor tiles; wall materials
 * retain the original shape and relief. No decorations are rendered at runtime.
 * Stair, door, trap, chasm, water-edge and statue tiles are not repainted.
 */
final class RegionalTerrainArt {
    private static final String[] NAMES={"sewers","prison","caves","city","halls"};
    // Muted wet stone, limestone, slate, blue granite, corrupted basalt.
    private static final int[][] TINT={{-3,3,2},{3,1,-1},{-2,1,4},{3,2,-3},{4,-2,1}};
    private static final int SCALE=4, CELL=64;
    static int region(String path){
        for(int i=0;i<NAMES.length;i++)
            if(path.equals("environment/tiles_"+NAMES[i]+".png")||path.equals("environment/water"+i+".png"))return i;
        return -1;
    }
    static boolean supports(String path){return region(path)>=0||special(path);}
    static boolean special(String path){return path.equals("environment/tiles_caves_crystal.png")||path.equals("environment/tiles_caves_gnoll.png");}
    static boolean water(String path){return path.startsWith("environment/water");}
    static boolean plainFloor(int tile){return tile==0||tile==6||tile==12;}
    static boolean materialTile(int tile){
        return plainFloor(tile)||tile==4||tile==10||
            tile==48||tile==49||tile==52||tile==53||
            tile>=80&&tile<=87||tile>=96&&tile<=103||
            tile>=144&&tile<=175||tile>=192&&tile<=199;
    }
    static int clamp(int x){return Math.max(0,Math.min(255,x));}
    static int luminance(int c){return (54*(c>>16&255)+183*(c>>8&255)+19*(c&255))/256;}
    static int rgb(int c,int shift){return c>>shift&255;}
    static int mix(int a,int b,int weight){return (a*(100-weight)+b*weight)/100;}
    static int noise(int x,int y,int seed){
        int n=x*374761393+y*668265263+seed*1274126177;
        n=(n^(n>>>13))*1274126177;
        return (n^(n>>>16))&255;
    }
    private static int edgeWeight(int x,int y,int w,int h){
        int d=Math.min(Math.min(x,w-1-x),Math.min(y,h-1-y));
        return Math.max(0,Math.min(100,(d-3)*20));
    }
    // A flat-floor material drawn with its own geometry at 64x64:
    // brick, flagstone, fractured rock, chiselled pavers, basalt plates.
    static int floorRelief(int region,int x,int y,int tile){
        int v=0;
        switch(region){
            case 0:{
                int course=y/20, yy=y%20,xx=Math.floorMod(x+(course%2)*16,32);
                if(yy<=1||xx<=1)v=-17;
                else if(yy==2||xx==2)v=8;
                else if(yy==19||xx==31)v=-5;
                if(tile!=0&&noise(x/3,y/3,tile)%13==0)v+=5;
                break;
            }
            case 1:{
                int yy=y%32,xx=Math.floorMod(x+(y/32)*32,64);
                if(yy<2||xx<2)v=-18;
                else if(yy==2||xx==2)v=8;
                else if((x+2*y)%19==0)v=-5;
                break;
            }
            case 2:{
                // Irregular diagonal fractures, not a regular masonry grid.
                int a=Math.floorMod(x+y/2+(y/13)*3,31);
                int b=Math.floorMod(y-x/3+(x/17)*2,35);
                if(a==0||b==0)v=-15;
                else if(a==1||b==1)v=7;
                else if((x+3*y)%23==0)v=4;
                break;
            }
            case 3:{
                int xx=x%32,yy=y%32;
                if(xx==0||yy==0)v=-15;
                else if(xx==1||yy==1)v=8;
                else if(xx==30||yy==30)v=-6;
                // Faint inset engraving in the alternate flagstones only.
                else if(tile!=0&&(Math.abs(xx-16)+Math.abs(yy-16)==9))v=4;
                break;
            }
            default:{
                int a=Math.floorMod(x+y/3+(y/19)*4,32);
                int b=Math.floorMod(y-x/4,27);
                if(a==0||b==0)v=-16;
                else if(a==1||b==1)v=6;
                // Veins in the basalt; no glowing line or false trap marking.
                else if(Math.abs(x-32-y/5)==1&&y>16&&y<45&&tile!=0)v=-5;
            }
        }
        return v+(noise(x/2,y/2,region*7+tile)%7-3);
    }
    private static int wallRelief(int region,int x,int y,int tile){
        int grain=noise(x/2,y/2,region*11+tile)%9-4;
        int line=0;
        if(region==0){if(y%14==0&&x%7>1)line=-5;else if(y%14==1)line=4;}
        else if(region==1){if((x+y*2)%23==0)line=-5;}
        else if(region==2){if((x*2-y)%17==0)line=-7;else if((x*2-y-1)%17==0)line=5;}
        else if(region==3){if((x+2*y)%31==0)line=5;}
        else {if(Math.floorMod(x+y/3,23)==0)line=-6;else if(Math.floorMod(x+y/3,23)==1)line=4;}
        return grain+line;
    }
    private static int range(BufferedImage source,int x,int y){
        int lo=255,hi=0;
        for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
            int nx=x+dx,ny=y+dy;
            if(nx<0||nx>=source.getWidth()||ny<0||ny>=source.getHeight()||nx/16!=x/16||ny/16!=y/16)return 255;
            int c=source.getRGB(nx,ny);
            if((c>>>24)!=255)return 255;
            int l=luminance(c);lo=Math.min(lo,l);hi=Math.max(hi,l);
        }
        return hi-lo;
    }
    private static int detail(int old,int targetR,int targetG,int targetB,int weight,int cap){
        int a=old>>>24;if(a!=255||weight==0)return old;
        int r=rgb(old,16),g=rgb(old,8),b=rgb(old,0);
        int nr=r+Math.max(-cap,Math.min(cap,mix(r,targetR,weight)-r));
        int ng=g+Math.max(-cap,Math.min(cap,mix(g,targetG,weight)-g));
        int nb=b+Math.max(-cap,Math.min(cap,mix(b,targetB,weight)-b));
        return a<<24|clamp(nr)<<16|clamp(ng)<<8|clamp(nb);
    }
    private static int[] floorMean(BufferedImage source,int tile){
        int x0=tile%16*16,y0=tile/16*16,n=0;int[] avg=new int[3];
        for(int y=1;y<15;y++)for(int x=1;x<15;x++){
            int c=source.getRGB(x0+x,y0+y);if((c>>>24)!=255)continue;
            avg[0]+=rgb(c,16);avg[1]+=rgb(c,8);avg[2]+=rgb(c,0);n++;
        }
        if(n==0)return null;
        for(int i=0;i<3;i++)avg[i]/=n;
        return avg;
    }
    static BufferedImage render(String path,BufferedImage source){
        int r=special(path)?2:region(path);if(r<0)throw new IllegalArgumentException("Unknown regional texture");
        int sw=source.getWidth(),sh=source.getHeight(),w=sw*SCALE,h=sh*SCALE;
        if(!water(path)&&(sw!=256||sh!=256))throw new IllegalArgumentException("Unexpected terrain dimensions: "+path);
        BufferedImage previous=AbyssArt.transform(source,path);
        BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        int[][] means=new int[13][];
        if(!water(path))for(int tile:new int[]{0,6,12})means[tile]=floorMean(source,tile);
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            int old=previous.getRGB(x*previous.getWidth()/w,y*previous.getHeight()/h),c=old;
            if((old>>>24)==255){
                if(water(path)){
                    // Periodic ripples, edge samples retain the original texture.
                    int weight=edgeWeight(x,y,w,h);
                    double u=x/(double)w,v=y/(double)h;
                    double wave=Math.sin(2*Math.PI*(u*2+v*3))+.65*Math.sin(2*Math.PI*(u*3-v*2));
                    // Thin reflected crests alternating with broader, quieter troughs.
                    int ripple=(int)Math.round(2*wave)+(wave>1.1?2:wave<-1.2?-1:0);
                    c=detail(old,rgb(old,16)+ripple+TINT[r][0],rgb(old,8)+ripple+TINT[r][1],rgb(old,0)+ripple+TINT[r][2],weight,8);
                }else{
                    int tile=y/CELL*16+x/CELL,tx=x%CELL,ty=y%CELL;
                    int weight=edgeWeight(tx,ty,CELL,CELL);
                    if(weight>0&&ArchitectureArt.owns(path,tile)){
                        c=ArchitectureArt.pixel(r,tile,tx,ty,old,weight);
                    }else if(weight>0&&MasonryArt.owns(tile)&&(!special(path)||plainFloor(tile)||MasonryArt.plainWall(tile))){
                        c=MasonryArt.pixel(r,tile,tx,ty,old,weight);
                    }else if(weight>0&&materialTile(tile)&&(!special(path)||plainFloor(tile))){
                        if(plainFloor(tile)&&means[tile]!=null){
                            int[] m=means[tile];int relief=floorRelief(r,tx,ty,tile);
                            if(special(path)){
                                boolean crystal=path.endsWith("crystal.png");
                                int seam=Math.floorMod(tx+(crystal?ty/2:-ty/3),crystal?23:29);
                                relief+=seam==0?-5:seam==1?4:0;
                            }
                            c=detail(old,m[0]+relief+TINT[r][0],m[1]+relief+TINT[r][1],m[2]+relief+TINT[r][2],weight,24);
                        }else if(range(source,x/SCALE,y/SCALE)<=22){
                            // Only smooth opaque material, never structural seams or highlights.
                            int relief=wallRelief(r,tx,ty,tile);
                            c=detail(old,rgb(old,16)+relief+TINT[r][0],rgb(old,8)+relief+TINT[r][1],rgb(old,0)+relief+TINT[r][2],weight,12);
                        }
                    }
                }
            }
            out.setRGB(x,y,c);
        }
        return out;
    }
}

/** Material tiles are drawn from a new stone grammar. Original pixels only supply
 * alpha, edge stitching and a small structural shade at seams. */
final class MasonryArt {
    private static final int[][] PALETTES=AbyssMaterialPalette.STONE;
    static boolean plainWall(int t){return t==48||t==52||t>=80&&t<=83||t>=96&&t<=99||t>=144&&t<=159||t>=192&&t<=195;}
    static boolean owns(int t){return RegionalTerrainArt.plainFloor(t)||plainWall(t);}
    private static int clamp(int x){return Math.max(0,Math.min(255,x));}
    private static int noise(int x,int y,int seed){return RegionalTerrainArt.noise(x,y,seed);}
    private static int rgb(int c,int sh){return c>>sh&255;}
    private static int blend(int a,int b,int w){return (a*(100-w)+b*w)/100;}
    static int pixel(int r,int t,int x,int y,int old,int weight){
        if((old>>>24)!=255||weight<=0)return old;
        boolean floor=RegionalTerrainArt.plainFloor(t),top=t==48||t==52||t>=144&&t<=159||t>=192;
        int stone=PALETTES[r][floor?0:1],edge=PALETTES[r][2],mortar=PALETTES[r][3];
        int grain=noise(x/2,y/2,r*17)%(floor?5:7)-(floor?2:3);
        int cell=0,u=0,v=0,dist=0,light=0,detail=0;
        if(r==2||r==4){
            // Irregular facets: nearest two fixed jittered sites, not a grid recolor.
            int step=r==2?23:29,first=99999,second=99999,cx=0,cy=0;
            int gx=x/step,gy=y/step;
            for(int j=gy-1;j<=gy+1;j++)for(int i=gx-1;i<=gx+1;i++){
                int sx=i*step+step/2+noise(i,j,r)%13-6;
                int sy=j*step+step/2+noise(j,i,r+7)%13-6;
                int d=(sx-x)*(sx-x)+(sy-y)*(sy-y);
                if(d<first){second=first;first=d;cx=sx;cy=sy;cell=noise(i,j,r+11);}
                else if(d<second)second=d;
            }
            dist=(second-first)/step;
            light=(cx-x+cy-y)/4;u=Math.floorMod(x-cx,19);v=Math.floorMod(y-cy,17);
            if(dist<2)detail=-27;
            else if(dist<4)detail=12;
            else if(dist<6&&!floor)detail=4;
            else if(r==4&&cell%5==0&&Math.abs(u-v)<=1)detail=-8;
        }else{
            int h=floor?(r==0?16:32):r==0?12:r==1?21:16;
            int w=r==0?32:r==1?48:32;
            int row=y/h;
            u=Math.floorMod(x+(row%2)*w/2,w);v=y%h;cell=noise((x+(row%2)*w/2)/w,row,r+3);
            dist=Math.min(Math.min(u,w-1-u),Math.min(v,h-1-v));
            light=8-v*11/h;
            if(u<=1||v<=1)detail=-29;
            else if(u==2||v==2)detail=15;
            else if(u==w-1||v==h-1)detail=-10;
            else if(!floor&&(u==3||v==3))detail=5;
            else if(r==3&&cell%3==0&&Math.abs(u-w/2)+Math.abs(v-h/2)==Math.min(6,h/3))detail=6;
            else if(r==0&&cell%5==0&&v>=h-5)detail=-6;
        }
        int wear=dist>4?AbyssMaterialPalette.wear(x,y,cell,floor):0;
        int tone=grain+light+(cell%(floor?9:13)-(floor?4:6))+detail+wear;
        if(top)tone-=19;
        int base=detail<=-25?mortar:detail>=12?edge:stone;
        if(detail<=-25)tone=grain-3;
        else if(detail>=12)tone=grain-7+(top?-15:0)+(floor?-32:0);
        // Keep floor quieter than wall; retain the established local exposure
        // near joins without inheriting the old texture's interior material.
        int max= floor?58:86;
        int rr=clamp(rgb(base,16)+tone),gg=clamp(rgb(base,8)+tone),bb=clamp(rgb(base,0)+tone);
        return 0xff000000|limit(rgb(old,16),rr,weight,max)<<16|limit(rgb(old,8),gg,weight,max)<<8|limit(rgb(old,0),bb,weight,max);
    }
    private static int limit(int old,int target,int weight,int cap){return clamp(old+Math.max(-cap,Math.min(cap,blend(old,target,weight)-old)));}
}

/** Actual individual raster artwork for inventory rectangles, never runtime overlays.
 * The 16x16 logical grid is preserved; remaining slots retain their old derivative. */
final class RelicInventoryArt {
    private static final int INK=0x171d24,STEEL=0x8fa1a8,EDGE=0xd6d9cd,BRASS=0xa98c60,WOOD=0x655044,LEATHER=0x705349;
    private static final int[] GEMS={0x8d354b,0xd66a48,0xceae55,0x548c62,0x467f83,0x547faf,0x655b9e,0xa75a89,0x806344,0x454a52,0xaeb8bb,0xd7cfb6};
    private static final Map<Integer,int[]> SLOTS=new TreeMap<>();
    static {
        row(0,new int[][]{{8,13},{14,14},{14,12},{15,15},{14,14},{8,10},{15,15},{16,11},{15,11},{10,13},{12,14},{10,10},{15,14},{14,12},{12,14},{8,16},{15,14},{10,11}});
        put(18,15,13);put(19,16,16);put(21,10,9);put(22,8,8);put(23,10,10);put(24,11,11);put(26,10,10);put(27,10,10);put(28,16,15);
        row(32,new int[][]{{14,11},{14,11},{14,15},{14,15},{16,14},{16,14},{16,14},{16,14}});
        row(48,new int[][]{{10,16},{12,13},{13,13},{12,15},{16,15},{14,12},{14,12},{8,14},{8,14},{8,14},{8,14},{11,9},{13,7},{16,16},{13,16},{16,15},{12,12},{14,10},{9,9},{12,9},{9,9},{11,13},{12,11}});
        row(80,new int[][]{{10,13},{14,13},{13,12},{13,12},{13,12},{13,12},{10,13},{10,13},{10,13},{10,13},{10,13},{10,13}});
        row(96,new int[][]{{13,13},{15,15},{12,16},{13,14},{12,13},{15,16}});
        row(104,new int[][]{{13,13},{12,14},{16,16},{16,16},{13,14},{15,15}});
        row(112,new int[][]{{14,14},{15,15},{13,16},{16,16},{16,16},{14,14}});
        row(120,new int[][]{{15,15},{16,16},{14,14},{14,14},{14,15},{15,15},{15,16}});
        row(128,new int[][]{{16,16},{16,16},{16,16},{12,16},{12,16},{13,15},{14,15}});
        row(144,new int[][]{{16,16},{11,10},{12,13},{12,10},{11,11},{12,12},{12,12},{13,13},{15,14},{15,15},{16,16},{13,13},{14,14},{16,16},{12,12},{11,12}});
        for(int i=0;i<13;i++)put(160+i,15,15);
        row(176,new int[][]{{15,12},{14,13},{14,12},{14,11},{12,12},{12,12},{15,15},{14,12},{13,15},{12,13},{13,14}});
        for(int i=0;i<13;i++)put(208+i,14,14);
        for(int i=0;i<12;i++){put(224+i,8,10);put(304+i,15,14);put(320+i,15,14);put(336+i,14,12);put(352+i,12,14);put(368+i,12,13);put(384+i,10,10);}
        row(240,new int[][]{{9,15},{16,13},{16,14},{15,13},{13,16},{15,13},{13,16},{16,16},{16,16},{15,15},{15,15},{15,15},{15,15},{12,15},{12,15},{12,15},{16,6},{16,6},{16,9},{16,14},{14,14},{14,14},{14,14},{14,16},{8,16}});
        row(272,new int[][]{{16,11},{10,14},{9,9},{15,13},{12,11},{16,12},{11,15},{13,15},{8,15},{12,11},{12,12},{12,13},{6,15},{7,14},{13,15},{16,15},{15,15}});
        put(317,12,11);put(365,8,15);
        row(400,new int[][]{{11,13},{11,13},{12,14},{12,14},{9,11},{11,13}});
        for(int i=0;i<8;i++)put(408+i,12,14);
        row(416,new int[][]{{6,15},{12,10},{10,10},{12,13},{10,16},{10,14},{12,12},{12,13},{14,11},{8,16},{8,16},{8,16},{8,16},{8,16},{8,16}});
        row(432,new int[][]{{15,11},{15,11},{15,11},{14,11},{15,11},{16,12},{16,11},{16,12},{9,12},{14,6},{9,11},{15,11},{16,12}});
        row(448,new int[][]{{16,12},{16,12},{16,16},{12,14},{12,14},{14,13},{16,12},{14,13},{13,16},{7,16}});
        row(465,new int[][]{{12,11},{12,12},{12,11},{14,14},{15,15},{12,12},{10,9},{8,10},{8,16},{10,16}});
        row(480,new int[][]{{16,14},{16,16},{14,15},{16,16},{15,16},{15,16},{12,12}});
        for(int i=0;i<7;i++)put(496+i,10,11);
    }
    private static void put(int slot,int w,int h){SLOTS.put(slot,new int[]{w,h});}
    private static void row(int start,int[][] dims){for(int i=0;i<dims.length;i++)put(start+i,dims[i][0],dims[i][1]);}
    static Set<Integer> slots(){return Collections.unmodifiableSet(SLOTS.keySet());}
    static int[] rect(int slot){return SLOTS.get(slot).clone();}
    private static int rgb(int c){return 0xff000000|c;}
    static final class Brush implements AutoCloseable{
        final BufferedImage img=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);
        final java.awt.Graphics2D g=img.createGraphics();
        Brush(){g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.setStroke(new java.awt.BasicStroke(2));}
        void color(int c){g.setColor(new java.awt.Color(rgb(c),true));}
        void poly(int c,int... p){int[] x=new int[p.length/2],y=x.clone();for(int i=0;i<x.length;i++){x[i]=p[i*2];y[i]=p[i*2+1];}color(c);g.fillPolygon(x,y,x.length);color(INK);g.drawPolygon(x,y,x.length);}
        void patch(int c,int...p){int[] x=new int[p.length/2],y=x.clone();for(int i=0;i<x.length;i++){x[i]=p[i*2];y[i]=p[i*2+1];}color(c);g.fillPolygon(x,y,x.length);}
        void line(int c,float w,int...p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));for(int i=2;i<p.length;i+=2)g.drawLine(p[i-2],p[i-1],p[i],p[i+1]);g.setStroke(new java.awt.BasicStroke(2));}
        void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);color(INK);g.drawOval(x,y,w,h);}
        void ring(int c,int w,int x,int y,int a,int b){color(c);g.setStroke(new java.awt.BasicStroke(w));g.drawOval(x,y,a,b);g.setStroke(new java.awt.BasicStroke(2));}
        void dot(int c,int x,int y,int n){color(c);g.fillOval(x,y,n,n);}
        public void close(){g.dispose();}
    }
    static BufferedImage render(BufferedImage source,BufferedImage previous){
        if(source.getWidth()!=256||source.getHeight()!=512||previous.getWidth()!=512||previous.getHeight()!=1024)throw new IllegalArgumentException("Invalid item sheet");
        BufferedImage out=new BufferedImage(1024,2048,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)out.setRGB(x,y,previous.getRGB(x/2,y/2));
        for(int k:slots()){
            int[] d=rect(k);BufferedImage f=frame(k,d[0]*4,d[1]*4);
            int x=k%16*64,y=k/16*64;
            // clear entire authored cell, and install only inside its engine UV rectangle
            for(int j=0;j<64;j++)for(int i=0;i<64;i++)out.setRGB(x+i,y+j,0);
            out.setRGB(x,y,f.getWidth(),f.getHeight(),f.getRGB(0,0,f.getWidth(),f.getHeight(),null,0,f.getWidth()),0,f.getWidth());
        }
        return out;
    }
    static BufferedImage frame(int slot,int w,int h){
        try(Brush a=new Brush()){
            if(slot<18)placeholder(a,slot);
            else if(slot==18)gold(a);
            else if(slot==19||slot==22||slot==23||slot==24||slot==26||slot==27||slot==28)resource(a,slot);
            else if(slot==21){a.poly(0x75b9cb,32,5,45,24,51,39,44,52,30,57,17,50,12,39,20,23);a.patch(0xbde3df,32,11,38,25,24,39,18,37);a.dot(0xe4f0e2,23,26,6);}
            else if(slot>=32&&slot<=35)remains(a,slot-32);
            else if(slot>=36&&slot<=39)chest(a,slot-36,0);
            else if(slot==51){a.line(INK,11,18,57,37,22);a.line(WOOD,7,18,57,37,22);a.poly(0x8a4434,27,25,22,17,32,7,37,18,44,4,50,18,45,29);a.patch(0xeab263,35,25,31,17,39,13,44,22);}
            else if(slot>=55&&slot<=58)key(a,slot-55);
            else if(slot>=48&&slot<=70)misc(a,slot-48);
            else if(slot>=80&&slot<=91)bomb(a,slot-80);
            else if(slot>=96&&slot<=134)weapon(a,slot);
            else if(slot>=144&&slot<=159)missile(a,slot-144);
            else if(slot>=160&&slot<=172)dart(a,slot-160);
            else if(slot>=176&&slot<=186)armor(a,slot-176);
            else if(slot>=208&&slot<=220)wand(a,slot-208);
            else if(slot>=224&&slot<=235)ring(a,slot-224);
            else if(slot>=240&&slot<=264)artifact(a,slot-240);
            else if(slot>=272&&slot<=288)trinket(a,slot-272);
            else if(slot==317)trinket(a,9);
            else if(slot==365){potion(a,10,false);}
            else if(slot>=304&&slot<=331)scroll(a,slot%16,slot>=320);
            else if(slot>=336&&slot<=347)stone(a,slot%16);
            else if(slot>=352&&slot<=379)potion(a,slot%16,slot>=368);
            else if(slot>=384&&slot<=395)seed(a,slot%16);
            else if(slot>=400&&slot<=415)potion(a,slot<408?(slot-400)*2%12:(slot-408+2)%12,true);
            else if(slot>=416&&slot<=430)spell(a,slot-416);
            else if(slot>=432&&slot<=444)food(a,slot%16);
            else if(slot>=448&&slot<=457)holiday(a,slot-448);
            else if(slot>=465&&slot<=474)quest(a,slot-465);
            else if(slot>=480&&slot<=486)bag(a,slot%16);
            else scroll(a,slot%16,false);
            return fit(a.img,w,h);
        }
    }
    private static BufferedImage fit(BufferedImage img,int w,int h){
        BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g=out.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img,1,1,w-2,h-2,null);g.dispose();
        // subpixel engraved texture, restricted to opaque midtones
        for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){
            int c=out.getRGB(x,y),r=c>>16&255,b=c&255,gr=c>>8&255,l=(r+b+gr)/3;
            if((c>>>24)==255&&l>38&&l<180&&(x+2*y)%7==0){
                int v=RegionalTerrainArt.noise(x,y,41)%9-5;
                out.setRGB(x,y,0xff000000|Math.max(0,r+v)<<16|Math.max(0,gr+v)<<8|Math.max(0,b+v));
            }
        }
        return out;
    }
    private static void gold(Brush a){
        for(int[] p:new int[][]{{9,37},{30,39},{19,24},{37,21},{7,20},{25,7}}){
            a.oval(0x96723f,p[0],p[1]+4,21,13);a.oval(BRASS,p[0],p[1],21,13);
            a.ring(0xe6ca80,1,p[0]+3,p[1]+3,15,7);a.line(0x8c7046,1,p[0]+10,p[1]+3,p[0]+10,p[1]+9);
        }
    }
    private static void chest(Brush a,int v,int pose){
        int body=v==2?0x527b88:v==3?0x38333e:0x735242;
        int rim=v==1?0xc2a66c:v==2?0x9fc8ce:v==3?0x746e80:0x9c9b8a;
        int top=v==2?0x7bafbc:v==3?0x4c4652:0x9b7758;
        a.poly(body,5,25,15,20,54,22,60,29,60,52,52,58,8,58,3,51);
        a.patch(0x332d31,7,37,56,37,56,53,8,53);
        a.patch(body,10,38,53,38,53,52,10,52);
        for(int x=13;x<54;x+=9)a.line(v==2?0x3f6674:0x493a36,1,x,40,x,52);
        if(pose==0){
            a.poly(top,3,29,7,15,16,7,47,7,57,15,61,29,55,36,9,36);
            a.patch(body,8,28,12,17,18,12,45,12,53,18,56,28);
            for(int k=0;k<4;k++)a.line(v==2?0x6da4b1:0x9b785e,1,17,15+k*4,48,15+k*4);
        }else{
            a.poly(top,6,24,12,6,21,3,52,5,57,13,57,23,50,27,13,27);
            a.patch(0x33232e,8,29,54,29,57,37,7,37);
            for(int x=12;x<=51;x+=8)a.poly(EDGE,x,29,x+5,29,x+2,35);
        }
        for(int x:new int[]{11,49}){a.line(rim,5,x,12,x,29,x,55);a.line(EDGE,1,x-1,15,x-1,28,x-1,52);a.dot(INK,x-1,43,3);}
        a.line(rim,3,6,34,57,34);a.line(rim,3,7,55,55,55);
        for(int x:new int[]{16,44}){a.dot(INK,x,48,3);a.dot(rim,x,48,1);}
        a.poly(v==2?0x9fc8ce:BRASS,25,31,38,31,41,38,38,45,26,45,23,38);
        a.dot(INK,30,36,5);a.line(INK,2,32,39,32,43);
        if(v==1)a.line(BRASS,2,25,33,32,27,39,33);
        if(v==2)a.patch(0xb7e6ea,26,33,32,29,38,33,32,40);
    }
    private static void remains(Brush a,int v){
        if(v<2){
            for(int k=0;k<4;k++){int x=10+k*10,y=40+(k%2)*5;a.line(INK,8,x,y,x+12,y-10);a.line(0xb5ab96,5,x,y,x+12,y-10);a.oval(0xd0c2a8,x-3,y-3,7,7);}
            a.oval(v==0?0xc2b6a1:0x8f8475,18,8,29,30);a.poly(0xb8ab94,25,29,40,29,38,43,27,43);
            a.oval(INK,22,19,9,9);a.oval(INK,35,19,9,9);a.line(INK,2,29,35,37,35);
        }else{
            int c=v==2?0x6b6660:0x5c6366;
            a.poly(c,7,56,8,19,17,8,48,8,56,19,57,56,47,61,14,61);
            a.poly(0x353942,13,53,14,21,21,14,43,14,50,21,50,53);
            a.line(0xa6a292,2,18,23,32,18,46,23);a.line(0x9a8b76,3,32,22,32,47);a.line(0x9a8b76,3,23,30,41,30);
        }
    }
    private static void key(Brush a,int v){
        int c=new int[]{STEEL,BRASS,0x8dc1c8,0x92816d}[v];
        a.line(INK,12,31,23,31,57);a.line(c,8,31,23,31,57);
        a.ring(INK,12,15,5,33,26);a.ring(c,7,15,5,33,26);
        a.line(EDGE,1,22,8,39,8);a.poly(c,31,43,45,43,45,49,39,49,39,56,31,56);
        if(v==2)a.poly(0xb7e1df,26,10,32,6,38,11,32,18);
    }
    private static void sword(Brush a,int style,int metal){
        int width=style==3?4:style==4?7:style==5?13:style==6?16:9;
        int bx=style==4?38:48,by=style==4?21:8;
        a.line(INK,10,9,56,23,42);a.line(LEATHER,6,9,56,23,42);a.oval(BRASS,5,51,10,10);
        a.poly(BRASS,13,35,18,31,33,46,30,50);
        a.poly(metal,23,39,23-width/2,36-width/2,bx-width/2,by,bx+7,by-4,bx+3,by+width,28+width/2,42+width/2);
        a.patch(EDGE,23,36,bx,by,bx+7,by-4,29,40);
        a.line(0x47535d,1,29,40,bx+3,by+3);
        if(style==5||style==6)a.line(0x91beb5,2,31,34,38,27,43,26,48,17);
    }
    private static void weapon(Brush a,int slot){
        int v=slot%16,r=slot/16;
        if(slot==98||slot==133){for(int k=0;k<2;k++){int x=9+k*25;a.poly(0x6c5750,x,14,x+17,10,x+23,23,x+21,46,x+14,58,x,51);for(int j=0;j<3;j++)a.line(STEEL,3,x+4+j*5,18,x+5+j*5,34);a.line(BRASS,3,x+3,43,x+18,43);}return;}
        if(slot==115||slot==132){a.poly(STEEL,9,13,32,5,55,13,57,35,45,53,32,60,19,53,7,35);a.poly(0x454c57,14,17,32,11,50,17,50,34,32,53,14,34);a.line(BRASS,3,32,14,32,49);a.line(BRASS,3,17,29,47,29);a.oval(EDGE,25,22,14,14);return;}
        if(slot==125){a.line(INK,8,12,54,49,17);a.line(WOOD,5,12,54,49,17);a.line(STEEL,5,8,14,22,8,39,20,54,36,59,48);a.line(EDGE,1,8,14,59,48);a.line(BRASS,3,25,37,38,24);return;}
        if(slot==97||slot==101||slot==106||slot==107||slot==113||slot==121||slot==122||slot==129||slot==130||slot==131||slot==109||slot==134||slot==105){
            a.line(INK,10,9,56,48,14);a.line(WOOD,6,9,56,48,14);a.line(0xb39371,1,11,51,45,15);
            if(slot==101||slot==107){a.oval(slot==101?0x6c9caf:WOOD,41,4,17,17);a.line(BRASS,3,40,19,54,23);}
            else if(slot==106||slot==130){a.poly(STEEL,39,17,45,5,58,3,55,17,43,27);a.patch(EDGE,45,5,58,3,51,15);}
            else if(slot==105||slot==121||slot==131||slot==109||slot==134){
                a.poly(STEEL,32,11,48,4,59,9,57,25,47,31,42,18,36,24);
                a.line(EDGE,2,49,5,58,10,56,24,48,29);if(slot==131||slot==134)a.poly(STEEL,28,8,40,5,47,14,39,23,31,18);
            }else if(slot==122){a.line(STEEL,3,43,17,52,24,45,31,55,36);a.oval(STEEL,44,34,15,17);a.dot(EDGE,47,37,4);}
            else if(slot==113||slot==129){a.poly(STEEL,34,7,50,4,59,13,57,29,43,31,33,21);a.line(EDGE,2,35,9,50,6,57,14);a.line(0x4f5c64,3,37,17,55,23);}
            else{a.poly(WOOD,31,10,43,5,54,10,52,26,40,31,31,22);a.line(BRASS,3,33,13,52,20);}
            return;
        }
        if(slot==116){for(int k=0;k<2;k++){int x=k*17;a.line(STEEL,4,12+x,52,36+x,12);a.line(STEEL,3,24+x,35,19+x,20,22+x,15);a.line(BRASS,3,9+x,49,17+x,56);}return;}
        if(slot==117){a.line(LEATHER,5,8,53,23,40);a.line(INK,4,23,40,40,48,55,35,54,16,37,8,22,15,18,24,28,31,44,26);a.line(0xaa8468,2,23,40,40,48,55,35,54,16,37,8,22,15,18,24,28,31,44,26);return;}
        if(slot==114||slot==126||slot==124){
            a.line(INK,10,9,56,22,42);a.line(LEATHER,6,9,56,22,42);a.line(BRASS,5,16,36,32,49);
            if(slot==124){a.poly(STEEL,23,38,29,30,26,25,40,17,37,11,56,5,52,21,44,28,45,34,32,44);a.line(EDGE,2,23,38,29,30,26,25,40,17,37,11,56,5);}
            else{a.poly(STEEL,23,38,35,28,43,17,46,7,58,4,56,18,47,33,32,44);a.line(EDGE,2,25,38,36,27,45,16,48,7,58,4);}
            return;
        }
        int style=slot==99?3:slot==100||slot==108?4:slot==123?5:slot==128?6:slot==120?5:0;
        sword(a,style,slot==96?0x777e7f:slot==104?0x9b9d92:r>=8?0x9cabb2:STEEL);
        if(slot==96){a.line(0x44474a,2,43,13,47,17,43,20);a.line(0x795b49,2,27,33,30,30);}
        if(slot==112)a.dot(BRASS,18,39,4);
    }
    private static void armor(Brush a,int v){
        int[] c={0x8b8170,0x795b46,0x78858c,0x697e83,0x87979e,0x777e81,0x485a76,0x4f444e,0x57674e,0x8a7772,0x9e937a};
        int col=c[v],light=v==0?0xb7aa91:v==1?0xb18a5c:EDGE;
        a.poly(col,19,8,27,5,32,12,37,5,46,8,59,18,52,33,44,29,48,55,16,55,20,29,11,33,5,18);
        a.patch(0x35353c,24,8,32,15,40,8,40,19,32,25,24,19);
        a.line(light,2,8,18,19,11,24,14);a.line(light,2,39,14,46,11,56,18);
        for(int y=23;y<=50;y+=5){
            if(v==2){for(int x=21;x<=43;x+=5)a.ring(light,1,x+(y%2),y,5,4);}
            else if(v==3){for(int x=21;x<=43;x+=7)a.line(light,1,x,y,x+3,y+4,x+6,y);}
            else if(v==1){a.line(0x493c35,1,20,y,44,y+2);}
            else if(v==0){a.line(light,1,22,y,23,y+2);a.line(light,1,41,y,42,y+2);}
            else{a.line(0x414951,2,21,y,32,y+2,43,y);}
        }
        if(v>=4){a.poly(col,20,20,32,17,44,20,42,35,32,40,22,35);a.line(light,2,21,22,32,19,43,22);a.line(0x414951,2,32,20,32,37);}
        a.line(v>=5?BRASS:LEATHER,4,18,47,46,47);
        if(v>=2){for(int x:new int[]{23,40}){a.dot(INK,x,43,4);a.dot(BRASS,x,43,2);}}
        if(v>=5)rune(a,v-5,BRASS,25,24,14,15);
    }
    private static void wand(Brush a,int v){
        int c=GEMS[v%12];
        a.line(INK,9,8,55,45,15);a.line(WOOD,5,8,55,45,15);
        for(int k=0;k<4;k++)a.line(BRASS,2,14+k*7,48-k*7,18+k*7,52-k*7);
        a.poly(c,39,15,42,6,51,3,60,12,55,23,46,25);
        a.patch(EDGE,43,8,51,5,55,11,48,15);
        if(v%3==1)a.line(BRASS,2,36,17,43,25,56,23);
        if(v%3==2)a.line(STEEL,2,38,13,41,24,52,28);
    }
    private static void ring(Brush a,int v){
        int c=new int[]{0x84334a,0xc44a4d,0xc5a35b,0x498d67,0x3e4148,0xc5cdc1,0x487f6f,0x436d9f,0x8663ad,0xb9c5c6,0xa37a50,0xe1e0cf}[v];
        a.ring(INK,13,13,24,38,31);a.ring(BRASS,8,13,24,38,31);a.ring(EDGE,1,15,26,34,27);
        a.poly(c,17,14,24,6,40,6,48,14,40,25,24,25);
        a.patch(0xe1d7bc,23,11,31,7,39,9,30,16);a.line(0x3d3a43,1,31,16,40,24);
        a.dot(BRASS,17,23,4);a.dot(BRASS,43,23,4);
    }
    private static void rune(Brush a,int v,int color,int x,int y,int w,int h){
        int[][] paths={{0,5,8,1,8,9},{2,0,7,4,2,6,7,10},{2,10,2,0,8,4},{0,5,5,0,10,5,5,10,0,5},{0,0,10,10,5,5,10,0,0,10},{2,10,2,0,8,3,2,5,9,10},{5,0,5,10},{0,10,0,0,10,10,10,0,0,10},{5,0,5,10,5,5,0,7,10,3},{1,10,1,0,9,3,1,5,9,7,1,10},{0,10,5,5,0,3,5,0,10,3,5,5,10,10},{5,10,5,0,0,4,5,0,10,4}};
        int[] p=paths[Math.floorMod(v,12)].clone();for(int i=0;i<p.length;i+=2){p[i]=x+p[i]*w/10;p[i+1]=y+p[i+1]*h/10;}
        a.line(color,2.4f,p);
    }
    private static void scroll(Brush a,int v,boolean exotic){
        int paper=exotic?0x8d826c:0xc2ad87,shade=exotic?0x5b5261:0x8c7258;
        a.poly(paper,8,11,15,6,53,8,55,17,49,47,57,52,50,59,11,56,7,47,13,18);
        a.poly(shade,8,10,14,5,51,6,55,12,50,17,12,17);
        a.poly(shade,9,46,50,48,56,54,49,59,12,56);
        a.line(0xe2cba0,1,15,20,12,45);a.line(shade,1,45,20,40,43);
        a.line(shade,1,19,19,23,20,21,23);a.line(shade,1,41,43,38,45,42,46);
        rune(a,v,exotic?0xbca3d8:0x61463d,23,23,18,19);
        if(exotic){a.dot(0xaa8ec7,45,22,3);a.dot(0xaa8ec7,18,42,3);}
    }
    private static void stone(Brush a,int v){
        a.poly(0x6b6d6f,7,26,19,10,40,7,56,20,58,42,46,55,19,56,5,42);
        a.patch(0x9b9e92,11,27,20,13,39,10,52,22,38,25,22,24);
        a.line(0x45494e,2,12,40,20,48,43,51,54,40);
        rune(a,v,0xd7b67c,22,20,19,24);
    }
    private static void potion(Brush a,int v,boolean exotic){
        int c=GEMS[v],glass=0x7e8c92;
        if(exotic)a.poly(glass,22,14,42,14,41,23,55,37,52,50,41,59,23,59,11,50,9,37,23,23);
        else a.poly(glass,23,14,41,14,40,25,51,33,54,45,49,55,38,60,23,58,12,50,10,39,24,25);
        a.poly(c,15,36,24,33,40,36,49,34,50,46,45,53,35,56,23,54,16,48);
        a.patch(0xc8d7ce,18,30,23,24,25,19,28,20,26,30,19,37);
        a.line(0xd9e1d8,2,16,40,18,47,23,50);
        a.poly(BRASS,20,6,44,6,45,15,20,15);
        a.line(EDGE,1,22,7,42,7);
        a.line(0x5c4d45,1,23,9,41,9);
        if(exotic){a.line(BRASS,3,14,47,24,51,41,51,51,46);a.poly(BRASS,27,29,37,29,40,37,32,43,24,37);a.dot(c,29,33,6);}
    }
    private static void seed(Brush a,int v){
        int c=GEMS[v];
        a.poly(c,8,39,14,22,27,12,45,9,56,18,49,38,34,52,16,55);
        a.patch(0xb2a47a,14,39,19,24,30,16,45,12,34,28,21,41);
        a.line(0x3e4240,2,18,48,32,32,47,17);
        a.line(0xa4a77b,1,31,33,24,25);a.line(0xa4a77b,1,36,28,44,29);
    }
    private static void food(Brush a,int v){
        if(v==5||v==12){a.poly(0x86715b,8,17,45,10,57,18,59,48,46,55,10,52,5,37);a.line(0x473b37,5,15,15,47,54);a.line(0x473b37,5,49,13,14,51);a.poly(BRASS,26,26,38,26,38,37,26,37);return;}
        if(v==6||v==7){a.oval(0x9a7450,6,12,52,45);a.patch(0xc5a06e,13,28,20,17,43,17,51,28,46,38,18,39);for(int k=0;k<4;k++)a.line(0x75543b,2,17+k*9,22,21+k*9,35);return;}
        if(v==8||v==10){a.oval(v==8?0x76845c:0x8e4d63,12,16,40,43);a.line(WOOD,4,32,18,37,5);a.poly(0x70855c,34,14,44,5,56,8,48,17);a.dot(0xb9a584,20,22,7);return;}
        int c=v==4?0x9aabbb:v==11?0x839e9c:v==0?0x895459:0x9d7355;
        a.poly(c,5,29,18,15,37,13,54,22,59,39,47,50,27,55,10,46);
        a.patch(0xc3a68e,10,29,21,18,36,17,48,23,45,30,27,26,15,38);
        a.line(0x60474a,2,18,43,30,47,46,41);if(v==1||v==2)for(int k=0;k<3;k++)a.line(0x694d3e,2,21+k*8,24,17+k*8,36);
    }
    private static void bag(Brush a,int v){
        int c=v==0?0x6d574a:v==1?0x77745c:v==2?0x8d735a:v==3?0x655b68:v==4?0x6d4d47:v==5?0x4a5862:0x819d9c;
        if(v==6){potion(a,4,false);return;}
        a.poly(c,11,23,19,13,44,13,54,24,58,44,49,57,15,57,6,44);
        a.poly(c,10,19,21,8,43,8,54,19,49,32,16,32);
        a.line(0xa48d6d,2,14,20,22,12,42,12,50,20);
        for(int x:new int[]{18,43}){a.line(LEATHER,5,x,17,x,49);a.poly(BRASS,x-4,33,x+4,33,x+4,41,x-4,41);}
        a.line(0x4b4340,2,11,44,20,51,45,51,53,44);
    }

    private static void bomb(Brush a,int v){
        int c=new int[]{0x51525a,0x51474c,0x9e583b,0x648e9d,0x657d51,0x68636e,0xb6b0a0,0x9c865a,0xa99f8c,0x68626a,0x75648f,0x776b5e}[v];
        if(v==1){a.oval(c,4,23,30,34);a.oval(c,29,18,30,34);}
        else{a.oval(c,10,16,44,43);a.patch(0x37383f,15,40,22,51,40,53,49,41,46,54,23,57);}
        a.line(0xb5a490,2,18,26,23,20,34,19);a.poly(BRASS,25,8,39,8,42,18,22,18);
        a.line(0x9d8b63,3,33,8,39,4,47,6);a.dot(0xe4aa67,46,4,5);
        if(v>=2){a.ring(BRASS,2,19,29,26,20);rune(a,v-2,EDGE,25,32,14,13);}
        if(v==11)for(int k=0;k<4;k++)a.dot(STEEL,15+k*10,48-(k%2)*4,4);
    }
    private static void missile(Brush a,int v){
        if(v==0||v==12){a.line(INK,6,10,48,18,23,35,7,54,10,58,29,48,48);a.line(WOOD,4,10,48,18,23,35,7,54,10,58,29,48,48);a.line(EDGE,1,10,48,54,10);return;}
        if(v==3){a.poly(0x777d7d,9,26,20,14,40,10,55,26,52,44,37,54,16,49);a.patch(0xa6a79b,13,26,22,17,39,14,47,24,31,34);return;}
        if(v==5){a.poly(STEEL,32,4,39,23,60,25,43,38,48,58,32,44,15,58,20,38,4,25,25,23);a.oval(INK,26,26,12,12);return;}
        if(v==8){a.line(LEATHER,3,14,17,30,37,51,16,30,37,32,53);for(int[] q:new int[][]{{5,8},{42,7},{24,44}})a.oval(0x777476,q[0],q[1],19,18);return;}
        if(v==15){a.poly(0x5e7182,8,19,31,7,56,19,56,44,31,58,8,44);a.patch(0x9bb7c0,8,19,31,7,56,19,31,33);a.patch(0x3c465c,31,33,56,19,56,44,31,58);a.line(EDGE,1,31,9,31,57);return;}
        a.line(INK,8,9,56,47,17);a.line(v==1||v==2||v==9?STEEL:WOOD,5,9,56,47,17);
        if(v==6||v==14){a.poly(v==6?WOOD:STEEL,34,8,48,4,59,15,52,31,38,26,32,18);a.line(EDGE,2,35,9,47,6,57,15);}
        else if(v==11){a.poly(STEEL,30,11,46,5,58,9,54,25,45,30,40,18);a.line(EDGE,2,46,7,56,10,52,24);}
        else if(v==13){for(int k=0;k<3;k++)a.line(STEEL,4,43,20,40+k*6,7+k*3);a.line(STEEL,3,40,20,55,26);}
        else {a.poly(STEEL,39,19,45,5,58,5,54,18,43,27);a.patch(EDGE,45,5,58,5,48,17);}
        if(v==9)a.ring(BRASS,3,5,48,12,12);
        if(v==4||v==7||v==10)a.line(BRASS,2,36,26,44,34);
    }
    private static void dart(Brush a,int v){
        int c=v==0?0xa9a18b:GEMS[(v-1)%12];
        a.line(INK,7,10,54,48,16);a.line(STEEL,4,10,54,48,16);
        a.poly(STEEL,40,17,56,6,54,22,43,27);a.patch(EDGE,43,17,56,6,48,22);
        a.poly(c,8,39,22,36,25,44,14,57,6,57);a.line(c,4,35,25,45,15);
    }
    private static void artifact(Brush a,int v){
        if(v==24){key(a,1);a.dot(0x9d7bb1,31,13,5);return;}
        if(v==0||v==2){
            int c=v==0?0x3f384b:0x674451;
            a.poly(c,23,4,41,4,49,17,54,47,59,58,34,54,15,58,5,50,16,28,16,15);
            a.patch(v==0?0x66576b:0x9c6870,24,9,34,8,29,34,19,52,13,49,23,23);
            a.line(BRASS,2,19,16,32,23,45,16);a.dot(BRASS,29,18,6);return;
        }
        if(v==1||v==3){a.ring(INK,15,9,13,46,37);a.ring(v==1?BRASS:STEEL,10,9,13,46,37);a.poly(0x77628c,20,16,32,8,44,16,42,30,32,36,22,30);a.line(EDGE,2,22,16,32,11,41,16);return;}
        if(v==4){
            a.poly(0x78999c,15,10,49,10,42,25,34,32,43,40,49,54,15,54,22,40,30,32,21,24);
            a.poly(BRASS,11,5,53,5,53,12,11,12);a.poly(BRASS,11,52,53,52,53,59,11,59);
            a.poly(0xc8ad6e,23,19,41,19,32,31);a.poly(0xc8ad6e,21,49,32,38,43,49);
            a.line(EDGE,1,17,13,23,24,29,30);return;
        }
        if(v==5){bag(a,3);a.line(STEEL,5,16,28,45,44);a.line(BRASS,4,43,26,23,46);return;}
        if(v==6||v==23){a.poly(v==6?0x6a4e57:0x4c6372,10,9,45,5,55,14,52,55,15,59,7,49);a.patch(0xb5a68b,15,13,47,10,49,48,17,53);a.poly(v==6?0x6a4e57:0x4c6372,15,9,48,6,48,47,15,52);a.line(BRASS,3,12,12,12,50);rune(a,v,BRASS,25,20,15,18);return;}
        if(v==7){a.poly(STEEL,11,49,20,23,32,5,44,23,53,49,41,58,23,58);a.poly(0x6caaaa,25,15,39,15,43,36,32,47,21,36);a.line(EDGE,2,30,17,26,31,32,42);return;}
        if(v==8){for(int k=0;k<5;k++)a.ring(k%2==0?STEEL:BRASS,5,6+k*9,8+k*8,20,16);return;}
        if(v>=9&&v<=12){a.poly(0x9e8569,6,13,22,9,37,16,49,30,56,43,58,54,43,55,32,40,23,31,13,29);a.line(BRASS,7,11,13,17,29);for(int k=0;k<=v-9;k++)a.line(BRASS,3,25+k*6,18+k*7,33+k*6,22+k*7);a.line(EDGE,2,22,13,36,19,45,31);return;}
        if(v>=13&&v<=15){int c=v==15?0x9a6b60:BRASS;a.poly(c,9,10,55,10,51,31,40,39,35,42,35,51,49,54,49,59,15,59,15,54,29,51,29,42,24,39,13,31);a.line(EDGE,2,14,14,50,14);a.dot(v==13?0x9e5963:0xc3a3b6,25,20,14);return;}
        if(v>=16&&v<=19){for(int k=0;k<2;k++){int x=4+k*29,y=v==19?7:v==18?18:32;a.poly(v==19?STEEL:LEATHER,x+5,y,x+19,y,x+21,42,x+27,49,x+25,57,x,57,x,47);a.line(BRASS,2,x+7,y+6,x+18,y+6);a.line(EDGE,1,x+5,51,x+23,51);}return;}
        a.line(0x53704f,4,12,57,33,24);a.poly(0x748c63,18,43,8,30,25,34,33,26,44,29,35,42);int c=v==20?0x8f4b60:v==21?0xb67482:0xd9a5a4;
        for(int k=0;k<6;k++){double ang=k*Math.PI/3;a.oval(c,24+(int)(Math.cos(ang)*9),13+(int)(Math.sin(ang)*9),17,17);}a.oval(BRASS,29,18,10,10);
    }
    private static void trinket(Brush a,int v){
        switch(v){
            case 0:remains(a,0);break;
            case 1:scroll(a,2,false);break;
            case 2:seed(a,8);break;
            case 3:case 13:
                for(int k=0;k<(v==13?1:3);k++){int x=10+k*15,y=10+(k%2)*10;a.poly(v==13?0x63567e:GEMS[5+k],x,y+20,x+7,y,x+17,y+8,x+13,54,x+3,57);a.line(EDGE,1,x+7,y+2,x+6,49);}break;
            case 4:case 6:case 15:
                for(int k=0;k<5;k++)a.oval(v==15?0x9c8472:0x657950,9+k*8,17+(k%2)*11,21,29);a.line(v==15?0x5e4d44:0x8e9b69,2,12,49,47,20);break;
            case 5:a.oval(BRASS,7,17,50,38);a.ring(EDGE,2,12,22,40,28);a.poly(STEEL,29,23,38,11,39,38,29,43);for(int k=0;k<4;k++)a.dot(INK,16+k*9,43,3);break;
            case 7:a.oval(STEEL,9,9,46,46);a.ring(BRASS,4,15,15,34,34);for(int k=0;k<8;k++){double t=k*Math.PI/4;int x=32+(int)(Math.cos(t)*20),y=32+(int)(Math.sin(t)*20);a.dot(EDGE,x-3,y-3,6);}a.dot(INK,27,27,10);break;
            case 8:a.poly(0xb8ab94,14,7,45,5,52,21,40,38,32,59,21,39,13,22);a.line(EDGE,2,21,10,35,9,28,38);break;
            case 9:stone(a,9);break;
            case 10:a.oval(0xa18b77,6,11,52,42);a.oval(0x8d9f6b,19,18,26,26);a.oval(INK,27,22,10,19);a.dot(EDGE,23,23,5);break;
            case 11:a.poly(0xd0c8b7,9,17,32,5,55,17,54,43,31,58,9,44);a.patch(0xf0e3c9,9,17,32,5,55,17,31,31);a.patch(0x9f9994,31,31,55,17,54,43,31,58);break;
            case 12:potion(a,0,false);break;
            case 14:a.poly(BRASS,10,32,54,32,50,49,40,57,24,57,14,49);a.line(STEEL,2,15,32,32,5,49,32);a.ring(BRASS,3,27,2,10,10);for(int k=0;k<3;k++)a.dot(INK,21+k*10,39,5);break;
            default:a.line(INK,18,13,51,49,14);a.line(BRASS,13,13,51,49,14);a.line(STEEL,7,22,43,40,23);a.oval(0x8caeb3,39,5,18,18);a.line(EDGE,2,15,46,46,12);break;
        }
    }
    private static void spell(Brush a,int v){
        int c=GEMS[v%12];
        a.poly(c,7,30,18,13,32,5,45,13,57,30,46,47,32,59,18,47);
        a.patch(0xaaa6a0,13,30,22,17,32,8,32,27,23,35);
        a.patch(0x3b414b,32,27,45,14,54,30,44,45,32,56);
        rune(a,v,EDGE,22,19,20,24);
        if(v>=10)a.line(BRASS,2,12,30,32,10,52,30,32,53,12,30);
    }

    private static void placeholder(Brush a,int v){
        // Empty-slot symbols are intentionally low contrast, not loot artwork.
        try(Brush glyph=new Brush()){
            switch(v){
                case 1:sword(glyph,0,STEEL);break;
                case 2:armor(glyph,4);break;
                case 3:missile(glyph,0);break;
                case 4:wand(glyph,0);break;
                case 5:ring(glyph,0);break;
                case 6:artifact(glyph,4);break;
                case 7:trinket(glyph,7);break;
                case 8:food(glyph,5);break;
                case 9:bomb(glyph,0);break;
                case 10:case 14:potion(glyph,0,false);break;
                case 11:seed(glyph,2);break;
                case 12:case 17:scroll(glyph,0,false);break;
                case 13:stone(glyph,0);break;
                case 15:spell(glyph,0);break;
                case 16:remains(glyph,0);break;
                default:glyph.line(EDGE,5,21,17,29,9,43,13,44,25,32,34,32,42);glyph.dot(EDGE,28,49,8);
            }
            for(int y=0;y<64;y++)for(int x=0;x<64;x++){
                int c=glyph.img.getRGB(x,y),alpha=c>>>24;
                if(alpha>0){int l=35+((c>>16&255)+(c>>8&255)+(c&255))/12;
                    a.img.setRGB(x,y,(alpha*60/100)<<24|l<<16|Math.min(255,l+3)<<8|Math.min(255,l+8));}
            }
        }
    }
    private static void resource(Brush a,int slot){
        switch(slot){
            case 19:for(int k=0;k<4;k++){int x=8+k*11,y=15+(k%2)*16;a.poly(0x7d9eca,x,y+12,x+8,y,x+18,y+12,x+8,y+28);a.patch(0xc0d8e4,x+8,y,x+12,y+12,x+4,y+12);}break;
            case 22:a.poly(0xa34b67,5,31,17,10,35,8,55,18,53,35,37,48,20,56,13,45);a.line(0xe4a2ae,2,13,45,29,28,46,19);break;
            case 23:a.poly(0x9b896c,12,18,24,11,39,11,51,19,57,47,45,56,17,56,7,47);a.line(LEATHER,3,20,14,43,14);a.line(0xc7b18b,2,14,24,12,43,23,50);break;
            case 24:a.line(INK,7,8,55,51,12);a.line(0x83aeb1,4,8,55,51,12);a.poly(0xc3e5d7,38,16,58,5,52,25);a.line(0x7ba89d,3,9,42,19,49);break;
            case 26:bomb(a,0);break;
            case 27:a.poly(STEEL,10,17,32,7,55,17,55,45,32,57,10,45);a.poly(0x556b82,17,21,32,13,47,21,47,40,32,49,17,40);a.line(0xc0e2e8,4,35,15,23,33,38,31,28,48);break;
            default:a.poly(0x636e72,5,30,18,12,37,6,56,21,60,42,48,56,18,58,5,47);a.patch(0x8e9b9c,18,14,37,9,55,22,42,31,22,28);a.line(0x414951,2,22,28,33,38,27,55);
        }
    }
    private static void misc(Brush a,int v){
        switch(v){
            case 0:a.ring(INK,9,20,4,24,26);a.ring(BRASS,5,20,4,24,26);a.line(INK,9,32,27,32,58);a.line(BRASS,5,32,27,32,58);a.line(BRASS,5,12,35,52,35);break;
            case 1:a.line(INK,10,11,54,49,10);a.line(STEEL,6,11,54,49,10);a.poly(EDGE,42,11,58,4,51,22);a.line(BRASS,3,23,38,30,43);break;
            case 2:case 16:a.poly(0x8c4a4b,10,12,35,5,54,18,56,44,39,58,12,51,5,33);a.ring(BRASS,2,16,16,31,32);rune(a,v==2?10:4,BRASS,24,24,16,18);break;
            case 4:artifact(a,7);break;
            case 5:case 6:a.poly(0x9b7041,11,21,20,15,43,15,53,23,56,48,43,57,20,57,7,46);a.poly(0xc9a069,10,17,53,17,51,26,12,26);a.line(0xe0b66f,2,16,32,22,49,39,52);
                if(v==6){a.line(INK,3,38,23,29,34,42,42,33,56);a.poly(0x9b7041,48,28,60,26,57,45,47,43);}break;
            case 11:a.poly(0x827c74,10,15,32,7,54,15,57,33,43,53,32,60,20,53,7,33);a.poly(INK,13,24,29,23,25,36,16,35);a.poly(INK,35,23,51,24,48,35,39,36);a.line(BRASS,2,32,14,31,41,38,47);break;
            case 12:a.poly(BRASS,7,43,8,15,20,31,32,6,44,31,56,15,57,43,50,53,14,53);a.line(EDGE,2,13,44,51,44);a.dot(0x9b505c,28,32,8);break;
            case 13:a.ring(BRASS,5,7,7,50,50);a.poly(0x709aab,32,9,47,25,43,43,32,56,21,43,17,25);a.patch(0xd0e0d1,32,9,32,31,20,25);break;
            case 14:case 21:scroll(a,v==14?11:3,false);break;
            case 15:bag(a,1);a.poly(BRASS,18,24,46,24,46,43,18,43);a.line(INK,3,32,28,32,39);a.line(INK,3,26,33,38,33);break;
            case 17:a.line(INK,9,9,56,24,39);a.line(WOOD,6,9,56,24,39);a.line(INK,9,38,26,54,7);a.line(WOOD,6,38,26,54,7);a.line(BRASS,3,36,28,40,32);break;
            case 18:a.poly(0x534354,8,10,49,5,56,22,43,36,52,52,31,45,12,58,17,35);a.line(0x917684,2,14,13,43,10,47,22);break;
            case 19:a.line(WOOD,6,10,48,18,23,39,8,55,15);a.line(EDGE,2,10,48,55,15);a.line(LEATHER,3,21,23,27,29);break;
            case 20:a.line(INK,10,10,54,24,40);a.line(LEATHER,6,10,54,24,40);a.line(BRASS,5,16,32,33,49);a.poly(STEEL,24,38,30,23,40,29,36,41);break;
            default:a.poly(0x6d5f73,9,19,32,6,54,19,54,45,32,58,9,45);a.ring(BRASS,3,17,17,30,30);rune(a,7,EDGE,24,20,16,24);break;
        }
    }
    private static void holiday(Brush a,int v){
        switch(v){
            case 0:case 1:a.poly(v==0?0x8a9b91:0xb5aa94,8,32,20,15,37,17,49,26,58,14,57,49,48,38,37,47,20,47);a.dot(INK,16,27,4);a.line(EDGE,2,21,25,34,22,45,29);if(v==1)a.line(INK,2,21,32,46,32);break;
            case 2:misc(a,13);break;
            case 3:a.oval(0x98758e,14,4,36,55);a.line(BRASS,3,16,25,47,25);a.line(EDGE,2,17,37,46,37);break;
            case 4:potion(a,7,true);a.line(0x93c6b6,4,19,44,44,37);break;
            case 5:case 6:case 7:food(a,v==6?7:6);a.patch(v==5?0x8a514b:v==6?0xaf8150:0xc2b59b,13,22,25,15,43,17,51,29,42,33,21,31);break;
            case 8:a.line(INK,11,18,57,41,22,39,9,29,5,20,10);a.line(0xd0c3ab,7,18,57,41,22,39,9,29,5,20,10);for(int k=0;k<4;k++)a.line(0x9c4d58,3,18+k*6,52-k*9,24+k*6,56-k*9);break;
            default:potion(a,11,true);break;
        }
    }
    private static void quest(Brush a,int v){
        switch(v){
            case 0:for(int k=0;k<6;k++)a.oval(0x7b7971,6+k*7,22+(k%3)*6,18,20);a.line(0xa5a39a,1,14,33,41,29);break;
            case 1:a.poly(0xb7aa86,21,21,41,21,45,55,18,55);a.line(INK,2,31,18,31,23);a.poly(0xb66a47,25,17,29,5,37,1,41,13,35,20);a.dot(0xe9c883,31,12,5);break;
            case 2:a.poly(0x78473c,7,41,16,19,30,9,44,18,57,39,46,56,19,55);a.line(0xc47752,3,17,40,25,23,32,34,43,19,47,42);break;
            case 3:a.line(INK,10,12,56,44,16);a.line(WOOD,6,12,56,44,16);a.poly(STEEL,22,12,38,5,54,11,60,24,48,19,40,13,30,15,19,24);a.line(EDGE,2,26,10,38,8,52,13);break;
            case 4:resource(a,28);a.poly(BRASS,12,27,20,20,25,28,19,35);a.poly(BRASS,37,33,46,26,53,35,44,44);break;
            case 5:a.oval(BRASS,7,7,50,50);a.ring(0xe4c888,2,12,12,40,40);rune(a,11,0x58493c,21,19,22,26);break;
            case 6:a.oval(0x668878,10,14,44,43);a.patch(0x9fc8a0,15,29,21,18,36,17,46,27,32,38);a.dot(EDGE,22,24,5);break;
            case 7:trinket(a,13);break;
            case 8:spell(a,9);break;
            default:a.poly(0x777d7c,20,8,41,8,46,18,39,28,45,42,51,57,13,57,20,42,25,27,18,18);a.oval(0x93988f,22,4,18,19);a.line(EDGE,2,22,30,20,48,16,53);break;
        }
    }
    static BufferedImage mimic(BufferedImage src){
        if(src.getWidth()!=256||src.getHeight()!=64)throw new IllegalArgumentException("mimic dimensions");
        BufferedImage prior=AbyssArt.transform(src,"sprites/mimic.png"),out=new BufferedImage(1024,256,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<256;y++)for(int x=0;x<1024;x++)out.setRGB(x,y,prior.getRGB(x/2,y/2));
        for(int v=0;v<4;v++)for(int f=0;f<=12;f++){
            BufferedImage im;
            if(f<=2)im=frame(36+v,64,56);
            else try(Brush a=new Brush()){
                if(f>=10){a.poly(0x50403a,5,48,17,38+(f-10)*5,39,41,59,52,48,59,9,59);a.line(BRASS,2,11,50,28,53,46,49);}
                else{
                    chest(a,v,1);
                    for(int k=0;k<4;k++){int x=10+k*13,y=48+(f+k)%4;a.line(INK,6,x,46,x-3,y+8);a.line(0x77524f,3,x,46,x-3,y+8);}
                    if(f>=7){a.poly(0x8e565b,26,35,34,33,39,45,51,49,36,51,29,45);a.line(0xc28b8a,1,32,38,38,45,47,49);}
                    a.dot(0xe5a46f,23,22,4);a.dot(0xe5a46f,37,22,4);
                }
                im=fit(a.img,64,64);
            }
            int x=f*64,y=v*64;
            for(int j=0;j<64;j++)for(int i=0;i<64;i++)out.setRGB(x+i,y+j,0);
            int dy=f<=2?4:0;
            out.setRGB(x,y+dy,64,im.getHeight(),im.getRGB(0,0,64,im.getHeight(),null,0,64),0,64);
        }
        return out;
    }
}

/** New architectural material drawings on the original engine-owned silhouette.
 * Floor/raised/overhang slots retain their exact alpha and stitching borders.
 * Lock glyphs and crystal colors remain semantically distinct. */
final class ArchitectureArt {
    private static final int[][] P={
        {0x344542,0x82968a,0x493d32,0x967b58,0x849790,0x637b50},
        {0x46403f,0x9f8c7c,0x4d3e35,0xa08a69,0xa39b91,0x70764a},
        {0x303d48,0x8da4ad,0x39464e,0x887968,0x8fa6ae,0x657969},
        {0x454039,0xa69b83,0x54463a,0xad916b,0xb4a58c,0x747f61},
        {0x40303a,0xa67d77,0x412f39,0x8b6a61,0xa28b86,0x93634f}
    };
    static boolean featureAtlas(String p){return p.equals("environment/terrain_features.png")||p.equals("environment/raised_terrain.png");}
    static boolean stair(int t){return t==16||t==17||t==22;}
    static boolean fountain(int t){return t>=18&&t<=20;}
    static boolean door(int t){return t>=56&&t<=61||t>=112&&t<=116||t>=208&&t<=230;}
    static boolean shelf(int t){return t==50||t==54||t>=92&&t<=95||t>=108&&t<=111||t>=176&&t<=191||t>=200&&t<=203;}
    static boolean grass(int t){return t==2||t==8||t==66||t==67||t==69||t==70||t==122||t==123||t==125||t==126||t==234||t==235||t==237||t==238;}
    static boolean prop(int t){return t==64||t==65||t>=72&&t<=75||t==120||t==121||t>=128&&t<=131||t==232||t==233||t>=240&&t<=243;}
    static boolean owns(String path,int t){
        return stair(t)||fountain(t)||door(t)||shelf(t)||grass(t)||prop(t)
            ||t==88||t==89||t==90||t==91;
    }
    private static int ch(int c,int shift){return c>>shift&255;}
    private static int lum(int c){return RegionalTerrainArt.luminance(c);}
    private static int clamp(int x){return Math.max(0,Math.min(255,x));}
    private static int shade(int c,int d){return 0xff000000|clamp(ch(c,16)+d)<<16|clamp(ch(c,8)+d)<<8|clamp(ch(c,0)+d);}
    private static int blend(int old,int target,int weight,int cap){
        int[] v=new int[3];int k=0;
        for(int shift:new int[]{16,8,0}){
            int c=ch(old,shift),n=ch(target,shift);
            v[k++]=clamp(c+Math.max(-cap,Math.min(cap,(n-c)*weight/100)));
        }
        return old&0xff000000|v[0]<<16|v[1]<<8|v[2];
    }
    private static int grain(int x,int y,int r){return RegionalTerrainArt.noise(x,y,r)%9-4;}
    // New perspective stone stair. The aperture and the direction of the steps
    // are constructed geometrically, rather than sampled from the old stairs.
    private static int stairPixel(int r,int t,int x,int y,int old){
        int[] p=P[r];int n=grain(x,y,31+r);
        int half=19+(y-8)/5;
        if(x<32)n+=2;else n-=2;
        int dx=Math.abs(x-32);
        if(y<8||y>55||dx>half)return shade(MasonryArt.pixel(r,0,x,y,old,100),0);
        if(dx>=half-4||y<13||y>=52)return shade(p[1],n+(dx>=half-2?-17:7));
        if(t==17){
            int d=(y-13)%9;
            return shade(p[0],n-24+(y-13)/3+(d==0?25:d==1?10:d>=7?-15:0));
        }else{
            int d=(y-13)%9;
            return shade(p[1],n-24+(52-y)/4+(d==0?19:d==1?7:d>=7?-25:0)+(t==22?7:0));
        }
    }
    private static int fountainPixel(int r,int t,int x,int y,int old){
        int[] p=P[r];int n=grain(x,y,r+17),dx=x-32,dy=y-33;
        int d=dx*dx+dy*dy*2;
        if(t==20){
            if(Math.abs(dx)>23||y<11||y>53)return MasonryArt.pixel(r,0,x,y,old,100);
            if(y>=47||y<16||Math.abs(dx)>=20)return shade(p[1],n+(y<16?12:-12));
            if(Math.abs(dx)<=15&&y>20&&y<42){
                int z=Math.abs(dx)+Math.abs(y-31);
                return shade(p[0],n+(z==12||z==13?26:0));
            }
            return shade(p[0],n+9);
        }
        if(d>620)return MasonryArt.pixel(r,0,x,y,old,100);
        if(d>395)return shade(p[1],n+(dy<0?17:-14)+(d>560?-10:0));
        if(d>325)return shade(p[0],n-20);
        int water=r==4?0x5e343c:r==2?0x345868:0x34594f;
        int wave=(int)Math.round(4*Math.sin(x*.29+y*.6)+3*Math.cos(y*.43));
        return t==19?shade(p[0],n-22):shade(water,n+wave+(dy<0?4:-5));
    }
    private static boolean chromatic(int c){
        int r=ch(c,16),g=ch(c,8),b=ch(c,0);return Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>32;
    }
    private static int timber(int r,int x,int y,int old,boolean horizontal){
        int[] p=P[r];int l=lum(old),n=grain(x,y,r+41),u=horizontal?y:x,v=horizontal?x:y;
        int plank=Math.floorMod(u,13),curve=Math.floorMod(u+((v-20)*(v-20))/180,8);
        int relief=plank<=1?-24:plank==2?12:plank==12?-9:curve==1?-8:curve==2?4:0;
        if(plank>3&&plank<10)relief+=AbyssMaterialPalette.wear(u,v,r+41,false);
        if((v==13||v==14||v==46||v==47)&&plank>3&&plank<6)relief+=16;
        return shade(p[3],n+relief+(l-110)/3);
    }
    static int pixel(int r,int t,int x,int y,int old,int weight){
        if((old>>>24)!=255||weight==0)return old;
        int l=lum(old),red=ch(old,16),green=ch(old,8),blue=ch(old,0),n=grain(x,y,r+19),target=old;
        int[] p=P[r];
        if(stair(t))target=stairPixel(r,t,x,y,old);
        else if(fountain(t))target=fountainPixel(r,t,x,y,old);
        else if(door(t)||shelf(t)){
            // Keep dark apertures, bright locks, cyan crystals and book colors.
            if(l<33||l>181||blue>red+20&&blue>green+8||green>red+20||red>green+42)return old;
            boolean wood=red>=green+5&&green>=blue+3&&l>38;
            if(wood)target=timber(r,x,y,old,shelf(t));
            else if(chromatic(old))return old;
            else{
                int line=x%16==1||y%21==1?10:x%16==0||y%21==0?-12:0;
                target=shade(p[4],n+line+(l-110)*2/3);
            }
        }else if(grass(t)){
            if(green>red+5||green>blue+10||r==4&&red>blue+15){
                int u=Math.floorMod(x+(64-y)/3,7),v=Math.floorMod(x-y/4,13);
                target=shade(p[5],n+(u==1?15:u==0?-17:v==0?8:0)+(l-110)/2);
            }else return old;
        }else if(prop(t)){
            if(l<28||l>190)return old;
            if(red>=green+8&&green>=blue+4)target=timber(r,x,y,old,t==65||t==121||t==233);
            else if(chromatic(old))return old;
            else{
                int bevel=(x+y/3)%23==0?-15:(x+y/3)%23==1?9:0;
                int band=y%18==1?11:y%18==0?-10:0;
                target=shade(p[1],n+bevel+band+(l-128)*2/3);
            }
        }else target=shade(p[0],n+(l-80)/2);
        return blend(old,target,weight,stair(t)||fountain(t)?100:54);
    }
    static boolean featureOwns(String path,int tile){
        if(path.equals("environment/raised_terrain.png"))return tile>=0&&tile<40&&(tile%8<=4);
        // Trap shape/color rows 0..6 and plant-specific symbols row 7 untouched.
        return tile>=128&&tile<208&&tile%16<=13||tile==208||tile==209;
    }
    static BufferedImage features(String path,BufferedImage src){
        BufferedImage old=AbyssArt.transform(src,path),out=new BufferedImage(src.getWidth()*4,src.getHeight()*4,BufferedImage.TYPE_INT_ARGB);
        int cols=src.getWidth()/16;
        for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++){
            int c=old.getRGB(x*old.getWidth()/out.getWidth(),y*old.getHeight()/out.getHeight());
            int slot=y/64*cols+x/64,u=x%64,v=y%64;
            if((c>>>24)==255&&featureOwns(path,slot)){
                int r=path.equals("environment/raised_terrain.png")?Math.min(4,slot/8):slot>=208?4:Math.min(4,(slot-128)/16);
                int type=path.equals("environment/raised_terrain.png")?(slot%8<4?66:112):
                    slot>=208?64:slot%16<=5?66:slot%16==6?65:slot%16>=11?112:64;
                int w=Math.max(0,Math.min(100,(Math.min(Math.min(u,63-u),Math.min(v,63-v))-3)*20));
                c=pixel(r,type,u,v,c,w);
            }
            out.setRGB(x,y,c);
        }
        return out;
    }
}

/** Special rooms: hand-defined material families and continuous woven patterns.
 * Do not change puzzle symbols, cut-outs or the layout of any custom tilemap.
 * Drawings are baked into the replacement texture, never attached as overlays. */
final class SpecialRoomArt {
    private static final String PREFIX="environment/custom_tiles/";
    static final String[] NAMES={"carpet","weak_floor","rat_king_room","sewer_boss","prison_exit","prison_quest","caves_boss","caves_quest","city_boss","city_quest","halls_special"};
    static boolean supports(String path){for(String n:NAMES)if(path.equals(PREFIX+n+".png"))return true;return false;}
    static int region(String path){
        if(path.contains("sewer")||path.contains("rat_king"))return 0;
        if(path.contains("prison")||path.contains("weak_floor"))return 1;
        if(path.contains("caves"))return 2;
        if(path.contains("city")||path.contains("carpet"))return 3;
        return 4;
    }
    private static int ch(int c,int shift){return c>>shift&255;}
    private static int clamp(int x){return Math.max(0,Math.min(255,x));}
    private static int lum(int c){return RegionalTerrainArt.luminance(c);}
    private static int tint(int c,int d){return 0xff000000|clamp(ch(c,16)+d)<<16|clamp(ch(c,8)+d)<<8|clamp(ch(c,0)+d);}
    private static int blend(int a,int b,int strength,int cap){
        int r=ch(a,16),g=ch(a,8),v=ch(a,0);
        return (a&0xff000000)|channel(r,ch(b,16),strength,cap)<<16|channel(g,ch(b,8),strength,cap)<<8|channel(v,ch(b,0),strength,cap);
    }
    private static int channel(int a,int b,int w,int cap){return clamp(a+Math.max(-cap,Math.min(cap,(b-a)*w/100)));}
    private static boolean textile(String path){return path.endsWith("carpet.png")||path.contains("city_")||path.contains("caves_boss");}
    static boolean protectedPixel(int c){
        if((c>>>24)!=255)return true;
        int r=ch(c,16),g=ch(c,8),b=ch(c,0),l=lum(c);
        // Keep voids, sparks, runes, strongly colored puzzle indicators, bright gold rims.
        return l<=20||l>=185||Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>105
            ||r>g+65&&g>b+35||r>130&&g>100&&b<75;
    }
    private static int weave(int x,int y,int c,int region){
        int n=RegionalTerrainArt.noise(x,y,region+77)%5-2;
        int u=Math.floorMod(x,32),v=Math.floorMod(y,32),d=Math.abs(u-16)+Math.abs(v-16);
        // Interlocking embroidered lozenges, interlaced narrow warp/weft.
        int line=d==12||d==13?10:d==10?3:d==14?-7:0;
        int thread=(x%4==0?3:-1)+(y%3==0?2:-1);
        int r=ch(c,16),g=ch(c,8),b=ch(c,0);
        int base=r>g+15?0x5d333b:g>r+8?0x344c47:b>r+8?0x394550:0x51483e;
        return tint(base,n+thread+line+(lum(c)-75)/2);
    }
    private static int tileStone(int r,int x,int y,int old){
        // Original fractured stone drawn in the new regional material grammar.
        return MasonryArt.pixel(r,0,x%64,y%64,old,100);
    }
    private static boolean smooth(BufferedImage src,int x,int y){
        int l=lum(src.getRGB(x,y));
        for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
            int u=x+dx,v=y+dy;if(u<0||u>=src.getWidth()||v<0||v>=src.getHeight())return false;
            int c=src.getRGB(u,v);if((c>>>24)!=255||Math.abs(lum(c)-l)>19)return false;
        }
        return true;
    }
    static BufferedImage render(String path,BufferedImage src){
        if(!supports(path))throw new IllegalArgumentException(path);
        BufferedImage previous=AbyssArt.transform(src,path),out=new BufferedImage(src.getWidth()*4,src.getHeight()*4,BufferedImage.TYPE_INT_ARGB);
        int region=region(path);
        for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++){
            int old=previous.getRGB(x*previous.getWidth()/out.getWidth(),y*previous.getHeight()/out.getHeight()),c=old;
            int raw=src.getRGB(x/4,y/4);
            if(!protectedPixel(raw)&&!protectedPixel(old)){
                // Multi-tile artwork uses the original layout. Protect each cell
                // perimeter so concatenated fragments cannot acquire mismatched joins.
                int u=x%64,v=y%64,w=Math.max(0,Math.min(100,(Math.min(Math.min(u,63-u),Math.min(v,63-v))-2)*17));
                if(w>0){
                    int r=ch(old,16),g=ch(old,8),b=ch(old,0),l=lum(old);
                    if(textile(path)&&smooth(src,x/4,y/4)&&Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>12
                        &&(r>g+10||g>r+8||b>r+8))c=blend(old,weave(x,y,old,region),w,42);
                    else if(path.endsWith("weak_floor.png")){
                        int rim=Math.min(Math.min(u,63-u),Math.min(v,63-v));
                        if(rim<16&&l>30)c=blend(old,tint(0x736c60,(rim==9?20:rim==12?-14:0)+RegionalTerrainArt.noise(u,v,11)%7-3+(l-95)/2),w,35);
                    }else if(smooth(src,x/4,y/4)&&Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))<38){
                        c=blend(old,tileStone(region,x,y,old),w,32);
                    }else if(r>g+8&&g>b+3&&l>35){
                        int q=Math.floorMod(u+(v*v)/180,11);
                        c=blend(old,tint(old,q==0?-12:q==1?8:RegionalTerrainArt.noise(x,y,region)%5-2),w,16);
                    }else if(path.contains("rat_king")&&l>30&&b>r+15){
                        int face=(u+v/2)%21;
                        c=blend(old,tint(old,face<2?-14:face==2?10:RegionalTerrainArt.noise(x,y,11)%7-3),w,24);
                    }
                }
            }
            out.setRGB(x,y,c);
        }
        return out;
    }
}

/** Hand-authored floor mechanisms and botanical specimens. Trap shape and
 * color indices are the actual engine indices, not a random cosmetic palette.
 * Minerals use continuous faceting in the existing multilayer silhouette. */
final class FieldRelicArt {
    private static final int INK=0x171d24,IRON=0x52636c,EDGE=0x9ca39e;
    private static final int[] TRAPS={0xb74b45,0xc97945,0xc1aa4f,0x67965b,0x559d9f,0x8c6da9,0xc9cebf,0x848d90,0x34383d};
    static boolean authored(int tile){return tile>=0&&tile<112&&tile%16<9||tile>=112&&tile<=124;}
    static boolean mineralFeature(int tile){return tile>=210&&tile<=218;}
    static boolean mineTile(String path,int t){
        if(!RegionalTerrainArt.special(path))return false;
        if(path.endsWith("crystal.png"))return t>=76&&t<=78||t>=132&&t<=137||t>=244&&t<=246;
        return t>=76&&t<=78||t>=132&&t<=134||t>=244&&t<=246;
    }
    static void install(BufferedImage out){
        if(out.getWidth()!=1024||out.getHeight()!=1024)throw new IllegalArgumentException("terrain feature atlas");
        for(int tile=0;tile<125;tile++)if(authored(tile)){
            BufferedImage f=tile<112?trap(tile/16,tile%16):plant(tile-112);
            out.setRGB(tile%16*64,tile/16*64,64,64,f.getRGB(0,0,64,64,null,0,64),0,64);
        }
        for(int t=210;t<=218;t++)facetTile(out,t,t<=215,t>=216?0:(t-210)/2,0);
    }
    static void mining(String path,BufferedImage out){
        if(out.getWidth()!=1024||out.getHeight()!=1024)throw new IllegalArgumentException("mine atlas");
        for(int t=0;t<256;t++)if(mineTile(path,t)){
            int variant=t>=244?t-244:t>=132?(t-132)/2:t-76;
            // Shift upper fragment coordinates to match the lower material's facet slope.
            facetTile(out,t,path.endsWith("crystal.png"),variant,t>=244?-64:0);
        }
    }
    private static int clamp(int x){return Math.max(0,Math.min(255,x));}
    private static int color(int c,int shift){return c>>shift&255;}
    static int mineralPixel(int c,int x,int y,boolean crystal,int kind){
        if((c>>>24)!=255)return c;
        int r=color(c,16),g=color(c,8),b=color(c,0);
        int l=(54*r+183*g+19*b)/256;
        if(l<25||l>235)return c;
        // Only the luminous crystal, not the stone foot or the surrounding floor.
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        if(crystal&&max-min<32)return c;
        int x0=Math.floorMod(x+(y/3),23),x1=Math.floorMod(x-y/2,31);
        int cut=crystal?(x0<=1?-26:x0==2?19:x1<2?-14:x0<10?11:-5):
            (x0<=1||x1==0?-17:x0==2||x1==1?10:4);
        int n=RegionalTerrainArt.noise(x,y,kind+83)%7-3;
        return 0xff000000|clamp(r+cut+n)<<16|clamp(g+cut+n)<<8|clamp(b+cut+n);
    }
    private static void facetTile(BufferedImage out,int tile,boolean crystal,int kind,int dy){
        int x0=tile%16*64,y0=tile/16*64;
        for(int y=4;y<60;y++)for(int x=4;x<60;x++){
            int old=out.getRGB(x0+x,y0+y),v=mineralPixel(old,x,y+dy,crystal,kind);
            out.setRGB(x0+x,y0+y,v);
        }
    }
    private static BufferedImage finish(RelicInventoryArt.Brush a){
        // No bleed into adjacent slots or hidden trap tiles.
        for(int i=0;i<64;i++){a.img.setRGB(i,0,0);a.img.setRGB(i,63,0);a.img.setRGB(0,i,0);a.img.setRGB(63,i,0);}
        return a.img;
    }
    private static void mark(RelicInventoryArt.Brush a,int c,int width,int... pts){
        a.line(INK,width+4,pts);a.line(c,width,pts);
    }
    static BufferedImage trap(int shape,int hue){
        if(shape<0||shape>6||hue<0||hue>8)throw new IllegalArgumentException();
        int c=TRAPS[hue],light=hue==8?0x64666a:0xc2bdb0;
        try(RelicInventoryArt.Brush a=new RelicInventoryArt.Brush()){
            // Discrete iron brackets, not a filled tile that could obscure the floor.
            for(int[] q:new int[][]{{7,7,17,7,7,17},{47,7,57,7,57,17},{7,47,7,57,17,57},{47,57,57,57,57,47}}){
                mark(a,IRON,3,q);a.dot(hue==8?IRON:EDGE,q[0]-1,q[1]-1,3);
                if(hue!=8)a.dot(0xa98c60,q[0],q[1],1);
            }
            switch(shape){
                case 0:
                    for(int y:new int[]{17,32,47})for(int x:new int[]{17,32,47}){
                        a.oval(c,x-4,y-4,8,8);a.dot(light,x-2,y-2,2);
                    }break;
                case 1:
                    for(int k=0;k<3;k++){
                        int y=16+k*15;mark(a,c,4,12,y+4,20,y-3,28,y+4,36,y-3,44,y+4,52,y-3);
                    }break;
                case 2:
                    for(int x:new int[]{17,32,47})mark(a,c,4,x,12,x,52);
                    mark(a,IRON,3,12,22,52,22);mark(a,IRON,3,12,42,52,42);
                    for(int x:new int[]{17,32,47})a.dot(light,x-1,12,3);
                    break;
                case 3:
                    for(int[] q:new int[][]{{20,20},{44,20},{20,44},{44,44}}){
                        int x=q[0],y=q[1];a.poly(c,x,y-9,x+3,y-3,x+9,y,x+3,y+3,x,y+9,x-3,y+3,x-9,y,x-3,y-3);
                        a.dot(light,x-1,y-2,3);
                    }break;
                case 4:
                    mark(a,c,5,32,10,53,32,32,54,11,32,32,10);
                    mark(a,c,2,32,23,41,32,32,41,23,32,32,23);a.dot(light,30,30,4);break;
                case 5:
                    mark(a,c,4,32,9,32,24);mark(a,c,4,32,40,32,55);
                    mark(a,c,4,9,32,24,32);mark(a,c,4,40,32,55,32);
                    a.ring(INK,7,18,18,28,28);a.ring(c,3,18,18,28,28);a.dot(light,30,30,4);break;
                default:
                    a.oval(IRON,11,11,42,42);a.oval(c,18,18,28,28);
                    a.ring(light,2,20,20,24,24);a.dot(hue==8?IRON:light,25,24,6);
                    break;
            }
            return finish(a);
        }
    }
    private static void stem(RelicInventoryArt.Brush a,int x,int y,int tx,int ty,int c){
        mark(a,c,3,x,y,(x+tx)/2+2,(y+ty)/2,tx,ty);
    }
    private static void leaf(RelicInventoryArt.Brush a,int x,int y,int ex,int ey,int c){
        int dx=ex-x,dy=ey-y,mx=(x+ex)/2,my=(y+ey)/2;
        a.poly(c,x,y,mx-dy/5,my+dx/5,ex,ey,mx+dy/5,my-dx/5);
        a.line(0x9b9d6d,1,x,y,ex,ey);
    }
    private static void bloom(RelicInventoryArt.Brush a,int x,int y,int n,int c,int heart,int radius){
        for(int k=0;k<n;k++){
            double ang=2*Math.PI*k/n;int px=x+(int)(Math.cos(ang)*radius),py=y+(int)(Math.sin(ang)*radius);
            a.poly(c,x,y,px-(int)(Math.sin(ang)*4),py+(int)(Math.cos(ang)*4),px,py,px+(int)(Math.sin(ang)*4),py-(int)(Math.cos(ang)*4));
        }
        a.oval(heart,x-4,y-4,8,8);
    }
    static BufferedImage plant(int v){
        if(v<0||v>12)throw new IllegalArgumentException();
        int green=0x657b52,light=0x8b9b69,dark=0x3f5846;
        try(RelicInventoryArt.Brush a=new RelicInventoryArt.Brush()){
            switch(v){
                case 0: // rotberry: tangled bramble, red berries
                case 12: // blandfruit: broader dull green fruit
                    for(int k=0;k<5;k++){
                        int x=9+k*11,y=25+(k%2)*8;stem(a,32,57,x,y,dark);
                        leaf(a,32,44,x,y-9,green);a.oval(v==0?0x8f4b51:0x9b9a64,x-3,y-3,v==0?9:13,v==0?9:14);
                        a.dot(v==0?0xc47870:0xc4be83,x-1,y-1,3);
                    }break;
                case 1: // firebloom: pointed copper-red bloom
                    stem(a,32,57,32,22,green);leaf(a,31,45,11,34,dark);leaf(a,31,39,49,28,green);
                    bloom(a,32,23,7,0xc26c40,0xd4b16a,21);break;
                case 2: // swiftthistle: serrated upright blue-green sprigs
                    for(int k=0;k<3;k++){int x=17+k*14;stem(a,32,57,x,15+4*(k%2),green);
                        for(int j=0;j<3;j++){int y=26+j*8;leaf(a,x,y,x-9,y-6,0x779b84);leaf(a,x,y+3,x+9,y-2,0x4f827d);}
                        bloom(a,x,14+4*(k%2),5,0xa0c0b1,0x566e60,8);
                    }break;
                case 3: // sungrass: tall yellow-green blades
                    for(int k=0;k<9;k++){int x=7+k*6,y=11+(k*7)%23;leaf(a,32+(k%3-1)*5,57,x,y,k%2==0?0x9aab63:0x687d45);}break;
                case 4: // icecap: pale clustered crystalline fungus
                    for(int k=0;k<3;k++){int x=17+k*15,y=15+(k%2)*9;stem(a,x,54,x,y+12,0x92afb4);
                        a.poly(0x7ca9c6,x-12,y+12,x-8,y+3,x,y-2,x+8,y+4,x+12,y+12);a.line(0xd0e6e2,2,x-7,y+6,x,y+1,x+6,y+5);}
                    break;
                case 5: // stormvine: looping vines, lavender buds
                    for(int k=0;k<3;k++){int x=13+k*18;mark(a,0x58877a,3,30,57,x,45,x+5,30,x-3,20,x+4,11);
                        leaf(a,x+3,32,x+11,21,0x81a998);a.oval(0x8b79ad,x,8,8,8);}
                    break;
                case 6: // sorrowmoss: flattened carpet of moss and purple spores
                    for(int k=0;k<9;k++){int x=6+k*6,y=31+(k*7)%12;a.oval(k%3==0?0x665c82:0x567566,x,y,17,19);a.dot(k%3==0?0x9c83a8:0x86a48a,x+4,y+3,4);}break;
                case 7: // mageroyal: violet rosette
                    stem(a,32,57,32,25,green);leaf(a,31,45,10,30,dark);leaf(a,32,44,53,32,green);
                    bloom(a,32,25,8,0x936b9d,0xc9a8b8,20);break;
                case 8: // earthroot: exposed knotted roots and broad leaves
                    for(int k=0;k<5;k++){int x=8+k*11;mark(a,0x8d7154,4,32,38,x,46,x+(k%2==0?4:-4),56);}
                    a.oval(0x76614a,21,27,22,20);for(int k=0;k<4;k++)leaf(a,32,32,9+k*15,7+(k%2)*8,green);break;
                case 9: // starflower: ivory star on two dark blades
                    stem(a,32,57,32,24,dark);leaf(a,32,46,9,29,green);leaf(a,32,40,53,32,dark);
                    bloom(a,32,23,5,0xd9d3b1,0xb79a57,24);break;
                case 10: // fadeleaf: pale translucent-looking pointed leaves
                    for(int k=0;k<5;k++){int x=9+k*11;stem(a,32,57,x,21+(k%2)*7,dark);leaf(a,32,47,x,9+(k%2)*12,0x9db6a2);}break;
                case 11: // blindweed: dark reed with black seed pods
                    for(int k=0;k<5;k++){int x=10+k*11,y=13+(k*5)%16;stem(a,31,57,x,y,green);a.oval(0x454451,x-4,y-4,10,17);a.line(0x897e82,1,x-1,y,x+2,y+7);}break;
            }
            return finish(a);
        }
    }
}

/** Original scene props. Frame grid and unused source pixels remain unchanged. */
final class SceneRelicArt {
    private static final String MIRROR="sprites/vault_mirror.png", SENTRY="sprites/sentry.png",
        FUNGUS="sprites/fungal_sentry.png", SPIRE="sprites/crystal_spire.png";
    static boolean supports(String p){return Set.of(MIRROR,SENTRY,FUNGUS,SPIRE).contains(p);}
    static BufferedImage render(String p,BufferedImage src){
        int w,h,sw,sh; int[] frames;
        switch(p){
            case MIRROR:sw=256;sh=32;w=16;h=23;frames=new int[]{0,1,2,3,4,5,6,7,8,9};break;
            case SENTRY:sw=32;sh=16;w=8;h=15;frames=new int[]{0,1,2};break;
            case FUNGUS:sw=128;sh=32;w=18;h=18;frames=new int[]{0};break;
            case SPIRE:sw=256;sh=128;w=29;h=40;frames=new int[]{0,1,2,3,4,8,9,10,11,12,16,17,18,19,20};break;
            default:throw new IllegalArgumentException(p);
        }
        if(src.getWidth()!=sw||src.getHeight()!=sh)throw new IllegalArgumentException("Unexpected atlas: "+p);
        BufferedImage out=new BufferedImage(sw*4,sh*4,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<sh*4;y++)for(int x=0;x<sw*4;x++)out.setRGB(x,y,src.getRGB(x/4,y/4));
        int cols=sw/w;w*=4;h*=4;
        for(int f:frames){
            try(Brush a=new Brush(w,h)){
                switch(p){
                    case MIRROR:mirror(a,f);break;
                    case SENTRY:sentry(a,f);break;
                    case FUNGUS:fungus(a);break;
                    default:spire(a,f/8,f%8);
                }
                out.setRGB(f%cols*w,f/cols*h,w,h,a.img.getRGB(0,0,w,h,null,0,w),0,w);
            }
        }
        return out;
    }
    private static final class Brush implements AutoCloseable{
        final BufferedImage img;final java.awt.Graphics2D g;
        Brush(int w,int h){
            img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=img.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.scale(w/64.0,h/64.0);
        }
        void color(int c){g.setColor(new java.awt.Color(c));}
        void poly(int c,int... p){color(c);java.awt.Polygon q=new java.awt.Polygon();for(int i=0;i<p.length;i+=2)q.addPoint(p[i],p[i+1]);g.fill(q);}
        void line(int c,float w,int... p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));java.awt.geom.Path2D q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.draw(q);}
        void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);}
        public void close(){g.dispose();}
    }
    private static void mirror(Brush a,int f){
        a.poly(0x211c23,2,58,2,18,12,6,22,1,42,1,52,6,62,18,62,58,57,62,7,62);
        a.poly(0x967b58,5,57,5,19,15,8,25,4,39,4,49,8,59,19,59,57,54,60,10,60);
        a.poly(0x302d38,10,55,10,21,19,12,27,8,37,8,45,12,54,21,54,55);
        a.poly(0x151b27,13,53,13,23,22,14,32,10,42,14,51,23,51,53);
        a.poly(0x253447,15,48,15,24,24,16,32,13,40,16,47,24,28,47);
        a.line(0xb6a17b,1.8f,7,55,7,20,16,10,25,6,39,6,48,10);
        a.line(0xa98c60,1,7,27,9,29,7,31);a.line(0xa98c60,1,55,27,53,29,55,31);
        a.line(0x544331,2,57,22,57,55,52,58,12,58);
        for(int y:new int[]{21,43}){a.oval(0x4c3b32,4,y,5,6);a.oval(0xbb9a60,5,y+1,2,3);a.oval(0x4c3b32,55,y,5,6);}
        a.poly(0xb39a69,28,7,32,2,36,7,32,12);
        a.line(0x686b78,1,17,50,45,24);
        if(f>0){
            java.awt.Shape clip=a.g.getClip();
            a.g.clip(new java.awt.Polygon(new int[]{13,13,22,32,42,51,51},new int[]{53,23,14,10,14,23,53},7));
            int x=-13+f*10;a.line(0x536e83,5,x-11,56,x+19,8);a.line(0xa6c2c8,1.5f,x-8,56,x+22,8);a.g.setClip(clip);
            // A tiny travelling highlight stays on the engraved border even at the ends.
            a.oval(0xc9bb90,7+f*5,56,2,2);
        }
    }
    private static void sentry(Brush a,int v){
        int[] mid={0x9b4850,0x5377a7,0x8c5aab},bright={0xe88d79,0x9bd6eb,0xd1a6ed};
        a.poly(0x25212b,32,1,49,12,54,25,62,32,54,39,49,52,32,63,15,52,10,39,2,32,10,25,15,12);
        a.poly(0x6e6974,32,4,45,14,50,30,45,50,32,59,19,50,14,30,19,14);
        a.poly(mid[v],32,8,44,24,46,34,32,54,18,34,20,24);
        a.poly(bright[v],32,8,32,31,20,24);
        a.poly(0x343043,32,31,46,34,32,54);
        a.poly(0xc1b3a5,2,32,15,25,15,39);a.poly(0x827c7d,62,32,49,25,49,39);
        a.oval(bright[v],27,26,10,10);a.oval(0x292831,30,29,4,4);
        if(v==1)a.line(bright[v],1.6f,19,42,32,48,45,42);
        if(v==2)a.line(bright[v],2,32,14,32,24);
    }
    private static void fungus(Brush a){
        a.poly(0x303b27,25,62,25,42,12,48,5,43,9,30,3,27,7,15,22,5,40,1,54,7,62,19,58,33,45,42,35,46,39,61);
        a.poly(0x73845a,27,59,29,36,18,40,15,33,24,23,40,17,50,22,42,39,33,44,36,59);
        a.poly(0x536b42,6,26,10,14,24,7,40,3,54,10,59,20,50,30,31,32,16,37);
        a.poly(0x9cb276,10,17,24,9,40,5,52,11,43,16,27,17,18,24);
        a.poly(0x384a30,15,31,30,23,44,21,52,25,44,31,25,35);
        for(int k=0;k<5;k++)a.line(0x89985f,1.6f,20+k*6,28-k,25+k*5,32-k);
        a.oval(0xb7cb84,30,19,12,9);a.oval(0x344126,34,21,5,5);
        a.line(0xa6b17c,2,30,43,30,54,28,59);a.line(0x4c5f3d,2,33,47,36,57);
    }
    private static void shard(Brush a,int x,int base,int tip,int width,int c,int hi,int dark){
        a.poly(0x292e36,x-width,base,x-width+1,tip+9,x,tip,x+width,tip+10,x+width,base-2,x+2,base+2);
        a.poly(c,x-width+2,base-2,x-width+3,tip+10,x,tip+2,x+width-2,tip+11,x+width-2,base-4,x+2,base);
        a.poly(hi,x,tip+2,x-width+3,tip+10,x-2,base-4,x+1,base-7);
        a.poly(dark,x+1,base-7,x+width-2,tip+11,x+width-2,base-4,x+2,base);
        a.line(hi,1,x-1,tip+6,x-2,base-8);
    }
    private static void spire(Brush a,int v,int damage){
        int[] mid={0x508bb4,0x5b9c68,0xb96e3f},hi={0xa2d8e6,0xb5e1a1,0xefd18a},dark={0x34516d,0x3e6750,0x794534};
        int c=mid[v],h=hi[v],d=dark[v];
        a.poly(0x34313a,2,58,12,51,29,50,49,52,61,58,55,62,11,62);
        if(damage==4){shard(a,15,59,46,7,c,h,d);shard(a,33,58,42,8,c,h,d);shard(a,51,59,49,7,c,h,d);return;}
        shard(a,11,58,28+damage*5,8,c,h,d);shard(a,52,58,23+damage*7,8,c,h,d);
        shard(a,22,58,19+damage*5,9,c,h,d);
        shard(a,35,58,1+damage*9,13,c,h,d);
        if(damage>0)a.line(0x39404a,1.8f,25,24+damage*7,34,31+damage*5,29,39+damage*3,40,47);
        if(damage>1)a.line(0x39404a,1.5f,42,43,49,46,45,52);
    }
}

/** Original encounter sprites: independent artwork inside existing engine frames. */
final class RareEncounterArt {
    private static final Map<String,int[]> SPECS=Map.of(
        "ghost",new int[]{128,16,14,15,8},"imp",new int[]{64,16,12,14,5},
        "shopkeeper",new int[]{32,16,14,14,2},"wandmaker",new int[]{64,16,12,14,4},
        "blacksmith",new int[]{64,16,13,16,4},"rot_heart",new int[]{128,16,16,16,8},
        "rot_lasher",new int[]{128,16,12,16,7});
    private static String key(String p){return p.startsWith("sprites/")&&p.endsWith(".png")?p.substring(8,p.length()-4):"";}
    static boolean supports(String p){return SPECS.containsKey(key(p));}
    static BufferedImage render(String p,BufferedImage src){
        int[] s=SPECS.get(key(p));if(s==null||src.getWidth()!=s[0]||src.getHeight()!=s[1])throw new IllegalArgumentException(p);
        BufferedImage out=new BufferedImage(s[0]*4,s[1]*4,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)out.setRGB(x,y,src.getRGB(x/4,y/4));
        int w=s[2]*4,h=s[3]*4;
        for(int f=0;f<s[4];f++)try(Brush a=new Brush(w,h)){
            switch(key(p)){
                case "ghost":ghost(a,f);break;
                case "imp":imp(a,f);break;
                case "shopkeeper":merchant(a,f);break;
                case "wandmaker":sage(a,f);break;
                case "blacksmith":smith(a,f);break;
                case "rot_heart":heart(a,f);break;
                case "rot_lasher":lasher(a,f);break;
                default:throw new AssertionError(p);
            }
            out.setRGB(f*w,0,w,h,a.img.getRGB(0,0,w,h,null,0,w),0,w);
        }
        return out;
    }
    private static final int INK=0x171d24,BRASS=0xa98c60,STEEL=0x8fa1a8;
    private static final class Brush implements AutoCloseable{
        final BufferedImage img;final java.awt.Graphics2D g;
        Brush(int w,int h){img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=img.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.scale(w/64.0,h/64.0);}
        void color(int c){g.setColor(new java.awt.Color(c));}
        void poly(int c,int... p){color(c);java.awt.Polygon q=new java.awt.Polygon();for(int i=0;i<p.length;i+=2)q.addPoint(p[i],p[i+1]);g.fill(q);}
        void line(int c,float w,int... p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));java.awt.geom.Path2D q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.draw(q);}
        void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);}
        void alpha(float a){g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,a));}
        public void close(){g.dispose();}
    }
    private static void ghost(Brush a,int f){
        if(f>=4){int k=f-4;a.alpha(1f-k*.2f);for(int i=0;i<5-k;i++){int x=14+i*8,y=22+(i*11+k*7)%27;a.poly(0x9bb7b8,x,y-5,x+5,y,x+1,y+8,x-3,y+1);}return;}
        a.g.translate(0,f==1?-3:0);a.alpha(.88f);
        a.poly(0x40535e,8,47,14,24,21,9,33,5,45,11,51,27,54,46,46,51,40,44,30,57,23,49,12,55);
        a.poly(0x91acaf,13,46,19,23,26,10,35,9,45,18,47,35,50,45,41,43,33,49,25,42,18,49);
        a.poly(0x607a86,19,47,23,29,30,26,30,47,27,50);a.poly(0xbfd2ce,23,21,27,13,35,12,41,19,39,29,27,30);
        a.poly(0x394550,27,20,36,19,39,24,35,29,28,27);a.oval(0xe4e9d8,29,22,3,3);a.oval(0xe4e9d8,35,21,3,3);
        int x=f==2?56:f==3?60:47,y=f==2?18:f==3?28:40;a.line(0x91acaf,5,40,30,x,y);a.line(0xc8d7ce,2,40,28,x,y-2);
    }
    private static void imp(Brush a,int f){
        int y=f==1?2:f==3?-2:0;
        a.line(INK,6,40,45,52,43,58,32,55,26);a.line(0x96534b,3,40,45,52,43,58,32,55,26);a.poly(0xbb7862,51,22,60,26,55,31);
        a.poly(INK,17,47,19,33,14,20,20,8,27,13,35,11,44,6,48,20,43,34,48,50,43,60,32,57,21,60);
        a.poly(0x9a514a,20,46,23,32,18,20,24,13,39,13,44,20,39,35,44,48,40,55,25,55);
        a.poly(0xc3ac85,18,19,16,5,25,15,27,20);a.poly(0xc3ac85,36,17,46,4,44,19,40,23);
        a.poly(0xbe7763,23,20,34,16,41,23,35,33,26,30);a.line(INK,2,24,23,29,24);a.line(INK,2,34,24,39,22);a.oval(0xf1c77d,26,23,3,2);a.oval(0xf1c77d,35,23,3,2);
        a.poly(0x5a3942,21,37,42,36,43,47,31,52,20,47);a.line(BRASS,2,22,39,40,39);
        a.line(INK,7,23,48,17+y,59);a.line(0x98514b,4,23,48,17+y,59);a.line(INK,7,38,48,45-y,59);a.line(0x98514b,4,38,48,45-y,59);
        if(f==4){a.line(0x9d6459,6,42,35,47,20,39,17);a.oval(0xd0a780,37,14,6,6);}else{a.line(0xa16054,5,22,35,10,40-y*3);a.line(0xa16054,5,42,35,49,39+y*2);if(f==2)a.oval(BRASS,7,34,6,5);}
    }
    private static void merchant(Brush a,int f){
        a.poly(INK,8,54,11,30,18,19,18,10,28,4,40,5,49,14,48,26,56,39,56,58,43,62,20,62);
        a.poly(0x465b55,12,53,16,32,24,25,40,25,50,36,52,55,40,58,22,58);
        a.poly(0x896e50,19,33,27,28,37,29,45,35,42,55,24,55);a.line(BRASS,3,24,40,42,40);a.oval(0xe0bb76,31,37,7,7);
        a.oval(0xb88f71,23,12,23,19);a.poly(0x675447,17,16,20,8,30,4,41,7,49,15,36,13,25,16);a.line(0x9a8b72,2,21,9,39,9);
        a.line(INK,2,27,20,30,20);a.line(INK,2,37,20,40,20);a.poly(0x6a483d,26,24,41,24,34,31,28,30);
        a.poly(0x57463c,6,42,18,36,24,45,20,57,8,57);a.line(BRASS,2,8,43,19,43);a.line(0xc2a086,6,45,35,49,45-f*5);a.oval(BRASS,47,42-f*5,7,7);
        a.line(INK,5,22,58,17,61);a.line(INK,5,42,58,47,61);
    }
    private static void sage(Brush a,int f){
        a.poly(INK,13,60,15,37,20,27,18,16,27,3,38,5,48,17,43,30,49,42,52,60);
        a.poly(0x67474c,17,58,20,36,28,28,39,29,46,40,48,58);a.poly(0x9a6d61,23,37,29,29,34,33,29,58,19,58);
        a.poly(0x9d8871,20,19,27,5,39,7,46,18,39,14,29,13);a.oval(0xb69274,26,16,17,18);a.poly(0xc6beb0,24,23,30,26,34,23,43,23,39,39,30,43,25,33);
        a.line(INK,2,28,21,31,21);a.line(INK,2,37,21,40,21);a.line(0x857a70,1.5f,33,30,32,38);a.line(BRASS,2,21,45,43,45);
        int y=24-f*5;a.line(INK,7,52,60,49,y);a.line(0x79614b,4,52,60,49,y);a.poly(0x6c9b9b,43,y,49,y-7,55,y,49,y+7);a.line(0xc4d8c6,1.5f,49,y-5,46,y);
        a.line(0xb69274,5,41,34,49,39-f*3);a.line(0x7d5558,6,23,34,15,43);
    }
    private static void smith(Brush a,int f){
        a.poly(INK,6,58,8,33,16,22,17,10,26,4,42,6,49,17,46,27,56,34,58,56,47,61,17,61);
        a.poly(0x788454,12,34,19,25,45,25,52,36,48,50,17,50);a.poly(0x57623d,18,14,26,8,41,9,46,17,40,28,24,28);a.poly(0xa0a371,22,15,31,12,40,14,38,23,27,24);
        a.line(INK,2,25,17,29,18);a.line(INK,2,35,18,39,17);a.poly(0xd7cab0,24,22,28,21,29,27,25,27);a.poly(0xd7cab0,37,21,41,22,40,27,36,27);
        a.poly(0x4d4647,16,32,27,29,37,29,48,32,45,56,20,56);a.poly(0x7e7773,23,36,40,36,42,50,21,50);a.line(STEEL,2,24,38,39,38);a.line(BRASS,2,19,52,45,52);
        a.line(INK,7,21,56,17,61);a.line(INK,7,43,56,47,61);
        int x=f==0?53:f==1?56:f==2?52:46,y=f==0?42:f==1?28:f==2?9:35;
        a.line(0x899664,8,45,34,x,y+5);a.line(0x695141,4,x,y+10,x,y-5);a.poly(INK,x-8,y-7,x+7,y-7,x+7,y+1,x-8,y+1);a.poly(STEEL,x-7,y-6,x+6,y-6,x+6,y-1,x-7,y-1);a.line(0xc9cbc0,1.3f,x-6,y-5,x+5,y-5);
        a.line(0x87915d,7,17,33,10,45);
    }
    private static void heart(Brush a,int f){
        if(f==0){for(int i=0;i<6;i++)a.line(0x525b3d,4,32,44,8+i*9,58-(i%2)*5);a.poly(INK,5,44,7,26,18,11,33,7,48,14,58,30,57,45,46,55,18,55);a.poly(0x783c49,10,40,13,25,22,14,32,12,47,18,53,31,50,44,43,49,20,49);a.poly(0x9f4d57,15,33,20,20,30,16,40,19,47,26,39,31,29,27,23,38);a.line(0xca8281,2,18,29,25,23,33,25);a.line(0x452a37,3,35,17,32,31,43,39,43,48);a.line(0x543b42,3,19,45,29,36,38,42);a.oval(0xb96966,27,29,8,8);return;}
        int size=48-f*5;int x=32-size/2,y=57-size;a.poly(0x4a4645,x,56,x+2,y+5,32,y,x+size-2,y+5,x+size,56,32,59);a.poly(0x716661,x+3,53,x+4,y+6,32,y+3,x+size-4,y+7,32,54);a.line(0x3c393b,2,32,y+4,29,y+size/2,36,53);if(f<=2)a.oval(0x8e4a50,30,y+7,6,6);else a.oval(0x9d9990,31,y+5,3,3);
    }
    private static void lasher(Brush a,int f){
        for(int i=0;i<4;i++)a.line(0x4b533b,4,32,54,9+i*15,60-i%2*4);
        if(f>=3){int k=f-3;int y=24+k*9;a.line(0x45473c,7,32,55,24,y+10,35,y);a.line(0x777d57,4,32,55,24,y+10,35,y);a.poly(0x747267,27,y,36,y-3,42,y+2,37,y+7,28,y+5);return;}
        int x=f==0?30:f==1?42:52,y=f==0?10:f==1?16:30;
        a.line(INK,11,32,56,23,41,34,28,x,y);a.line(0x66784a,7,32,56,23,41,34,28,x,y);a.line(0x9ca76a,2,29,54,21,41,32,27,x-2,y);
        a.poly(0x52603d,22,43,9,30,22,34,30,39);a.poly(0x7d8956,28,43,41,36,47,43,36,49);a.poly(INK,x-11,y+4,x-8,y-5,x+4,y-8,x+11,y-1,x+6,y+9,x-3,y+10);a.poly(0x87965b,x-8,y+2,x-6,y-4,x+4,y-5,x+8,y,x+3,y+7);a.poly(0x693e43,x-4,y+2,x+7,y,x+2,y+7);a.line(0xc7bc89,1.5f,x-3,y+2,x+2,y+5,x+5,y+1);
    }
}

/** First-pass original wild encounters, preserving the mixed-height rat king atlas. */
final class WildEncounterArt {
    private static final Map<String,int[]> SPECS=Map.of("ratking",new int[]{128,128,16,16,28},"sheep",new int[]{64,16,16,15,4},"bee",new int[]{256,16,16,16,11},"fungal_core",new int[]{128,32,27,27,1});
    private static String key(String p){return p.startsWith("sprites/")&&p.endsWith(".png")?p.substring(8,p.length()-4):"";}
    static boolean supports(String p){return SPECS.containsKey(key(p));}
    static BufferedImage render(String p,BufferedImage src){
        int[] s=SPECS.get(key(p));if(s==null||src.getWidth()!=s[0]||src.getHeight()!=s[1])throw new IllegalArgumentException(p);
        BufferedImage out=new BufferedImage(s[0]*4,s[1]*4,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)out.setRGB(x,y,src.getRGB(x/4,y/4));
        int w=s[2]*4,h=s[3]*4;
        for(int f=0;f<s[4];f++){
            boolean rat=key(p).equals("ratking");int x=rat?(f%7)*64:f*w,y=rat?new int[]{0,64,136,204}[f/7]:0,hh=rat&&f>=14?68:h;
            try(Brush a=new Brush(w,hh)){
                switch(key(p)){
                    case "ratking":rat(a,f/7,f%7);break;
                    case "sheep":sheep(a,f);break;
                    case "bee":bee(a,f);break;
                    case "fungal_core":fungus(a);break;
                    default:throw new AssertionError(p);
                }
                out.setRGB(x,y,w,hh,a.img.getRGB(0,0,w,hh,null,0,w),0,w);
            }
        }
        return out;
    }
    private static final int INK=0x171d24,BRASS=0xa98c60,STEEL=0x8fa1a8;
    private static final class Brush implements AutoCloseable{
        final BufferedImage img;final java.awt.Graphics2D g;
        Brush(int w,int h){img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=img.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.scale(w/64.0,h/64.0);}
        void color(int c){g.setColor(new java.awt.Color(c));}
        void poly(int c,int... p){color(c);java.awt.Polygon q=new java.awt.Polygon();for(int i=0;i<p.length;i+=2)q.addPoint(p[i],p[i+1]);g.fill(q);}
        void line(int c,float w,int... p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));java.awt.geom.Path2D q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.draw(q);}
        void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);}
        void alpha(float a){g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,a));}
        public void close(){g.dispose();}
    }
    private static void rat(Brush a,int v,int f){
        int[] cloak={0x71624e,0x697b87,0x637b55,0x8c4c51};int c=cloak[v];int step=f<2?0:new int[]{-3,-1,2,3,1}[f-2],bob=f==1?1:f>=2?Math.abs(step)/2:0;
        a.line(INK,5,21,49,11,53,6,48,7,43);a.line(0x87736b,2.4f,21,49,11,53,6,48,7,43);
        a.g.translate(0,-bob);
        a.poly(INK,14,54,17,34,25,25,21,18,24,12,30,11,41,12,48,18,48,28,52,36,55,53,44,58,22,57);
        a.poly(c,17,51,21,34,28,28,39,28,48,36,51,51,42,55,23,54);
        a.poly(0x413b40,22,50,27,34,33,31,34,54,23,54);a.line(BRASS,2,20,50,24,35,29,30);a.line(BRASS,2,48,39,48,51,41,54);
        a.oval(INK,19,12,14,14);a.oval(0x8c766b,22,15,8,8);a.oval(0x8d8170,27,14,21,21);
        a.poly(0xb4a38c,34,18,43,17,48,23,54,25,49,30,39,30,34,26);a.oval(INK,49,24,5,4);a.oval(0xe4c77c,40,20,4,3);a.line(0x4d4647,1,44,29,50,32,54,32);
        if(v==2){a.poly(0x384e3d,20,14,29,6,40,6,49,16,42,17,35,12,26,17);a.oval(BRASS,34,7,5,5);}
        else if(v==3){a.poly(0xa34e55,23,16,25,8,37,5,47,10,49,17);a.line(0xd0c7b5,3,23,17,47,17);a.oval(0xd0c7b5,36,6,6,6);}
        else {a.poly(0x5c4938,23,16,22,7,29,11,33,5,39,11,47,7,46,16);a.poly(BRASS,25,14,24,9,29,13,33,7,39,13,45,9,44,14);a.oval(0xc8d3b8,32,11,4,3);}
        if(v==1){a.poly(STEEL,21,33,30,30,35,38,31,45,22,42);a.line(0xd2d5cb,1,23,34,29,32,32,38);a.poly(STEEL,39,31,47,35,46,43,40,40);}
        a.line(INK,5,24,53,21-step,58);a.line(0x9b8271,3,24,53,21-step,58);a.line(INK,5,42,53,45+step,58);a.line(0x9b8271,3,42,53,45+step,58);
        a.line(0x8b7967,4,43,37,52,42-step);a.line(0x70543a,3,55,17,55,55-step);a.poly(BRASS,51,17,55,11,59,17,55,21);
    }
    private static void sheep(Brush a,int f){
        int drop=f==0?0:f==1?2:f==2?7:4;
        a.poly(INK,6,50,5,27,15,13,31,10,47,15,53,25,60,30+drop,60,45+drop,48,49,45,60,36,60,34,53,20,53,18,60,10,60);
        a.oval(0x81796a,9,16,42,36);a.oval(0xa9a397,12,13,38,31);
        for(int k=0;k<8;k++){int x=9+k%4*10,y=17+k/4*12+(k%2)*2;a.oval(k<4?0xbcb8aa:0x9b9487,x,y,15,14);a.line(0x807d72,1.3f,x+4,y+9,x+8,y+5,x+11,y+9);}
        a.oval(0x72685a,43,24+drop,15,19);a.oval(0xa8a08d,46,26+drop,12,14);a.oval(INK,53,31+drop,3,3);a.oval(0x615b51,55,38+drop,4,3);a.poly(0x77705e,43,29+drop,36,22+drop,45,22+drop);
        a.line(0x59574e,4,16,48,14,57);a.line(0x59574e,4,41,48,40,57);
    }
    private static void bee(Brush a,int f){
        if(f>=7){int k=f-7;int y=44+k*4,sz=13-k*3;a.oval(0x38333a,17+k*2,y,30-k*5,sz+5);a.oval(0x8f7541,19+k*2,y+2,24-k*5,sz);a.line(0x4d4230,2,25+k*2,y+3,28+k,y+sz);a.alpha(.65f);a.oval(0x9bafb4,11+k*4,y-4,10-k*2,8-k);return;}
        int shift=f>=3?Math.min(3,f-2)*3:0;int wing=f==1?8:f==2?15:f==4?5:f==5?12:0;
        a.g.translate(shift,0);a.alpha(.72f);a.oval(0x91b3c1,11,9+wing,19,23);a.oval(0xbad1d5,26,6+wing,18,23);a.line(0x647b86,1.5f,22,27,15,15+wing);a.line(0x647b86,1.5f,32,26,38,12+wing);a.alpha(1);
        a.poly(INK,7,37,17,25,34,23,48,28,54,39,46,49,24,52,13,46,2,40);
        a.poly(0xb49a54,9,37,19,28,34,26,45,30,48,39,42,46,24,49,16,43);
        a.poly(0x6a573b,19,28,24,26,23,37,30,48,24,49,18,39);a.poly(0x5b4b37,32,26,37,27,35,38,42,46,36,48,30,40);
        a.oval(0x594a35,42,29,12,18);a.oval(0xc5ac69,45,31,7,8);a.oval(INK,49,34,3,3);a.line(0x332f2e,1.6f,45,30,47,23,50,20);a.line(0x332f2e,1.6f,51,31,54,25,55,24);
        if(f>=3)a.poly(0x9a8b72,8,36,2,39,8,43);a.line(0xe1c58a,1.5f,15,34,20,30,30,29);
    }
    private static void fungus(Brush a){
        for(int i=0;i<7;i++)a.line(0x4b503b,3,31,49,5+i*9,59-i%2*4);
        a.poly(INK,3,36,4,20,12,10,25,3,41,4,55,13,61,24,60,36,49,45,39,48,36,58,27,61,24,47,13,47);
        a.poly(0x58683f,7,33,8,21,16,12,27,7,42,8,54,17,57,29,51,39,38,43,25,43,14,40);
        a.poly(0x9aa76a,10,23,18,13,28,9,41,10,51,17,44,20,32,19,21,25,13,30);
        a.poly(0x3f4b35,13,36,24,26,40,23,51,29,46,39,35,44,23,42);a.oval(0x7d8f56,23,27,23,17);a.oval(0xb7bd79,29,29,12,10);a.oval(0x485038,34,32,5,5);
        a.poly(0x7b7954,25,42,37,42,35,55,30,59,27,52);a.line(0xb5b18a,2,29,44,30,53);for(int i=0;i<5;i++)a.line(0x84965c,1.5f,16+i*7,20+(i%2)*3,18+i*7,25+(i%2)*3);
    }
}

/** First-pass mine creature art. Native animation addresses and unowned pixels are preserved. */
final class CrystalEncounterArt {
    private static final Map<String,int[]> SPECS=Map.of("sprites/crystal_wisp.png",new int[]{512,16,12,14,13,13,3},"sprites/crystal_guardian.png",new int[]{256,64,12,15,16,21,3},"sprites/fungal_spinner.png",new int[]{256,16,16,16,10,10,1});
    private static final int INK=0x202530;
    private static final int[][] PALETTES={{0x437aab,0xa7d7e6,0x354968},{0x568d60,0xbce0a7,0x385c4c},{0xb87643,0xf1d196,0x754533}};
    static boolean supports(String p){return SPECS.containsKey(p);}
    static BufferedImage render(String p,BufferedImage src){
        int[] s=SPECS.get(p);if(s==null||src.getWidth()!=s[0]||src.getHeight()!=s[1])throw new IllegalArgumentException(p);
        BufferedImage out=new BufferedImage(s[0]*4,s[1]*4,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)out.setRGB(x,y,src.getRGB(x/4,y/4));
        int w=s[2]*4,h=s[3]*4,cols=s[0]/s[2];
        for(int v=0;v<s[6];v++)for(int f=0;f<s[4];f++)try(Brush a=new Brush(w,h)){
            if(p.endsWith("wisp.png"))wisp(a,v,f);else if(p.endsWith("guardian.png"))guardian(a,v,f);else spinner(a,f);
            int slot=v*s[5]+f;out.setRGB(slot%cols*w,slot/cols*h,w,h,a.img.getRGB(0,0,w,h,null,0,w),0,w);
        }
        return out;
    }
    private static final class Brush implements AutoCloseable{
        final BufferedImage img;final java.awt.Graphics2D g;
        Brush(int w,int h){img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=img.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.scale(w/64.0,h/64.0);}
        void color(int c){g.setColor(new java.awt.Color(c));}
        void poly(int c,int... p){color(c);java.awt.Polygon q=new java.awt.Polygon();for(int i=0;i<p.length;i+=2)q.addPoint(p[i],p[i+1]);g.fill(q);}
        void line(int c,float w,int... p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));java.awt.geom.Path2D q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.draw(q);}
        void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);}
        void alpha(float a){g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,a));}
        public void close(){g.dispose();}
    }
    private static void gem(Brush a,int x,int y,int r,int[] p){
        a.poly(INK,x,y-r,x+r,y-2,x+r/2,y+r,x-r/2,y+r,x-r,y-2);
        a.poly(p[0],x,y-r+2,x+r-2,y-2,x+r/2-1,y+r-2,x-r/2+1,y+r-2,x-r+2,y-2);
        a.poly(p[1],x,y-r+2,x-2,y+2,x-r+2,y-2);a.poly(p[2],x-2,y+2,x+r-2,y-2,x+r/2-1,y+r-2);
        a.line(p[1],1,x,y-r+4,x-2,y+2);
    }
    private static void wisp(Brush a,int v,int f){
        int[] p=PALETTES[v];int y=f==1?32:29;
        if(f>=6){int k=f-6;y=29+Math.max(0,k-2)*6-(k==6?7:0);int r=13-k; a.alpha(Math.max(.45f,1-k*.08f));gem(a,32,y,r,p);a.oval(p[1],20+k,y-7+k,3,3);return;}
        int r=f>=2?15+(f-2)*3:13;
        if(f>=2){a.alpha(.38f);a.oval(p[0],32-r-4,y-r-4,r*2+8,r*2+8);a.alpha(1);}
        gem(a,32,y,r,p);a.poly(p[1],20,27,15,31,20,34,22,31);a.poly(p[0],44,26,49,29,44,33,42,29);
        if(f>=2){a.line(p[1],1.6f,12+(f-2)*2,35,18,40,25,42);a.line(p[1],1.6f,52-(f-2)*2,22,47,17,40,15);}
    }
    private static void guardian(Brush a,int v,int f){
        int[] p=PALETTES[v];
        if(f>=11){int k=f-11;int y=42+k*3;for(int i=0;i<3;i++)gem(a,16+i*16,y+(i%2)*4,Math.max(4,11-k),p);return;}
        int step=f>=2&&f<=7?new int[]{-5,-3,-1,2,4,6}[f-2]:0,bob=f==1?1:Math.abs(step)%3;
        a.g.translate(0,-bob);
        a.poly(INK,9,55,14,34,8,24,17,15,23,15,24,7,32,1,41,7,42,15,51,17,56,28,49,37,52,55,44,62,20,62);
        a.poly(p[2],14,34,22,22,42,22,50,35,44,49,20,49);a.poly(p[0],21,25,32,18,43,25,40,43,32,48,24,42);
        a.poly(p[1],24,24,32,19,32,32,25,37);gem(a,32,34,8,p);gem(a,32,11,10,p);a.line(p[1],2,27,13,37,13);
        int lx=18-step,rx=46+step;a.line(INK,10,24,45,lx,59);a.line(p[0],6,24,45,lx,59);a.line(INK,10,40,45,rx,59);a.line(p[0],6,40,45,rx,59);
        a.poly(p[1],lx-4,56,lx+3,55,lx+5,61,lx-5,61);a.poly(p[2],rx-5,56,rx+2,55,rx+5,61,rx-4,61);
        int ax=f==8?47:f==9?57:f==10?53:52,ay=f==8?13:f==9?25:f==10?39:39+step;
        gem(a,15,25,10,p);a.line(INK,11,17,29,11,42-step);a.line(p[0],6,17,29,11,42-step);
        a.line(INK,12,46,26,ax,ay);a.line(p[0],7,46,26,ax,ay);gem(a,ax,ay,6,p);
    }
    private static void spinner(Brush a,int f){
        int[] p={0x66784a,0xb5c786,0x3b5136};
        if(f>=6){int k=f-6;for(int i=0;i<5-k;i++){int x=14+i*9,y=37+(i*7+k*4)%17;a.poly(p[2],x-5,y,x,y-6,x+6,y+2,x+2,y+6);a.line(p[1],1,x-2,y,x+2,y-3);}return;}
        int step=f==2?-4:f==3?4:f==1?1:0;int shift=f==4?3:f==5?5:0;
        for(int side:new int[]{-1,1})for(int i=0;i<4;i++){int y=20+i*9,x=32+side*9,ex=32+side*(i==0||i==3?24:28);int ey=y+(i%2==0?step:-step)+(i-2)*3;a.line(INK,6,x,y,32+side*19,y-5,ex,ey);a.line(p[0],3,x,y,32+side*19,y-5,ex,ey);}
        a.poly(INK,16,38,19,18,29,8,40,10,49,23,48,39,41,48,45,56,32,60,21,55,24,47);
        a.oval(p[2],20,13,26,31);a.oval(p[0],23,13,20,23);a.poly(p[1],24,22,30,16,38,17,41,23,33,21,26,27);
        for(int i=0;i<4;i++){int x=24+i*5,y=23+(i%2)*9;a.oval(0x9ca86b,x,y,5,5);a.oval(p[1],x+1,y,2,2);}
        a.oval(p[0],23+shift,40,20,15);a.oval(INK,27+shift,45,3,3);a.oval(INK,36+shift,45,3,3);a.line(p[1],2,27+shift,51,24+shift,58);a.line(p[1],2,37+shift,51,40+shift,58);
    }
}

/** First-pass original summoned entities; preserve the engine's frame addresses. */
final class SummonArt {
    static boolean supports(String p){return p.equals("sprites/wraith.png")||p.equals("sprites/lotus.png");}
    static BufferedImage render(String p,BufferedImage src){
        if(!supports(p))throw new IllegalArgumentException(p);
        boolean wraith=p.endsWith("wraith.png");int sw=wraith?128:32,sh=wraith?32:16,w=wraith?56:76,h=wraith?60:64;
        if(src.getWidth()!=sw||src.getHeight()!=sh)throw new IllegalArgumentException(p);
        BufferedImage out=new BufferedImage(sw*4,sh*4,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)out.setRGB(x,y,src.getRGB(x/4,y/4));
        for(int f=0;f<(wraith?8:1);f++)try(Brush a=new Brush(w,h)){
            if(wraith)wraith(a,f);else lotus(a);
            out.setRGB(f*w,0,w,h,a.img.getRGB(0,0,w,h,null,0,w),0,w);
        }
        return out;
    }
    private static final class Brush implements AutoCloseable{
        final BufferedImage img;final java.awt.Graphics2D g;
        Brush(int w,int h){img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=img.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.scale(w/64.0,h/64.0);}
        void color(int c){g.setColor(new java.awt.Color(c));}
        void poly(int c,int... p){color(c);java.awt.Polygon q=new java.awt.Polygon();for(int i=0;i<p.length;i+=2)q.addPoint(p[i],p[i+1]);g.fill(q);}
        void line(int c,float w,int... p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));java.awt.geom.Path2D q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.draw(q);}
        void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);}
        void alpha(float a){g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,a));}
        public void close(){g.dispose();}
    }
    private static void wraith(Brush a,int f){
        if(f>=4){int k=f-4;a.alpha(.78f-k*.14f);for(int i=0;i<5-k;i++){int x=13+i*9+k*2,y=18+(i*7+k*4)%30;a.poly(0x59616d,x-4,y,x+2,y-8,x+6,y+4,x,y+11);a.line(0x9ca5ae,1,x+1,y-5,x+2,y+2);}return;}
        int bob=f==1?-3:0;a.g.translate(0,bob);a.alpha(.88f);
        a.poly(0x252731,7,48,13,28,21,13,31,7,43,13,49,26,52,43,58,50,45,48,39,57,30,51,17,56);
        a.poly(0x414f5b,12,46,19,25,24,16,31,10,40,16,45,26,44,41,50,48,39,47,34,52,27,45,19,50);
        a.poly(0x191b25,24,20,31,14,39,20,41,29,34,37,26,31);
        a.line(0x777e89,2,20,27,24,17,31,12,38,16);a.line(0xa6b2b6,2,28,25,31,26);a.line(0xa6b2b6,2,35,26,38,24);
        a.line(0x555c69,2,24,35,21,46,28,42);a.line(0x555c69,2,39,34,42,45,36,49);
        int x=f==2?54:f==3?59:49,y=f==2?16:f==3?26:39;a.line(0x262b35,7,42,32,x,y);a.line(0x727d89,2,42,31,x,y-1);
    }
    private static void lotus(Brush a){
        a.poly(0x293d32,3,47,11,34,25,37,32,28,41,35,52,32,61,44,55,55,39,60,21,58,8,54);
        a.poly(0x52735a,6,46,15,37,30,43,21,53,10,51);a.poly(0x627d5e,35,45,48,36,58,44,51,53,39,55);
        a.line(0x94a57c,1.5f,12,44,28,48,21,52);a.line(0x94a57c,1.5f,51,43,40,48,44,53);
        a.poly(0x8c7040,10,34,7,22,22,29,25,17,32,10,39,17,42,29,57,22,54,35,46,44,32,50,18,44);
        a.poly(0xa98c60,14,32,10,24,24,32,28,44,19,40);a.poly(0xc9ae66,50,32,54,24,40,32,36,44,45,40);
        a.poly(0xd5be80,23,29,26,17,32,11,38,17,41,29,32,40);a.poly(0x9f804c,23,30,32,40,41,30,39,43,32,48,25,43);
        a.poly(0xf0d99c,27,27,32,15,35,27,32,34);a.oval(0xc59b48,29,34,6,6);a.line(0xf0d99c,1.5f,15,29,21,34,24,40);a.line(0xe4c57c,1.5f,49,29,43,34,40,40);
    }
}

/** Original first-pass mine raiders and larva, respecting native frame addresses. */
final class MineRaidersArt {
 private static final Map<String,int[]> SPECS=Map.of("sprites/gnoll_guard.png",new int[]{256,16,12,16,11,1},"sprites/gnoll_sapper.png",new int[]{256,16,12,15,11,1},"sprites/gnoll_geomancer.png",new int[]{256,32,12,16,11,2},"sprites/larva.png",new int[]{128,8,12,8,9,1});
 static boolean supports(String p){return SPECS.containsKey(p);}
 static BufferedImage render(String p,BufferedImage src){
  int[] s=SPECS.get(p);if(s==null||src.getWidth()!=s[0]||src.getHeight()!=s[1])throw new IllegalArgumentException(p);
  BufferedImage out=new BufferedImage(s[0]*4,s[1]*4,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)out.setRGB(x,y,src.getRGB(x/4,y/4));
  int w=s[2]*4,h=s[3]*4;
  int kind=p.contains("guard")?0:p.contains("sapper")?1:p.contains("geomancer")?2:3;
  for(int v=0;v<s[5];v++)for(int f=0;f<s[4];f++)try(Brush a=new Brush(w,h)){
   if(kind==3)larva(a,f);else gnoll(a,kind,v==1,f);
   out.setRGB(f*w,v*h,w,h,a.img.getRGB(0,0,w,h,null,0,w),0,w);
  }
  return out;
 }
 private static final class Brush implements AutoCloseable{
  final BufferedImage img;final java.awt.Graphics2D g;
  Brush(int w,int h){img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=img.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.translate(2,2);g.scale((w-4)/64.0,(h-4)/64.0);}
  void color(int c){g.setColor(new java.awt.Color(c));}
  void poly(int c,int... p){color(c);java.awt.Polygon q=new java.awt.Polygon();for(int i=0;i<p.length;i+=2)q.addPoint(p[i],p[i+1]);g.fill(q);}
  void line(int c,float w,int... p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));java.awt.geom.Path2D q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.draw(q);}
  void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);}
  public void close(){g.dispose();}
 }
 private static void gnoll(Brush a,int kind,boolean stone,int f){
  int ink=0x242329,fur=stone?0x777b78:0xa37e59,light=stone?0xb5b8af:0xd3b18a,dark=stone?0x515854:0x614738;
  int coat=stone?0x626963:new int[]{0x74433e,0x59604b,0x826b41}[kind],metal=stone?0x8da4ad:0xa98c60;
  if(f>=8){int k=f-8; a.g.translate(32,39+k*2);a.g.rotate(Math.toRadians(-24-k*24));a.g.scale(.68,.68-k*.04);a.g.translate(-32,-32);}
  int step=f>=4&&f<=7?new int[]{-5,-2,3,6}[f-4]:0,bob=f==1?2:0;
  a.g.translate(0,bob);
  a.line(ink,7,23,42,18-step,53,13-step,59);a.line(dark,4,23,42,18-step,53,13-step,59);
  a.line(ink,7,39,42,42+step,53,48+step,59);a.line(dark,4,39,42,42+step,53,48+step,59);
  a.poly(ink,14,32,21,24,39,24,49,32,45,46,34,50,18,46);a.poly(coat,18,33,23,27,38,27,45,33,41,43,33,47,21,43);
  a.poly(dark,20,36,31,29,39,33,35,45,22,44);a.line(metal,2,20,42,34,45,42,41);
  a.oval(ink,23,35,3,3);a.oval(metal,23,35,2,2);
  // Hyena-like ears, sloping muzzle and mane are part of every pose.
  a.poly(ink,17,25,16,8,24,13,31,6,40,9,47,21,55,26,52,32,36,34,24,30);
  a.poly(fur,20,24,20,12,26,17,32,10,39,12,44,22,51,27,49,30,36,31,25,27);
  a.poly(light,31,13,40,15,43,24,50,27,38,29,33,23);a.poly(dark,21,15,28,20,26,27,19,30);
  a.oval(ink,40,20,4,3);a.oval(ink,49,25,4,3);a.line(ink,1,42,29,47,30,50,29);
  if(!stone)a.oval(0xd9b96f,41,20,1,1);
  int ax=f==2?51:f==3?55:47,ay=f==2?(kind==2?22:17):f==3?31:40;
  a.line(ink,8,41,31,ax,ay);a.line(fur,5,41,31,ax,ay);a.line(ink,8,20,32,13,42);a.line(fur,5,20,32,13,42);
  if(kind==0){a.poly(ink,4,29,15,24,24,30,23,44,15,51,5,44);a.poly(metal,7,30,15,27,21,31,20,43,15,47,8,43);a.poly(coat,10,33,15,29,19,33,17,43,12,43);a.line(light,1.3f,8,31,15,28,20,31);a.line(ink,5,ax-2,ay+9,ax,ay-12);a.line(metal,2,ax-2,ay+9,ax,ay-12);a.poly(metal,ax,ay-14,ax+5,ay-9,ax,ay-5,ax-4,ay-9);}
  else if(kind==1){a.poly(ink,4,26,15,24,20,30,17,46,6,46);a.poly(coat,7,28,14,27,17,32,15,43,8,43);a.line(metal,2,8,30,15,30);a.line(ink,5,ax-4,ay+12,ax,ay-10);a.line(dark,3,ax-4,ay+12,ax,ay-10);a.poly(metal,ax-10,ay-10,ax+5,ay-13,ax+7,ay-8,ax+1,ay-6);}
  else {a.poly(coat,17,29,31,26,40,29,39,52,25,52,16,46);a.line(metal,2,20,33,25,30,30,35,35,30);a.line(ink,5,ax-3,ay+15,ax,ay-15);a.line(dark,3,ax-3,ay+15,ax,ay-15);a.poly(metal,ax,ay-20,ax+6,ay-13,ax,ay-7,ax-6,ay-13);a.poly(light,ax,ay-18,ax+3,ay-13,ax,ay-11);}
  if(stone){a.poly(metal,15,27,21,22,26,27,23,33,17,34);a.poly(metal,34,34,42,30,45,38,40,46,34,42);a.line(dark,1.5f,18,26,21,29,19,32);a.line(dark,1.5f,40,33,38,39,42,42);}
 }
 private static void larva(Brush a,int f){
  int ink=0x342c29,hi=0xbeb08a,mid=0x948560,shadow=0x5c5b40;
  if(f==8){a.poly(ink,6,46,18,34,35,35,46,41,58,47,53,55,12,55);a.poly(shadow,10,46,20,39,34,40,49,45,54,51,13,51);a.line(hi,2,18,43,30,42,41,46);return;}
  int stretch=f==6?5:f==7?9:0;
  for(int i=0;i<5;i++){int x=4+i*10,y=27+(f<4?(int)Math.round(4*Math.sin((i+f)*1.5)):0)-(i==4&&(f==5||f==6)?10:0);int width=i==4?15+Math.min(4,stretch):15;
   a.oval(ink,x,y,width,25);a.oval(mid,x+2,y+2,width-4,20);a.oval(hi,x+3,y+3,width-6,10);a.line(shadow,2,x+4,y+17,x+width-4,y+17);if(i==4){a.oval(ink,x+7,y+6,3,4);a.line(ink,2,x+width-6,y+15,x+width-2,y+16);}}
  if(f==7)a.line(hi,2,52,30,61,23);if(f==5)a.line(shadow,2,55,24,59,19);
 }
}

/** Original first-pass summoning sprites, including irregular ward UV rectangles. */
final class InvocationArt {
 private static final String W="sprites/wards.png", H="sprites/spirit_hawk.png", L="sprites/ninja_log.png";
 static boolean supports(String p){return p.equals(W)||p.equals(H)||p.equals(L);}
 static BufferedImage render(String p,BufferedImage src){
  if(!supports(p)||src.getWidth()!=(p.equals(H)?128:64)||src.getHeight()!=16)throw new IllegalArgumentException(p);
  int sw=src.getWidth(),sh=src.getHeight();BufferedImage out=new BufferedImage(sw*4,sh*4,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<sh*4;y++)for(int x=0;x<sw*4;x++)out.setRGB(x,y,src.getRGB(x/4,y/4));
  int[][] rects=p.equals(W)?new int[][]{{0,0,9,10},{10,0,11,12},{22,0,15,16},{38,0,6,13},{45,0,6,15},{52,0,8,15}}:new int[p.equals(H)?7:5][4];
  if(!p.equals(W)){int w=p.equals(H)?15:11,h=p.equals(H)?15:12;for(int f=0;f<rects.length;f++)rects[f]=new int[]{f*w,0,w,h};}
  for(int f=0;f<rects.length;f++){int[] r=rects[f];int w=r[2]*4,h=r[3]*4;
   try(Brush a=new Brush(w,h)){if(p.equals(W))ward(a,f);else if(p.equals(H))hawk(a,f);else log(a,f);out.setRGB(r[0]*4,r[1]*4,w,h,a.img.getRGB(0,0,w,h,null,0,w),0,w);}
  }return out;
 }
 private static final class Brush implements AutoCloseable{
  final BufferedImage img;final java.awt.Graphics2D g;
  Brush(int w,int h){img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=img.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.translate(2,2);g.scale((w-4)/64.0,(h-4)/64.0);}
  void color(int c){g.setColor(new java.awt.Color(c));}
  void poly(int c,int... p){color(c);java.awt.Polygon q=new java.awt.Polygon();for(int i=0;i<p.length;i+=2)q.addPoint(p[i],p[i+1]);g.fill(q);}
  void line(int c,float w,int... p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));java.awt.geom.Path2D q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.draw(q);}
  void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);}
  void alpha(float a){g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,a));}
  public void close(){g.dispose();}
 }
 private static final int INK=0x171d24;
 private static void ward(Brush a,int f){
  int mid=0x8465a4,light=0xd4b9e8,dark=0x4c3b66,metal=0x8fa1a8;
  if(f<3){int r=13+f*6; a.poly(INK,32,3,32+r,29,32,58,32-r,29);a.poly(mid,32,7,30+r,29,32,53,34-r,29);a.poly(light,32,7,32,29,34-r,29);a.poly(dark,32,29,30+r,29,32,53);a.line(metal,2,32,4,32+r,29,32,56,32-r,29,32,4);if(f>0){a.line(light,2,32-r,29,32,37,32+r,29);a.oval(light,28,25,8,8);}if(f==2){a.poly(metal,5,30,13,22,18,30,13,38);a.poly(metal,46,30,51,22,59,30,51,38);}}
  else{int k=f-3;a.poly(INK,14,55,18,16,32,3,46,16,50,55,32,61);a.poly(metal,19,53,23,17,32,7,41,17,45,53,32,57);a.poly(dark,24,49,26,19,32,12,38,19,40,49,32,53);a.poly(mid,32,15,39,29,32,46,25,29);a.poly(light,32,15,32,30,25,29);a.line(light,1.8f,32,22,36,29,32,36,28,29,32,22);for(int i=0;i<=k;i++)a.line(0xc5ac78,2,22,42+i*4,42,42+i*4);}
 }
 private static void hawk(Brush a,int f){
  int mid=0x628ca6,light=0xc6e2e2,dark=0x354f68;
  if(f>=4){int k=f-4;a.alpha(.85f-k*.2f);for(int i=0;i<5-k;i++){int x=12+i*9,y=20+(i*7+k*4)%24;a.poly(mid,x-4,y,x+1,y-7,x+5,y+2,x,y+8);a.line(light,1.5f,x,y-4,x,y+3);}return;}
  int tip=f==1?10:f==2?21:f==3?43:31;int tail=f==3?51:55;
  a.alpha(.94f);a.poly(INK,3,tip,13,tip+3,23,24,32,20,41,24,51,tip+3,61,tip,54,tip+12,44,37,38,43,32,tail,26,43,20,37,10,tip+12);
  a.poly(mid,5,tip+2,15,tip+5,24,27,30,23,28,38,21,35,12,tip+9);a.poly(mid,59,tip+2,49,tip+5,40,27,34,23,36,38,43,35,52,tip+9);
  a.line(light,2,7,tip+4,18,tip+7,27,30);a.line(light,2,57,tip+4,46,tip+7,37,30);
  a.poly(dark,26,30,32,21,38,30,37,41,32,tail-3,27,41);a.poly(light,27,27,32,21,37,27,35,35,29,35);a.poly(0xb7a36c,29,34,35,34,32,40);a.oval(INK,29,27,2,3);a.oval(INK,34,27,2,3);
 }
 private static void log(Brush a,int f){
  int wood=0x967b58,light=0xb39a70,dark=0x493d32,red=0x8e4846;
  if(f>=2){int k=f-2;for(int i=0;i<4-k;i++){int x=10+i*13,y=36+(i*9+k*5)%14;a.poly(INK,x-5,y,x+3,y-9,x+9,y-2,x+4,y+9);a.poly(wood,x-3,y,x+3,y-6,x+6,y-2,x+2,y+5);a.line(light,1.5f,x+2,y-4,x,y+3);}return;}
  int tilt=f==1?4:0;a.poly(INK,12,53,15,12,25,5,45,9,53,18,50,54,39,61,22,59);a.poly(wood,17,50,20,16,28,10,43,13,48,20,45,51,38,56,23,55);
  a.poly(dark,35,18,47,19,44,52,35,55);a.oval(light,20,7,27,15);a.oval(wood,25,11,17,8);a.oval(dark,30,13,8,4);
  a.line(light,2,24,23,22,39,26,49);a.line(dark,2,32,23,30,35,34,48);a.poly(red,16,27+tilt,49,24+tilt,49,33+tilt,16,36+tilt);a.line(0xc69477,1.5f,18,28+tilt,46,25+tilt);a.poly(0xa6a7a0,26,28+tilt,36,27+tilt,37,33+tilt,26,34+tilt);a.line(INK,1,29,30+tilt,33,30+tilt);
  if(f==1)a.line(0xe0c2a0,2,23,23,32,36,29,45);
 }
}

/** Provisional original aquatic and undead sprites, preserving native UVs. */
final class DepthCreatureArt {
 static boolean supports(String p){return p.equals("sprites/piranha.png")||p.equals("sprites/undead.png");}
 static BufferedImage render(String p,BufferedImage src){
  boolean fish=p.equals("sprites/piranha.png");int sh=fish?32:16;
  if(!supports(p)||src.getWidth()!=256||src.getHeight()!=sh)throw new IllegalArgumentException(p);
  BufferedImage out=new BufferedImage(1024,sh*4,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<out.getHeight();y++)for(int x=0;x<1024;x++)out.setRGB(x,y,src.getRGB(x/4,y/4));
  for(int v=0;v<(fish?2:1);v++)for(int f=0;f<(fish?15:17);f++)try(Brush a=new Brush()){
   if(fish)fish(a,v,f);else undead(a,f);
   out.setRGB(f*48,v*64,48,64,a.im.getRGB(0,0,48,64,null,0,48),0,48);
  }return out;
 }
 private static final int INK=0x23252c;
 private static final class Brush implements AutoCloseable{
  final BufferedImage im=new BufferedImage(48,64,BufferedImage.TYPE_INT_ARGB);final java.awt.Graphics2D g=im.createGraphics();
  Brush(){g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.translate(3,3);g.scale(42/64.0,58/64.0);}
  void color(int c){g.setColor(new java.awt.Color(c));}
  void poly(int c,int... p){color(c);java.awt.Polygon q=new java.awt.Polygon();for(int i=0;i<p.length;i+=2)q.addPoint(p[i],p[i+1]);g.fill(q);}
  void line(int c,float w,int... p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));java.awt.geom.Path2D q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.draw(q);}
  void oval(int c,int x,int y,int w,int h){color(c);g.fillOval(x,y,w,h);}
  void alpha(float a){g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,a));}
  public void close(){g.dispose();}
 }
 private static void fish(Brush a,int v,int f){
  int mid=v==0?0x52788b:0x648f88,hi=v==0?0xb5c4c6:0xc2ded2,dark=v==0?0x354956:0x3e5b61;
  if(f<3)a.alpha(v==0?.48f:.54f);else if(v==1)a.alpha(.78f);
  if(f>=12){int k=f-12;a.poly(INK,5+k*3,50,18,44+k*2,39,45+k*3,58-k*3,51,43,56,17,56);a.poly(mid,10+k*3,50,20,47+k*2,39,48+k*2,53-k*3,51,40,54,18,54);a.line(hi,1.7f,25,48+k*2,34,52);a.line(0x697b7d,1.5f,7+k*3,59,57-k*3,59);return;}
  if(f<3){mid=v==0?0x344650:0x415853;hi=v==0?0x52636c:0x61776c;dark=0x293740;}
  int lift=f<3?f*2:new int[]{7,13,20,25,28,23,17,10,5}[f-3];
  int tail=f%3*3-3,jaw=f>=3?Math.max(1,9-Math.abs(f-7)*2):1;
  a.g.translate(0,30-lift);
  a.poly(INK,4,9+tail,18,13,25,6,36,2,43,5,50,4,59,12,60,21+jaw,51,28+jaw,34,29,20,24,4,29+tail,9,19);
  a.poly(dark,7,12+tail,19,17,19,22,7,25+tail,12,19);a.poly(mid,18,17,27,9,38,7,49,7,56,13,56,20+jaw,49,25+jaw,34,26,23,22);
  a.poly(hi,23,18,30,11,39,9,47,10,43,16,35,17,30,23);a.poly(dark,28,23,39,20,48,23+jaw,44,27,34,25);
  a.poly(mid,28,10,30,2,39,5,45,9);a.line(hi,1,30,5,36,7);a.line(hi,1.4f,10,16+tail,19,19);
  a.oval(INK,47,10,7,7);a.oval(f<3?hi:v==0?0xd4b26a:0xc9f0e2,49,11,3,3);a.poly(INK,45,18,59,17,57,20+jaw,47,22+jaw);a.line(hi,1.6f,48,19,50,21,52,19,54,21,56,19);
  if(v==1){a.line(hi,1,26,16,34,20,42,16);a.line(hi,1,35,20,36,24);}
 }
 private static void undead(Brush a,int f){
  int bone=0xbeb9a3,light=0xe0d4b8,cloth=0x63564d,metal=0x788385;
  if(f>=10&&f<=13){int k=f-10;a.g.translate(32,38+k*4);a.g.rotate(Math.toRadians(-20-k*21));a.g.scale(.65,.62-k*.045);a.g.translate(-32,-32);}
  int bob=f<4?f:0,step=f>=4&&f<=9?new int[]{-6,-4,-1,2,4,6}[f-4]:0;
  a.g.translate(0,bob);
  a.line(INK,8,24,42,21-step,52,17-step,58);a.line(bone,4,24,42,21-step,52,17-step,58);a.line(INK,8,40,42,43+step,52,46+step,58);a.line(bone,4,40,42,43+step,52,46+step,58);
  a.poly(INK,13,31,20,23,42,23,50,32,44,44,34,48,19,44);a.poly(cloth,17,32,23,26,39,26,46,32,40,42,33,45,22,42);
  a.line(bone,3,32,27,32,42);for(int i=0;i<3;i++){a.line(bone,2,24,29+i*4,32,32+i*4,40,29+i*4);}a.poly(metal,17,30,21,25,27,29,23,36,17,35);
  a.poly(INK,18,23,18,13,23,6,34,4,43,10,46,20,39,27,27,29);a.poly(bone,21,21,21,13,26,9,34,7,40,12,42,20,37,24,28,25);a.poly(light,22,14,27,10,34,9,37,12,28,15);a.oval(INK,24,15,7,6);a.oval(INK,34,15,6,6);a.poly(INK,31,19,34,22,29,22);a.line(0x675f53,1.4f,27,24,36,24);
  int ax=f==14?48:f==15?54:f==16?55:48,ay=f==14?14:f==15?26:f==16?40:41+step/2;
  a.line(INK,7,41,31,ax,ay);a.line(bone,3.8f,41,31,ax,ay);a.line(INK,7,21,32,13,42-step/2);a.line(bone,3.8f,21,32,13,42-step/2);a.line(metal,2,13,42-step/2,10,47-step/2);
  if(f>=14){a.line(light,1.7f,ax-2,ay,ax+4,ay-3);}
 }
}

/** Original provisional animated stone guardians with six native armor tiers. */
final class StatueArt {
 static boolean supports(String p){return p.equals("sprites/statue.png");}
 static BufferedImage render(String p,BufferedImage src){
  if(!supports(p)||src.getWidth()!=256||src.getHeight()!=64)throw new IllegalArgumentException(p);
  BufferedImage out=new BufferedImage(1024,256,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<256;y++)for(int x=0;x<1024;x++)out.setRGB(x,y,src.getRGB(x/4,y/4));
  int[] starts={0,21,32,43,54,65};
  for(int t=0;t<6;t++)for(int f=0;f<(t==0?16:11);f++)try(Brush a=new Brush()){
   draw(a,t,f);int slot=starts[t]+f;
   out.setRGB(slot%21*48,slot/21*60,48,60,a.im.getRGB(0,0,48,60,null,0,48),0,48);
  }return out;
 }
 private static final class Brush implements AutoCloseable{
  final BufferedImage im=new BufferedImage(48,60,BufferedImage.TYPE_INT_ARGB);final java.awt.Graphics2D g=im.createGraphics();
  Brush(){g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.translate(3,3);g.scale(42/64.0,54/64.0);}
  void color(int c){g.setColor(new java.awt.Color(c));}
  void poly(int c,int... p){color(c);java.awt.Polygon q=new java.awt.Polygon();for(int i=0;i<p.length;i+=2)q.addPoint(p[i],p[i+1]);g.fill(q);}
  void line(int c,float w,int... p){color(c);g.setStroke(new java.awt.BasicStroke(w,1,1));java.awt.geom.Path2D q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.draw(q);}
  public void close(){g.dispose();}
 }
 private static final int INK=0x171d24,STONE=0x879a99,HI=0xc4baa1,DARK=0x52636c;
 private static void draw(Brush a,int t,int f){
  int[] coat={0x8e9183,0x806854,0x6a7779,0x587b86,0x8e7146,0x6b566d};
  int[] trim={0xc0c0ac,0xb4a080,0xb1babc,0x9ec2ce,0xe3c48a,0xc3a3b8};
  int c=coat[t],h=trim[t];
  if(f>=11){int k=f-11;for(int i=0;i<5-k/2;i++){int x=9+i*10+k,y=42+(i*7+k*3)%11;a.poly(INK,x-5,y,x,y-8+k,x+7,y-3,x+4,y+6,x-5,y+5);a.poly(STONE,x-3,y,x,y-6+k,x+5,y-2,x+2,y+4);a.line(HI,1,x,y-5+k,x+4,y-2);}return;}
  int bob=f==1?2:0,step=f>=2&&f<=7?new int[]{-6,-4,-1,2,4,6}[f-2]:0;
  a.g.translate(0,bob);
  a.line(INK,8,24,43,21-step,52,16-step,58);a.line(DARK,5,24,43,21-step,52,16-step,58);a.line(INK,8,40,43,43+step,52,48+step,58);a.line(STONE,5,40,43,43+step,52,48+step,58);
  a.poly(c,16-step,53,23-step,53,24-step,59,12-step,59);a.poly(c,42+step,53,49+step,53,52+step,59,40+step,59);
  a.poly(INK,12,30,20,23,44,23,52,30,46,44,34,49,18,44);a.poly(c,17,31,23,26,41,26,47,31,42,42,33,45,22,42);
  a.poly(h,19,30,26,27,34,29,30,35,22,38);a.poly(DARK,35,30,43,30,40,41,33,45);a.line(h,1.8f,20,40,32,44,43,40);
  a.line(DARK,1,28,30,31,33,29,37);
  a.poly(INK,19,23,18,13,24,5,35,4,44,11,45,22,35,29,25,27);a.poly(STONE,22,21,22,13,27,8,35,7,41,13,41,21,34,25,27,24);a.poly(HI,23,13,28,8,35,8,34,14,26,17);a.line(INK,2,25,18,38,18);a.line(DARK,1.4f,34,19,32,24,36,26);
  if(t>0){a.poly(c,18,13,21,7,32,3,44,8,47,14,41,16,32,11,23,16);a.line(h,1.5f,22,8,32,5,42,9);a.poly(c,10,30,17,23,25,28,21,35,12,36);a.poly(c,39,28,47,23,54,29,51,36,42,35);a.line(h,1.5f,12,29,17,25,23,29);}
  if(t>=3){a.poly(h,28,28,32,25,36,28,32,33);a.line(h,1,27,37,32,40,37,37);}
  int ax=f==8?46:f==9?53:f==10?53:47,ay=f==8?22:f==9?30:f==10?44:39+step/3;
  a.line(INK,8,42,31,ax,ay);a.line(STONE,5,42,31,ax,ay);a.line(INK,8,20,31,12,42-step/2);a.line(STONE,5,20,31,12,42-step/2);
  a.line(INK,5,ax-3,ay+10,ax,ay-12);a.line(h,2.4f,ax-3,ay+10,ax,ay-12);a.poly(c,ax-5,ay-4,ax+5,ay-3,ax+4,ay,ax-5,ay);a.poly(h,ax-2,ay-12,ax,ay-18,ax+2,ay-12,ax,ay-7);
 }
}

/** Independent selection art, composed inside the narrow mobile crop. */
final class ArtificerPortrait {
 static BufferedImage render(){
  BufferedImage im=new BufferedImage(800,450,BufferedImage.TYPE_INT_RGB);
  Graphics2D g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  PortraitStageArt.draw(g,0x967555);
  g.translate(310,27);
  g.setColor(new Color(9,10,12,100));g.fillOval(7,347,163,27);
  // Long coat, articulated boots and leather apron.
  plate(g,0x554240,0x27242b,34,102,65,84,110,88,139,112,150,275,139,335,104,311,86,280,52,327,27,340,36,241);
  plate(g,0x776b59,0x35312d,53,229,83,225,85,284,72,329,75,351,52,357,39,350,49,323,50,279);
  plate(g,0x716457,0x332c2c,96,226,125,231,124,286,136,331,145,346,133,355,111,351,109,327,99,286);
  plate(g,0x7d8a8b,0x28353c,48,314,72,310,73,333,78,349,69,355,40,354,39,347,49,339);
  plate(g,0x819091,0x2d3940,112,312,134,316,137,337,149,348,143,356,113,354,107,345,112,332);
  plate(g,0x6a5650,0x33282a,61,169,117,166,124,232,115,288,93,307,58,286,53,234);
  plate(g,0x997655,0x4c3730,67,178,109,176,112,218,101,271,91,288,69,272,60,224);
  line(g,0xb7956f,1.4f,68,186,63,224,72,270,91,285,100,266,108,218,106,183);
  for(int i=0;i<5;i++)line(g,0x5d4838,1,69+i*6,205,70+i*6,253);
  // Torso, overlapping plates and chest harness.
  plate(g,0x8a9b9b,0x333e47,46,99,67,85,110,86,132,103,127,148,114,172,89,181,64,172,48,148);
  plate(g,0x76888b,0x40525a,53,105,73,95,88,107,83,133,66,143,51,134);
  plate(g,0xa1adab,0x35434a,91,108,106,96,124,105,126,133,110,145,94,134);
  plate(g,0x6c8081,0x2c363d,67,147,89,139,112,148,113,164,89,175,65,165);
  line(g,0xb3b6a6,1.5f,52,109,72,99,83,108);line(g,0xc0c4ba,1.6f,95,108,107,99,121,108);
  plate(g,0x94714b,0x553b2b,58,99,69,95,114,161,110,172,100,170);
  plate(g,0xb08a58,0x4f3f32,56,173,118,173,121,186,55,187);
  plate(g,0xcbb080,0x695335,81,170,98,170,101,185,80,188);plate(g,0x30333a,0x25282c,85,174,94,174,96,181,85,183);
  // Left pauldron and raised gauntlet holding a forged hammer.
  plate(g,0x859799,0x333d46,32,104,45,91,65,95,67,115,51,135,32,132,23,120);
  plate(g,0x63544a,0x342d2f,30,133,49,130,48,158,35,180,21,169,20,151);
  plate(g,0x879a9b,0x31444c,20,153,37,156,35,176,26,184,15,178,12,166);
  line(g,0xb6bbb2,2,28,107,46,99,59,103);line(g,0xb4bbb0,1.2f,19,159,31,162,28,174);
  plate(g,0x7c5e40,0x453526,14,169,20,166,28,235,23,240);
  plate(g,0x9fadb0,0x3c474e,5,143,9,130,37,126,43,136,41,151,12,157);
  plate(g,0xc7b68a,0x7a6648,8,133,15,130,39,129,42,136,15,141,7,141);
  line(g,0xd1d4c6,1.2f,12,144,36,140);line(g,0x2b3136,1.5f,17,143,18,151);
  // Right shoulder and equipment satchel.
  plate(g,0x9daaaa,0x3f4a50,117,97,135,92,151,107,154,124,141,136,124,128);
  plate(g,0x716154,0x363032,137,132,153,129,159,161,151,180,138,178,139,156);
  plate(g,0x9aabab,0x384950,139,156,157,154,163,166,157,183,146,187,136,178);
  plate(g,0x886548,0x3b302b,127,181,148,180,157,190,154,220,139,230,121,219,121,196);
  plate(g,0xaa8459,0x5a4130,122,186,146,183,153,192,146,202,123,199);
  line(g,0xbda577,1.3f,129,203,127,216,139,224,150,217);
  // Hood, respirator, distinct copper-and-glass lenses.
  plate(g,0x584b42,0x2f2c30,56,80,51,55,59,34,75,19,103,19,121,34,128,56,121,80,112,94,68,94);
  plate(g,0x967555,0x504139,58,54,65,37,79,27,99,27,113,38,120,56,113,71,63,71);
  plate(g,0xa08c74,0x635343,65,46,80,34,99,33,111,47,114,57,65,58);
  plate(g,0x3c4b50,0x252930,61,59,72,53,107,53,118,61,114,75,103,91,77,91,64,76);
  plate(g,0x939fa1,0x40545b,68,71,81,66,99,66,110,72,108,85,96,92,81,91,70,83);
  plate(g,0xb59769,0x574836,62,54,82,52,87,59,83,67,64,67,59,61);
  plate(g,0xb59769,0x574836,95,52,115,54,120,61,115,67,96,67,91,60);
  plate(g,0x95c1bd,0x35565e,65,56,79,55,83,59,79,64,66,64,63,60);
  plate(g,0x95c1bd,0x35565e,99,55,113,56,116,60,113,64,99,64,96,59);
  line(g,0xcee0d4,1,67,57,78,57);line(g,0xcee0d4,1,101,57,112,57);
  plate(g,0x9faba6,0x40535a,85,67,94,67,99,78,95,87,85,87,80,79);
  for(int i=0;i<3;i++){line(g,0x293941,1.5f,84,75+i*3,96,75+i*3);}
  line(g,0xa4a8a0,1.5f,72,76,73,84,80,88);line(g,0xa4a8a0,1.5f,107,75,105,84,98,88);
  // Rivets and engraved lines are native resolution rather than enlarged pixels.
  for(int[] p:new int[][]{{40,107},{55,112},{132,104},{143,115},{64,152},{114,152},{62,181},{113,181},{130,190},{145,190},{70,34},{108,34},{74,83},{104,83},{47,342},{133,343}}){g.setColor(new Color(0x282b2e));g.fillOval(p[0]-2,p[1]-2,5,5);g.setColor(new Color(0xb7b29d));g.fillOval(p[0]-1,p[1]-1,2,2);}
  g.dispose();return im;
 }
 private static void plate(Graphics2D g,int top,int bottom,int... p){
  Path2D q=new Path2D.Double();q.moveTo(p[0],p[1]);int lo=p[1],hi=p[1];for(int i=2;i<p.length;i+=2){q.lineTo(p[i],p[i+1]);lo=Math.min(lo,p[i+1]);hi=Math.max(hi,p[i+1]);}q.closePath();
  g.setPaint(new GradientPaint(0,lo,new Color(top),0,Math.max(lo+1,hi),new Color(bottom)));g.fill(q);g.setColor(new Color(0x1b2026));g.setStroke(new BasicStroke(1.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(q);
 }
 private static void line(Graphics2D g,int c,float w,int... p){Path2D q=new Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);g.setColor(new Color(c));g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(q);}
}

/** Refine old shoreline silhouettes and sewer props without moving atlas addresses. */
final class EnvironmentDetailArt {
 static void install(String path,BufferedImage out){
  if(!path.startsWith("environment/tiles_")||!path.endsWith(".png")||out.getWidth()!=1024||out.getHeight()!=1024)throw new IllegalArgumentException(path);
  for(int tile=32;tile<=47;tile++)shore(out,tile);
  if(path.equals("environment/tiles_sewers.png"))for(int tile:new int[]{4,10,65,121,233,49,53,84,85,86,87,100,101,102,103})prop(out,tile);
 }
 private static int clamp(int x){return Math.max(0,Math.min(255,x));}
 private static int blend(int a,int b,int w){return (a*(100-w)+b*w)/100;}
 private static int sample(int c,int shift){return c>>shift&255;}
 private static int rgb(int color,int amount){return clamp(sample(color,16)+amount)<<16|clamp(sample(color,8)+amount)<<8|clamp(sample(color,0)+amount);}
 private static int mixed(int old,int target,int weight){return old&0xff000000|blend(sample(old,16),sample(target,16),weight)<<16|blend(sample(old,8),sample(target,8),weight)<<8|blend(sample(old,0),sample(target,0),weight);}
 private static int noise(int x,int y,int t){int v=(x*374761393+y*668265263+t*1274126177);v=(v^(v>>>13))*1274126177;return (v^(v>>>16))&255;}
 private static void shore(BufferedImage out,int tile){
  int x0=tile%16*64,y0=tile/16*64;int[] p=out.getRGB(x0,y0,64,64,null,0,64);
  for(int y=4;y<60;y++)for(int x=4;x<60;x++){
   double sx=(x+.5)/4-.5,sy=(y+.5)/4-.5;int ix=(int)Math.floor(sx),iy=(int)Math.floor(sy);double fx=sx-ix,fy=sy-iy;
   int[] cs={p[(iy*4+2)*64+ix*4+2],p[(iy*4+2)*64+(ix+1)*4+2],p[((iy+1)*4+2)*64+ix*4+2],p[((iy+1)*4+2)*64+(ix+1)*4+2]};double[] ws={(1-fx)*(1-fy),fx*(1-fy),(1-fx)*fy,fx*fy};
   int min=255,max=0;double a=0,r=0,g=0,b=0;for(int i=0;i<4;i++){int alpha=cs[i]>>>24;min=Math.min(min,alpha);max=Math.max(max,alpha);double w=ws[i]*alpha;a+=w;r+=w*sample(cs[i],16);g+=w*sample(cs[i],8);b+=w*sample(cs[i],0);}
   if(min==max||a<=0)continue; // do not soften opaque stone or alter pure water
   int old=p[y*64+x];int weight=Math.min(100,(Math.min(Math.min(x,63-x),Math.min(y,63-y))-3)*25);
   int alpha=blend(old>>>24,(int)Math.round(a),weight);
   int col=rgb(clamp((int)Math.round(r/a))<<16|clamp((int)Math.round(g/a))<<8|clamp((int)Math.round(b/a)),a>110&&a<245?3:0);
   out.setRGB(x0+x,y0+y,alpha==0?0:alpha<<24|col);
  }
 }
 private static void prop(BufferedImage out,int tile){
  int x0=tile%16*64,y0=tile/16*64;int[] p=out.getRGB(x0,y0,64,64,null,0,64);
  boolean floor=tile==4||tile==10,barricade=tile==65||tile==121||tile==233;
  for(int y=2;y<62;y++)for(int x=2;x<62;x++){
   int old=p[y*64+x];if((old>>>24)==0)continue;int r=sample(old,16),g=sample(old,8),b=sample(old,0),l=(r*54+g*183+b*19)/256;
   int n=noise(x/2,y/2,tile)%7-3,col=old,weight=Math.min(100,(Math.min(Math.min(x,63-x),Math.min(y,63-y))-1)*25);
   if(floor){
    int row=y/16,u=Math.floorMod(x+(row%2)*32+(tile==10?16:0),64),v=y%16;
    int grain=Math.floorMod(y+((x-32)*(x-32))/160,7);int relief=v==0?-24:v==1?12:v==15?-13:u<2?-15:grain==1?-6:grain==2?4:0;
    col=rgb(0x65533b,relief+n+(row%3-1)*3);weight=weight*82/100;
   }else if(barricade){
    boolean wood=r>g+3&&g>b+3&&l>28;
    if(wood){int stave=Math.floorMod(x+(y-32)*(y-32)/150,9);int cylinder=(24-Math.abs(x-30))/3;
     col=rgb(0x967046,n+cylinder+(stave==0?-22:stave==1?12:0)+(l-110)/3);weight=weight*85/100;
    }else if(l>12&&l<110){int rim=(y%17==0?16:y%17==1?8:0);col=rgb(0x41494b,rim+n+(l-65)/3);weight=weight*58/100;}
    else continue;
   }else{
    // Sewage openings: retain the position of the existing aperture and wall joins,
    // but give the stone ring its own fine concentric bevel and masonry texture.
    if(l<35){col=rgb(0x182528,n+(l-16)/2);weight=weight*60/100;}
    else if(l>104&&Math.abs(r-g)<26&&Math.abs(g-b)<26){int dx=x-32,dy=y-31;int ring=(int)Math.sqrt(dx*dx+dy*dy);col=rgb(0x88978d,n+(ring%7==0?10:ring%7==1?-5:0)+(l-145)/2+(dy<0?6:-4));weight=weight*75/100;}
    else{col=rgb(0x52665d,n+(l-80)/2);weight=weight*34/100;}
   }
   out.setRGB(x0+x,y0+y,mixed(old,col,weight));
  }
 }
}

/** Original sewer barrels; the same drawing supplies flat, raised and overhang tiles. */
final class SewerPropsArt {
 static void install(BufferedImage atlas){
  if(atlas.getWidth()!=1024||atlas.getHeight()!=1024)throw new IllegalArgumentException("sewer atlas size");
  for(int v=0;v<2;v++){
   BufferedImage sprite=barrel(v==1),ground=atlas.getSubimage((v==0?0:4)*64,0,64,64);
   for(int layer=0;layer<3;layer++){
    BufferedImage tile=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);
    Graphics2D g=tile.createGraphics();
    if(layer!=2)g.drawImage(ground,0,0,null);
    if(layer==0)g.drawImage(sprite,0,0,null);
    else if(layer==1)g.drawImage(sprite,0,-16,null);
    else {g.setClip(0,48,64,16);g.drawImage(sprite,0,48,null);}
    g.dispose();int slot=(layer==0?74:layer==1?130:242)+v;
    atlas.setRGB(slot%16*64,slot/16*64,64,64,tile.getRGB(0,0,64,64,null,0,64),0,64);
   }
  }
 }
 static BufferedImage barrel(boolean damp){
  BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);
  Graphics2D g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setColor(new Color(10,14,16,92));g.fill(new Ellipse2D.Double(10,50,45,11));
  Path2D body=new Path2D.Double();body.moveTo(15,13);body.curveTo(10,23,9,38,15,51);body.curveTo(22,61,44,61,51,51);body.curveTo(57,38,55,23,50,13);body.closePath();
  g.setPaint(new GradientPaint(11,28,new Color(damp?0x695d48:0x967b58),52,34,new Color(0x392d27)));g.fill(body);
  Shape old=g.getClip();g.clip(body);
  for(int i=0;i<8;i++){
   double x=12+i*6;Path2D seam=new Path2D.Double();seam.moveTo(x,12);seam.curveTo(x+(x-33)*.18,26,x+(x-33)*.18,42,x,58);
   g.setStroke(new BasicStroke(1.35f));g.setColor(new Color(0x382a23));g.draw(seam);
   g.translate(1.5,0);g.setStroke(new BasicStroke(.9f));g.setColor(new Color(0xb28b56));g.draw(seam);g.translate(-1.5,0);
   for(int j=0;j<3;j++){g.setColor(new Color(209,171,103,43));g.setStroke(new BasicStroke(.65f));g.drawLine((int)x+3,19+j*11,(int)x+2,25+j*11);}
  }
  // Weathered wood: short splits follow the curved staves, with a damp lower band.
  for(int x=18;x<50;x+=8){g.setColor(new Color(0x493d32));g.setStroke(new BasicStroke(.9f));g.drawLine(x,28,x-1,33);g.setColor(new Color(0x9d8b63));g.drawLine(x+1,29,x,32);}
  if(damp){g.setColor(new Color(47,73,60,55));g.fillRect(10,45,46,15);}
  g.setClip(old);g.setColor(new Color(0x262625));g.setStroke(new BasicStroke(1.5f));g.draw(body);
  // Three curved iron hoops, with narrow cold-metal highlights and rivets.
  for(int y:new int[]{21,37,50}){
   Path2D band=new Path2D.Double();band.moveTo(13,y-3);band.quadTo(33,y+5,53,y-3);band.lineTo(53,y+2);band.quadTo(33,y+11,13,y+2);band.closePath();
   old=g.getClip();g.clip(body);g.setPaint(new GradientPaint(13,y,new Color(0x7f8882),53,y+5,new Color(0x343b3c)));g.fill(band);g.setColor(new Color(0x252d30));g.setStroke(new BasicStroke(1));g.draw(band);
   Path2D highlight=new Path2D.Double();highlight.moveTo(14,y-2);highlight.quadTo(32,y+6,52,y-2);g.setColor(new Color(0xa6a99a));g.setStroke(new BasicStroke(.7f));g.draw(highlight);
   for(int x:new int[]{19,33,47}){int dy=(int)Math.round(4*(1-Math.pow((x-33)/20.0,2)));g.setColor(new Color(0x282e2e));g.fillOval(x-1,y+dy,3,3);g.setColor(new Color(0xbcb8a4));g.fillOval(x-1,y+dy,1,1);}
   g.setClip(old);
  }
  // Elliptical lid and inset staves, with a forged central bung.
  Ellipse2D rim=new Ellipse2D.Double(13,5,39,20);g.setColor(new Color(0x303a39));g.fill(rim);g.setColor(new Color(0x181d20));g.setStroke(new BasicStroke(1.4f));g.draw(rim);
  Ellipse2D lid=new Ellipse2D.Double(17,8,31,13);g.setPaint(new GradientPaint(20,7,new Color(damp?0x9a8056:0xbba071),43,23,new Color(0x705238)));g.fill(lid);
  old=g.getClip();g.clip(lid);g.setStroke(new BasicStroke(.85f));for(int x=20;x<49;x+=6){g.setColor(new Color(0x674c35));g.drawLine(x,7,x-2,24);g.setColor(new Color(0xc5a576));g.drawLine(x+1,7,x-1,24);}g.setClip(old);
  g.setColor(new Color(0x9d9f90));g.setStroke(new BasicStroke(1));g.drawArc(14,6,37,18,20,145);g.setColor(new Color(0x443a2d));g.fillOval(33,12,5,4);g.setColor(new Color(0xb29b6a));g.drawArc(33,12,4,3,20,180);
  g.dispose();return im;
 }
}

/** Original regional barricades; one drawing supplies all three native layers. */
final class BarricadeArt {
 private static final String[] NAMES={"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"};
 private static final int[][] PALETTES=AbyssMaterialPalette.DOOR;
 private static int region(String path){for(int i=0;i<NAMES.length;i++)if(path.equals("environment/tiles_"+NAMES[i]+".png"))return i;throw new IllegalArgumentException(path);}
 static void install(String path,BufferedImage atlas){
  if(atlas.getWidth()!=1024||atlas.getHeight()!=1024)throw new IllegalArgumentException("terrain size");
  BufferedImage sprite=draw(path),ground=atlas.getSubimage(0,0,64,64);
  for(int layer=0;layer<3;layer++){
   BufferedImage tile=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);
   if(layer<2){Graphics2D g=tile.createGraphics();g.drawImage(ground,0,0,null);g.drawImage(sprite,0,layer==0?0:-16,null);g.dispose();}
   else tile.setRGB(0,48,64,16,sprite.getRGB(0,0,64,16,null,0,64),0,64);
   int slot=layer==0?65:layer==1?121:233;
   atlas.setRGB(slot%16*64,slot/16*64,64,64,tile.getRGB(0,0,64,64,null,0,64),0,64);
  }
 }
 static BufferedImage draw(String path){
  int r=region(path);int[] p=PALETTES[r];BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setColor(new Color(12,14,16,92));g.fillOval(3,49,58,12);
  for(int i=0;i<6;i++){
   int x=4+i*9,top=5+Math.floorMod(i*7+r*3,9),bottom=54-Math.floorMod(i*3+r,5);
   Path2D plank=shape(x,top+5,x+4,top,x+9,top+3,x+10,bottom-3,x+5,bottom,x,bottom-2);
   g.setPaint(new GradientPaint(x,top,new Color(p[0]),x+10,bottom,new Color(p[1])));g.fill(plank);g.setColor(new Color(0x282728));g.setStroke(new BasicStroke(1.2f));g.draw(plank);
   g.setColor(new Color(p[1]));g.setStroke(new BasicStroke(.8f));g.drawLine(x+3,top+8,x+4,bottom-8);g.drawLine(x+7,top+11,x+6,bottom-5);
   g.setColor(new Color(p[0]));g.drawLine(x+1,top+7,x+1,bottom-5);
   // Split grain and chipped ends stay inside the plank; no extra opacity.
   Shape clip=g.getClip();g.clip(plank);g.setColor(new Color(AbyssSceneFinish.tone(p[1],-6)));g.drawLine(x+6,top+4,x+4,top+12);g.drawLine(x+4,bottom-12,x+7,bottom-7);g.setColor(new Color(AbyssSceneFinish.tone(p[0],13)));g.drawLine(x+2,top+10,x+3,top+20);g.setClip(clip);
  }
  brace(g,p,4,22,58,18,59,25,5,30);brace(g,p,5,43,59,39,58,46,6,51);
  if(r==1||r==3)brace(g,p,10,49,47,15,53,19,17,53);
  else brace(g,p,8,15,55,45,51,51,4,21);
  for(int x:new int[]{11,31,51})for(int y:new int[]{25,45}){g.setColor(new Color(0x25282b));g.fillOval(x-2,y-2,4,4);g.setColor(new Color(p[2]));g.fillOval(x-1,y-2,2,2);}
  g.dispose();return im;
 }
 private static Path2D shape(int... v){Path2D p=new Path2D.Double();p.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)p.lineTo(v[i],v[i+1]);p.closePath();return p;}
 private static void brace(Graphics2D g,int[] p,int... v){Path2D q=shape(v);g.setPaint(new GradientPaint(v[0],v[1],new Color(p[0]),v[0]+5,v[1]+13,new Color(p[1])));g.fill(q);g.setColor(new Color(0x29282a));g.setStroke(new BasicStroke(1.2f));g.draw(q);g.setColor(new Color(p[2]));g.setStroke(new BasicStroke(.65f));g.drawLine(v[0]+1,v[1]+1,v[2]-1,v[3]+1);}
}

/** Regional alchemy vessels, drawn independently of upstream pixels. */
final class AlchemyPotArt {
 private static final String[] NAMES={"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"};
 private static final int[][] PALETTES={{0x849790,0x344542,0x8db5a8},{0xa39b91,0x46403f,0x9cadbd},{0x8fa6ae,0x303d48,0x93afc5},{0xb4a58c,0x54463a,0xa0bac7},{0xa28b86,0x412f39,0xc0a1a1},{0x9db6bf,0x34434c,0x98c9d4},{0xaaa79a,0x514536,0xa3b4bd}};
 private static int region(String path){for(int i=0;i<NAMES.length;i++)if(path.equals("environment/tiles_"+NAMES[i]+".png"))return i;throw new IllegalArgumentException(path);}
 static void install(String path,BufferedImage atlas){
  if(atlas.getWidth()!=1024||atlas.getHeight()!=1024)throw new IllegalArgumentException("terrain size");
  BufferedImage sprite=draw(path),ground=atlas.getSubimage(0,0,64,64);
  for(int layer=0;layer<3;layer++){
   BufferedImage tile=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);
   if(layer<2){Graphics2D g=tile.createGraphics();g.drawImage(ground,0,0,null);g.drawImage(sprite,0,layer==0?0:-16,null);g.dispose();}
   else tile.setRGB(0,48,64,16,sprite.getRGB(0,0,64,16,null,0,64),0,64);
   int slot=layer==0?64:layer==1?120:232;
   atlas.setRGB(slot%16*64,slot/16*64,64,64,tile.getRGB(0,0,64,64,null,0,64),0,64);
  }
 }
 static BufferedImage draw(String path){
  int r=region(path);int[] p=PALETTES[r];BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setColor(new Color(10,14,16,85));g.fillOval(9,49,46,12);
  // Feet and handles are integral to the vessel, not floating decorations.
  for(int x:new int[]{17,42}){g.setColor(new Color(0x282e31));g.fillRoundRect(x,47,7,10,3,3);g.setColor(new Color(p[0]));g.drawLine(x+2,49,x+2,54);}
  g.setStroke(new BasicStroke(3.2f));g.setColor(new Color(0x2a3033));g.drawOval(5,27,15,12);g.drawOval(44,27,15,12);
  g.setStroke(new BasicStroke(1.3f));g.setColor(new Color(p[0]));g.drawArc(5,27,15,12,30,180);g.drawArc(44,27,15,12,30,180);
  Path2D body=new Path2D.Double();body.moveTo(12,26);body.curveTo(7,38,12,49,22,54);body.quadTo(32,59,42,54);body.curveTo(52,49,57,38,52,26);body.closePath();
  g.setPaint(new GradientPaint(12,30,new Color(p[0]),51,48,new Color(p[1])));g.fill(body);g.setColor(new Color(0x24272b));g.setStroke(new BasicStroke(1.4f));g.draw(body);
  g.setColor(new Color(p[0]));g.setStroke(new BasicStroke(1.2f));g.drawArc(14,32,35,18,195,145);
  g.setColor(new Color(p[1]));g.drawArc(16,35,32,18,190,155);
  for(int x:new int[]{19,27,37,45}){g.setColor(new Color(0x343638));g.fillOval(x-1,39,3,3);g.setColor(new Color(p[0]));g.fillOval(x-1,39,1,1);}
  // Forged rim seam and small stamped bronze studs, below the liquid surface.
  Shape clip=g.getClip();g.clip(body);g.setColor(new Color(0xa98c60));g.setStroke(new BasicStroke(.9f));g.drawArc(15,35,34,14,205,125);for(int x:new int[]{21,32,43}){g.setColor(new Color(0x29333a));g.fillRect(x-1,44,3,3);g.setColor(new Color(0xa98c60));g.fillRect(x,44,1,1);}g.setClip(clip);
  // Recessed liquid surface retains a readable opening at native tile scale.
  g.setColor(new Color(0x252b30));g.fill(new Ellipse2D.Double(10,16,44,23));
  g.setPaint(new GradientPaint(15,17,new Color(p[0]),49,37,new Color(p[1])));g.fill(new Ellipse2D.Double(12,17,40,20));
  g.setColor(new Color(0x29343a));g.fill(new Ellipse2D.Double(16,20,32,14));
  g.setPaint(new GradientPaint(20,23,new Color(p[2]),44,32,new Color(p[1])));g.fill(new Ellipse2D.Double(18,23,28,10));
  g.setColor(new Color(p[2]));g.setStroke(new BasicStroke(.9f));g.drawArc(20,24,23,7,15,150);g.drawArc(23,26,17,5,205,125);
  g.setColor(new Color(0xc0c0ad));g.setStroke(new BasicStroke(1.1f));g.drawArc(12,17,40,20,28,145);
  g.setColor(new Color(p[1]));g.drawArc(12,17,40,20,190,160);
  g.dispose();return im;
 }
}

/** Original drain mouths, aligned to the native flat and raised sewer wall variants. */
final class SewerDrainArt {
 static void install(BufferedImage atlas){
  if(atlas.getWidth()!=1024||atlas.getHeight()!=1024)throw new IllegalArgumentException("sewer atlas size");
  for(int t:new int[]{49,53,84,85,86,87,100,101,102,103}){
   int x0=t%16*64,y0=t/16*64,plain=t<64?t-1:t-4;
   BufferedImage ring=draw(t<64),wall=atlas.getSubimage(plain%16*64,plain/16*64,64,64);
   for(int y=4;y<60;y++)for(int x=4;x<60;x++){
    int old=atlas.getRGB(x0+x,y0+y);if((old>>>24)!=255)continue;
    int cy=t<64?34:42;
    double patch=Math.max(Math.abs(x-32)/23.0,Math.abs(y-cy)/25.0);
    int weight=(int)Math.round(255*Math.max(0,Math.min(1,(1-patch)*4)));
    int stone=wall.getRGB(x,y),base=(stone>>>24)==255?blend(old,stone,weight):old;
    int art=ring.getRGB(x,y);
    int seam=Math.min(255,Math.min(Math.min(x-3,60-x),Math.min(y-3,60-y))*64);
    int a=(art>>>24)*seam/255;
    atlas.setRGB(x0+x,y0+y,blend(old,blend(base,art,a),seam));
   }
  }
 }
 private static int blend(int a,int b,int w){int rgb=0xff000000;for(int s:new int[]{16,8,0})rgb|=(((a>>>s&255)*(255-w)+(b>>>s&255)*w+127)/255)<<s;return rgb;}
 static BufferedImage draw(boolean flat){
  BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  int cy=flat?34:42,ry=flat?20:17;
  g.setColor(new Color(28,38,36,125));g.fill(new Ellipse2D.Double(10,cy-ry+3,44,2*ry));
  g.setPaint(new GradientPaint(14,cy-ry,new Color(0x879a8d),48,cy+ry,new Color(0x344542)));g.fill(new Ellipse2D.Double(13,cy-ry,38,2*ry));
  g.setStroke(new BasicStroke(1.2f));g.setColor(new Color(0x394741));g.draw(new Ellipse2D.Double(13,cy-ry,38,2*ry));
  g.setPaint(new GradientPaint(19,cy-ry,new Color(0x5d7067),44,cy+ry,new Color(0x9ca99c)));g.fill(new Ellipse2D.Double(18,cy-ry+5,28,2*ry-10));
  g.setPaint(new GradientPaint(27,cy-10,new Color(0x111a1b),34,cy+10,new Color(0x233d37)));g.fill(new Ellipse2D.Double(21,cy-ry+8,22,2*ry-16));
  g.setColor(new Color(0x25322f));g.setStroke(new BasicStroke(1));g.draw(new Ellipse2D.Double(21,cy-ry+8,22,2*ry-16));
  g.setColor(new Color(0xaebcaf));g.setStroke(new BasicStroke(1.1f));g.drawArc(15,cy-ry+2,34,2*ry-4,38,130);
  g.setColor(new Color(0x596e65));g.drawArc(20,cy-ry+7,24,2*ry-14,195,145);
  // Segmented stone collar, recessed bore and subtle damp deposits at its lower lip.
  for(int i=0;i<8;i++){double a=i*Math.PI/4;int x=(int)Math.round(32+16*Math.cos(a)),y=(int)Math.round(cy+(ry-3)*Math.sin(a));int x2=(int)Math.round(32+19*Math.cos(a)),y2=(int)Math.round(cy+ry*Math.sin(a));g.setColor(new Color(0x526159));g.setStroke(new BasicStroke(.9f));g.drawLine(x,y,x2,y2);}
  g.setColor(new Color(0x789688));g.setStroke(new BasicStroke(1));g.drawArc(22,cy-ry+9,20,2*ry-18,225,95);
  g.dispose();return im;
 }
}

/** Original front door leaves, with the same design split between native layers. */
final class DoorFrontArt {
 private static final String[] NAMES={"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"};
 private static final int[][] P=AbyssMaterialPalette.DOOR;
 private static int region(String path){for(int i=0;i<NAMES.length;i++)if(path.equals("environment/tiles_"+NAMES[i]+".png"))return i;throw new IllegalArgumentException(path);}
 static void install(String path,BufferedImage atlas){
  if(atlas.getWidth()!=1024||atlas.getHeight()!=1024)throw new IllegalArgumentException("terrain size");
  for(int state=0;state<2;state++){
   BufferedImage leaf=draw(path,state==1);
   for(int y=8;y<60;y++)for(int x=14;x<50;x++){
    int c=leaf.getRGB(x,y);
    put(atlas,56+2*state,x,y,c);
    if(y>=16)put(atlas,112+2*state,x,y-16,c);
    else if(state==0)put(atlas,224,x,y+48,c);
   }
  }
 }
 private static void put(BufferedImage b,int t,int x,int y,int c){int ax=t%16*64+x,ay=t/16*64+y,old=b.getRGB(ax,ay);if((old>>>24)!=0)b.setRGB(ax,ay,(old&0xff000000)|(c&0xffffff));}
 static BufferedImage draw(String path,boolean locked){
  int r=region(path);int[] p=P[r];BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setClip(14,8,36,52);g.setColor(new Color(0x25282a));g.fillRect(14,8,36,52);
  g.setPaint(new GradientPaint(16,10,new Color(p[2]),48,60,new Color(0x343b3c)));g.fillRect(15,9,34,50);
  g.setColor(new Color(0x272b2c));g.fillRect(18,13,28,43);
  for(int i=0;i<4;i++){
   int x=19+i*7;g.setPaint(new GradientPaint(x,13,new Color(p[0]),x+7,53,new Color(p[1])));g.fillRect(x,14,6,41);
   g.setColor(new Color(p[1]));g.setStroke(new BasicStroke(.7f));g.drawLine(x+2,17,x+3,33);g.drawLine(x+4,35,x+2,53);
   g.setColor(new Color(AbyssMaterialPalette.mix(p[0],p[2],1,3)));g.drawLine(x+1,17,x+1,32);g.drawLine(x+1,49,x+2,53);
   g.setColor(new Color(p[0]));g.drawLine(x,15,x,54);
  }
  for(int y:new int[]{21,43}){
   g.setColor(new Color(0x242a2c));g.fillRect(18,y,28,6);
   g.setPaint(new GradientPaint(18,y,new Color(p[2]),46,y+6,new Color(0x42494a)));g.fillRect(19,y+1,26,4);
   for(int x:new int[]{21,42}){g.setColor(new Color(0x262b2c));g.fillOval(x-1,y+1,3,3);g.setColor(new Color(p[2]));g.fillRect(x,y+1,1,1);}
  }
  g.setColor(new Color(p[2]));g.setStroke(new BasicStroke(.85f));g.drawLine(16,10,47,10);g.drawLine(16,10,16,56);
  g.setColor(new Color(0x292c2d));g.drawLine(47,11,47,57);g.drawLine(16,58,47,58);
  if(locked){
   g.setColor(new Color(0x222629));g.fillRoundRect(26,31,13,12,3,3);g.setStroke(new BasicStroke(2.4f));g.drawArc(28,26,9,10,0,180);
   g.setColor(new Color(0xc5ac77));g.setStroke(new BasicStroke(1.5f));g.drawArc(29,27,7,9,0,180);
   g.setPaint(new GradientPaint(27,32,new Color(0xd0b583),38,42,new Color(0x735b3c)));g.fillRoundRect(27,32,11,10,2,2);
   g.setColor(new Color(0x292b2e));g.fillOval(31,34,3,3);g.fillRect(32,36,1,3);
  }else{g.setColor(new Color(0x242a2c));g.fillRoundRect(40,31,5,10,2,2);g.setColor(new Color(p[2]));g.setStroke(new BasicStroke(1.2f));g.drawOval(40,33,4,5);}
  g.dispose();return im;
 }
}

/** Authored 48px props, three silhouettes and two completion states. */
final class EncounterShrineArt {
 static BufferedImage render(){
  BufferedImage atlas=new BufferedImage(144,96,BufferedImage.TYPE_INT_ARGB);
  Graphics2D g=atlas.createGraphics();
  for(int state=0;state<2;state++)for(int kind=0;kind<3;kind++){
   Graphics2D q=(Graphics2D)g.create(kind*48,state*48,48,48);
   q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
   paint(q,kind,state==1);q.dispose();
  }
  g.dispose();return atlas;
 }
 private static Color c(int rgb){return new Color(rgb);}
 private static void poly(Graphics2D g,int a,int b,int... xy){
  Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.closePath();
  g.setPaint(new GradientPaint(6,5,c(a),41,43,c(b)));g.fill(p);g.setColor(c(0x20232b));g.setStroke(new BasicStroke(1.1f));g.draw(p);
 }
 private static void line(Graphics2D g,int col,float size,int... xy){g.setColor(c(col));g.setStroke(new BasicStroke(size,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);g.draw(p);}
 private static void paint(Graphics2D g,int kind,boolean done){
  int light=done?0x777a76:kind==0?0x9bb7c8:kind==1?0xc99e55:0xd19ba2;
  g.setColor(new Color(10,12,17,90));g.fillOval(4,38,40,7);
  poly(g,0x72838a,0x34434b,7,36,13,31,36,31,42,36,41,41,7,41);
  line(g,0xa98c60,1,9,36,39,36);line(g,0x262831,1,11,39,37,39);
  for(int x:new int[]{12,35}){g.setColor(c(0x242b31));g.fillRect(x,36,3,3);g.setColor(c(0xc4baa1));g.fillRect(x,36,1,1);}
  if(kind==0){
   // Split stone lectern, open engraved tablet.
   poly(g,0x747c84,0x343b49,15,12,24,5,33,12,34,32,28,36,19,36,14,30);
   poly(g,0x647986,0x293f4c,11,12,23,16,24,31,10,26);
   poly(g,0x8c9ca3,0x384d58,24,16,37,11,38,26,24,31);
   line(g,light,1.4f,15,17,20,19,16,23,21,25);line(g,light,1.4f,29,18,33,17,29,23,34,23);
   line(g,0xc0bda8,.8f,24,16,24,30);
  }else if(kind==1){
   // Low forged mechanism, cogwheel and lock plate.
   poly(g,0x847968,0x38343a,10,25,15,18,33,18,38,25,35,34,13,34);
   g.setColor(c(0x303139));g.fillOval(13,10,22,22);
   for(int i=0;i<8;i++){double a=i*Math.PI/4;int x=(int)Math.round(24+10*Math.cos(a)),y=(int)Math.round(21+10*Math.sin(a));g.setColor(c(0x887b64));g.fillRect(x-2,y-2,4,4);}
   g.setPaint(new GradientPaint(14,11,c(0xad9980),34,31,c(0x4c4946)));g.fillOval(14,11,20,20);
   g.setColor(c(0x30333a));g.fillOval(18,15,12,12);g.setColor(c(light));g.fillOval(21,18,6,6);
   line(g,0xc1ac82,1,11,28,15,33,33,33,37,28);
  }else{
   // Hooded pact effigy and sealed offering bowl.
   poly(g,0x68616d,0x312c39,24,4,34,15,37,31,30,36,18,36,11,31,14,15);
   poly(g,0x37313d,0x171b26,24,9,29,15,28,22,24,25,20,22,19,15);
   line(g,light,1.6f,20,17,22,17);line(g,light,1.6f,26,17,28,17);
   poly(g,0x9b8582,0x51424a,12,27,24,24,36,27,31,33,17,33);
   line(g,light,1.1f,19,28,24,30,29,28);line(g,0x817585,1,15,18,13,27);line(g,0x817585,1,33,18,35,27);
  }
  if(done){line(g,0xada99a,1.5f,20,37,23,40,29,34);}
 }
}

/** Six distinct engraved stone markers with dormant and activated appearances. */
final class PhysicalRuneArt {
 private static final int[][][] GLYPHS={
  {{24,10,16,24,24,21,30,29,33,23,24,10}},
  {{30,11,21,13,16,20,17,26,23,30,31,27,25,25,22,20,24,15,30,11}},
  {{17,12,17,30},{31,12,31,30},{17,17,31,17},{17,25,31,25}},
  {{24,10,16,23,19,29,24,31,29,29,32,23,24,10},{24,19,24,26}},
  {{15,15,24,10,33,15,29,27,24,31,19,27,15,15},{16,15,32,15},{24,15,24,29}},
  {{24,10,27,18,35,20,28,25,29,32,24,27,19,32,20,25,13,20,21,18,24,10}}
 };
 static BufferedImage render(){BufferedImage atlas=new BufferedImage(288,96,BufferedImage.TYPE_INT_ARGB);Graphics2D g=atlas.createGraphics();
  for(int state=0;state<2;state++)for(int kind=0;kind<6;kind++){Graphics2D q=(Graphics2D)g.create(kind*48,state*48,48,48);q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);paint(q,kind,state==1);q.dispose();}g.dispose();return atlas;
 }
 private static void paint(Graphics2D g,int kind,boolean active){
  g.setColor(new Color(10,12,16,95));g.fillOval(7,38,34,7);
  java.awt.Polygon slab=new java.awt.Polygon(new int[]{10,16,32,38,35,13},new int[]{13,5,5,13,39,39},6);
  g.setPaint(new GradientPaint(12,5,new Color(0x879a99),38,39,new Color(0x34434b)));g.fill(slab);g.setColor(new Color(0x222731));g.setStroke(new BasicStroke(1.2f));g.draw(slab);
  g.setColor(new Color(0xa6a59a));g.drawLine(13,13,17,7);g.drawLine(17,7,30,7);g.setColor(new Color(0x34373e));g.drawLine(13,37,35,37);
  // Bevel chips sit outside the central glyph; preserve all six glyph paths and active colors.
  g.setColor(new Color(0x26343b));g.setStroke(new BasicStroke(.8f));g.drawLine(13,25,15,28);g.drawLine(34,17,36,20);g.setColor(new Color(0xa98c60));g.drawLine(17,8,22,8);g.drawLine(29,8,31,8);
  int[] colors={0xd8ae83,0xa9c8dc,0xb7d58d,0xda8992,0xb6a3cf,0xe0c786};
  for(int[] line:GLYPHS[kind]){Path2D p=new Path2D.Double();p.moveTo(line[0],line[1]);for(int i=2;i<line.length;i+=2)p.lineTo(line[i],line[i+1]);g.setColor(new Color(0x222832));g.setStroke(new BasicStroke(3.2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(p);g.setColor(new Color(active?colors[kind]:0x9a9d97));g.setStroke(new BasicStroke(active?1.8f:1.2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(p);}
  g.setColor(new Color(active?colors[kind]:0x52565b));g.fillOval(22,34,4,3);
 }
}

/** Original spectral merchant, two restrained idle poses. */
final class SpectralMerchantArt {
 static BufferedImage render(){BufferedImage atlas=new BufferedImage(96,48,BufferedImage.TYPE_INT_ARGB);Graphics2D g=atlas.createGraphics();for(int f=0;f<2;f++){Graphics2D q=(Graphics2D)g.create(48*f,0,48,48);q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);paint(q,f);q.dispose();}g.dispose();return atlas;}
 private static void poly(Graphics2D g,int a,int b,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.closePath();g.setPaint(new GradientPaint(8,4,new Color(a),40,44,new Color(b)));g.fill(p);g.setColor(new Color(0x20262c));g.setStroke(new BasicStroke(1.1f));g.draw(p);}
 private static void paint(Graphics2D g,int f){
  g.setColor(new Color(8,16,19,80));g.fillOval(7,39,35,6);
  poly(g,0x78948c,0x303d47,18,16,28,16,36,24,39,39,30,37,24,42-f,17,38,10,40,13,25);
  poly(g,0x8e9b91,0x39464d,24,3,33,12,32,22,25,26,17,22,14,13);
  poly(g,0x34464b,0x18272e,24,8,29,13,28,20,24,22,20,20,19,13);
  g.setColor(new Color(f==0?0xa4c5ba:0xbad7c8));g.fillRect(20,15,2,1);g.fillRect(26,15,2,1);
  poly(g,0x907b5e,0x4d4036,27,24,35,23,39,29,38,38,26,38,24,30);
  g.setColor(new Color(0xbba780));g.setStroke(new BasicStroke(1.2f));g.drawLine(27,27,36,26);g.drawLine(31,27,31,34);g.fillOval(30,33,3,3);
  g.setColor(new Color(0x493d32));g.drawLine(28,30,35,30);g.setColor(new Color(0xa98c60));g.fillRect(34,32,2,2);
  poly(g,0x9b947e,0x45473c,12,24,17,23,20,28,16,32,10,29);
  g.setColor(new Color(0x9cb6ad));g.setStroke(new BasicStroke(1.1f));g.drawLine(18,27,24,29);g.drawLine(17,34,14,38);g.drawLine(23,30,23,37);
  g.setColor(new Color(0x8d8874));g.drawLine(15,13,23,5);g.drawLine(24,5,31,12);
 }
}

/** Three small archaeological props for the successive treasure clues. */
final class TreasureMarkerArt {
 static BufferedImage render(){BufferedImage atlas=new BufferedImage(144,48,BufferedImage.TYPE_INT_ARGB);Graphics2D g=atlas.createGraphics();for(int f=0;f<3;f++){Graphics2D q=(Graphics2D)g.create(f*48,0,48,48);q.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);paint(q,f);q.dispose();}g.dispose();return atlas;}
 private static void poly(Graphics2D g,int a,int b,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.closePath();g.setPaint(new GradientPaint(8,5,new Color(a),40,42,new Color(b)));g.fill(p);g.setColor(new Color(0x25282c));g.setStroke(new BasicStroke(1.2f));g.draw(p);}
 private static void line(Graphics2D g,int color,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);g.setColor(new Color(color));g.setStroke(new BasicStroke(1.3f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(p);}
 private static void paint(Graphics2D g,int f){
  g.setColor(new Color(10,12,16,85));g.fillOval(6,37,36,7);
  if(f==0){
   poly(g,0x8da49e,0x34434b,12,12,17,5,30,7,37,14,34,37,12,39,9,29);
   poly(g,0x6e7775,0x37434a,17,11,30,12,32,31,16,34);
   line(g,0xb6ac8b,19,17,29,17,24,22,29,26,19,26);line(g,0x32383d,16,8,21,13,18,16);line(g,0xaaa79a,12,36,33,34);
  }else if(f==1){
   poly(g,0x716757,0x373a40,9,26,14,16,33,16,39,26,35,39,12,39);
   poly(g,0xccb28a,0x7d684c,12,10,31,8,36,12,32,30,16,32,10,27);
   g.setPaint(new GradientPaint(12,10,new Color(0xd3c2a0),15,30,new Color(0x8e795b)));g.fillOval(9,8,7,23);g.setColor(new Color(0x6c5a48));g.drawOval(9,8,7,23);
   line(g,0x705d50,20,14,29,13,26,21,20,25);line(g,0x8d7057,22,26,29,26);g.setColor(new Color(0x9b6555));g.fillOval(26,24,6,6);
  }else{
   poly(g,0x96714c,0x453832,9,21,14,12,33,12,39,21,38,38,10,38);
   poly(g,0xb18a5c,0x634936,10,23,38,23,37,36,11,36);
   for(int x:new int[]{15,32}){g.setPaint(new GradientPaint(x,15,new Color(0xbcb196),x+3,38,new Color(0x635e55)));g.fillRect(x,15,4,22);g.setColor(new Color(0x4c4943));g.fillOval(x+1,19,2,2);g.fillOval(x+1,33,2,2);}
   poly(g,0xd1b47b,0x826440,21,24,27,24,28,30,20,30);g.setColor(new Color(0x302a28));g.fillOval(23,26,2,3);line(g,0xa98c60,12,22,36,22);line(g,0x493d32,20,29,20,35);line(g,0xb39772,21,30,21,34);
  }
 }
}

/** Authored basalt materials; the native atlas supplies only coverage and wall silhouette shading. */
final class RiftTerrainArt {
 static final String TERRAIN="environment/abyss_rift_tiles.png", WATER="environment/abyss_rift_water.png";
 static int clamp(int v){return Math.max(0,Math.min(255,v));}
 private static int rgb(int a,int r,int g,int b){return a<<24|clamp(r)<<16|clamp(g)<<8|clamp(b);}
 private static int noise(int x,int y,int seed){int n=x*374761393+y*668265263+seed*1274126177;n=(n^(n>>>13))*1274126177;return (n^(n>>>16))&255;}
 private static int floor(int x,int y,boolean engraved){
  int u=x%32,v=y%32;int edge=Math.min(Math.min(u,31-u),Math.min(v,31-v));
  int tone=noise(x,y,11)%5-2+noise(x/8,y/8,9)%5-2;
  if(edge==0)tone-=16;else if(edge==1)tone+=9;else if(edge==2)tone+=3;
  if(engraved&&x>5&&x<58&&y>5&&y<58){int d=Math.abs(u-16)+Math.abs(v-16);if(d==9)tone-=9;else if(d==10)tone+=7;}
  return rgb(255,42+tone,47+tone,61+tone);
 }
 private static int wall(int old,int x,int y,int tile){
  int l=(54*(old>>>16&255)+183*(old>>>8&255)+19*(old&255))/256;
  int row=y/16,u=Math.floorMod(x+(row%2)*16,32),v=y%16;
  int tone=noise(x,y,23)%7-3+(l-80)/3+(noise((x+(row%2)*16)/32,row,29)%9-4);
  if(u==0||v==0)tone-=17;else if(u==1||v==1)tone+=12;else tone+=5-v/3;
  if(tile>=144)tone-=8;
  return rgb(old>>>24,64+tone,72+tone,86+tone);
 }
 private static int stairs(int x,int y){
  if(x<12||x>=52||y<8||y>=56)return floor(x,y,false);
  if(x<16||x>=48)return rgb(255,83,91,107);
  if(y<12||y>=52)return rgb(255,24,27,39);
  int step=(y-12)/8,v=(y-12)%8;
  int t=step*6+(v==0?16:v==7?-9:0);
  return rgb(255,29+t,34+t,48+t);
 }
 static BufferedImage terrain(BufferedImage mask){
  if(mask.getWidth()!=256||mask.getHeight()!=256)throw new IllegalArgumentException("native terrain atlas");
  BufferedImage out=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<1024;y++)for(int x=0;x<1024;x++){
   int old=mask.getRGB(x/4,y/4),a=old>>>24,tile=y/64*16+x/64,u=x%64,v=y%64;
   if(a==0)continue;
   int color;
   if(tile==0||tile==1||tile==4||tile==6||tile==7||tile==10||tile==12||tile>=32&&tile<=47){
    color=floor(u,v,tile==1||tile==7);
   }else if(tile==16||tile==22)color=stairs(u,v);
   else color=wall(old,u,v,tile);
   out.setRGB(x,y,a<<24|(color&0xffffff));
  }
  return out;
 }
 static BufferedImage water(){
  BufferedImage out=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<128;y++)for(int x=0;x<128;x++){
   double u=x*2*Math.PI/128,v=y*2*Math.PI/128;
   int t=(int)Math.round(4*Math.sin(u*2+v*3)+3*Math.cos(v*4-u)+2*Math.sin(u*5-v*2));
   out.setRGB(x,y,rgb(255,25+t,40+t,56+t));
  }
  return out;
 }
 static BufferedImage logical(BufferedImage hd){
  if(hd.getWidth()%4!=0||hd.getHeight()%4!=0)throw new IllegalArgumentException("HD scale");
  BufferedImage out=new BufferedImage(hd.getWidth()/4,hd.getHeight()/4,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++)out.setRGB(x,y,hd.getRGB(x*4+2,y*4+2));
  return out;
 }
}

/** Authored open door jambs and crystal barriers; native aperture and alpha remain intact. */
final class DoorVariantArt {
 private static final String[] NAMES={"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"};
 private static final int[][] P=AbyssMaterialPalette.DOOR;
 private static int region(String path){for(int i=0;i<NAMES.length;i++)if(path.equals("environment/tiles_"+NAMES[i]+".png"))return i;throw new IllegalArgumentException(path);}
 static void install(String path,BufferedImage atlas){
  if(atlas.getWidth()!=1024||atlas.getHeight()!=1024)throw new IllegalArgumentException("terrain size");
  for(int state=0;state<2;state++){
   boolean crystal=state==1;BufferedImage panel=draw(path,crystal);
   for(int y=8;y<(crystal?60:52);y++)for(int x=14;x<50;x++){
    int c=panel.getRGB(x,y);if((c>>>24)==0)continue;
    put(atlas,57+state*2,x,y,c);
    if(y>=16)put(atlas,113+state*2,x,y-16,c);
    else put(atlas,225+state,x,y+48,c);
   }
  }
  // Native open overhang uses two edge posts, not the central leaf.
  int[] palette=P[region(path)];
  for(int y=50;y<62;y++)for(int x=2;x<62;x++)if(x<8||x>=56){
   int u=x<8?x:63-x;
   int color=u==2?palette[2]:u==3||u==4?palette[0]:palette[1];
   put(atlas,225,x,y,color);
  }
 }
 private static void put(BufferedImage b,int t,int x,int y,int c){int ax=t%16*64+x,ay=t/16*64+y,old=b.getRGB(ax,ay);if((old>>>24)!=0)b.setRGB(ax,ay,(old&0xff000000)|(c&0xffffff));}
 static BufferedImage draw(String path,boolean crystal){
  int r=region(path);int[] p=P[r];BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setClip(14,8,36,crystal?52:44);
  if(crystal){
   g.setPaint(new GradientPaint(18,12,new Color(0x567d86),46,57,new Color(0x203f53)));g.fillRect(18,12,28,46);
   Path2D facet=new Path2D.Double();facet.moveTo(32,14);facet.lineTo(44,25);facet.lineTo(40,47);facet.lineTo(31,56);facet.lineTo(20,40);facet.lineTo(21,24);facet.closePath();
   g.setPaint(new GradientPaint(20,15,new Color(0x9fc8cc),43,53,new Color(0x416d86)));g.fill(facet);
   g.setColor(new Color(0x315367));g.fillPolygon(new int[]{32,44,40,31},new int[]{14,25,47,56},4);
   g.setColor(new Color(0xa6c9d1));g.setStroke(new BasicStroke(1.0f));g.drawLine(32,15,28,36);g.drawLine(21,25,28,36);g.drawLine(28,36,31,54);g.drawLine(28,36,42,26);
  }
  g.setColor(new Color(0x292c30));g.fillRect(14,8,36,8);g.fillRect(14,16,7,crystal?44:36);g.fillRect(43,16,7,crystal?44:36);
  g.setPaint(new GradientPaint(14,9,new Color(p[2]),50,50,new Color(p[1])));g.fillRect(15,9,34,5);g.fillRect(15,14,4,crystal?44:36);g.fillRect(45,14,4,crystal?44:36);
  g.setColor(new Color(p[0]));g.drawLine(16,16,16,crystal?55:48);g.drawLine(46,16,46,crystal?55:48);
  g.setColor(new Color(p[2]));g.drawLine(16,10,47,10);
  for(int y:new int[]{21,42})for(int x:new int[]{16,46}){g.setColor(new Color(0x25282c));g.fillRect(x-1,y,3,3);g.setColor(new Color(p[2]));g.fillRect(x,y,1,1);}
  if(crystal){
   g.setColor(new Color(0x272d38));g.fillRect(16,55,32,5);g.setColor(new Color(p[2]));g.drawLine(17,55,46,55);
   g.setColor(new Color(0x253d50));g.fillRoundRect(26,31,12,12,3,3);g.setStroke(new BasicStroke(2.5f));g.drawArc(28,25,8,12,0,180);
   g.setColor(new Color(0xb2d0d5));g.setStroke(new BasicStroke(1.3f));g.drawArc(29,26,6,10,0,180);
   g.setPaint(new GradientPaint(27,32,new Color(0xc0d9d9),37,42,new Color(0x648d9a)));g.fillRoundRect(27,32,10,10,2,2);
   g.setColor(new Color(0x243b4a));g.fillOval(30,34,4,4);g.fillRect(31,37,2,3);
  }
  g.dispose();return im;
 }
}

/** Region-specific vegetation, architectural props and mask-safe lateral door material. */
final class RegionalFinishArt {
 static final String[] NAMES={"sewers","prison","caves","city","halls","caves_crystal","caves_gnoll"};
 static final int[][] P={{0x3e6046,0x84965a,0x5c7845},{0x565c39,0x9b9861,0x77734d},{0x44665d,0x9dbf99,0x698b7c},{0x47604d,0xd7d6ba,0x91a680},{0x684338,0xbc8b50,0x8c5c42},{0x3c625b,0x9bbdb7,0x698e85},{0x545e3d,0xabb17b,0x7d8955}};
 static int region(String path){for(int i=0;i<NAMES.length;i++)if(path.equals("environment/tiles_"+NAMES[i]+".png"))return i;throw new IllegalArgumentException(path);}
 static boolean lateral(int t){return t>=208&&t<=223||t>=227&&t<=229||t>=88&&t<=91||t==116;}
 static boolean vegetation(int t){return t==2||t==8||t==66||t==67||t==69||t==70||t==122||t==123||t==125||t==126||t==234||t==235||t==237||t==238;}
 static boolean propSlot(int r,int t){return r!=0&&(t==74||t==130||t==242||r!=1&&(t==75||t==131||t==243));}
 static boolean owned(int r,int t){return lateral(t)||vegetation(t)||propSlot(r,t);}
 static void install(String path,BufferedImage atlas){
  int r=region(path);if(atlas.getWidth()!=1024||atlas.getHeight()!=1024)throw new IllegalArgumentException("atlas size");
  for(int t=0;t<256;t++)if(lateral(t))material(atlas,t,r,true);
  for(int v=0;v<2;v++){
   stamp(atlas,2+6*v,vegetation(r,v,0),0,0);
   for(int state=0;state<2;state++){
    BufferedImage plant=vegetation(r,v,state+1);int offset=3*v+state;
    layers(atlas,66+offset,122+offset,234+offset,plant,0);
   }
  }
  // Hanging prison cage spans a chasm: retain it. Caves metal structures retain their native joins.
  if(r==2||r>=5){for(int t:new int[]{74,75,130,131,242,243})material(atlas,t,r,false);}
  else if(r!=0)for(int v=0;v<(r==1?1:2);v++)layers(atlas,74+v,130+v,242+v,prop(r,v),0);
 }
 private static void material(BufferedImage b,int t,int r,boolean door){
  int ox=t%16*64,oy=t/16*64;
  for(int y=4;y<60;y++)for(int x=4;x<60;x++){
   int c=b.getRGB(ox+x,oy+y),a=c>>>24;if(a==0)continue;int red=c>>16&255,green=c>>8&255,blue=c&255,l=(red*54+green*183+blue*19)/256;
   if(l<20)continue;int grain=((x*13+y*7+r*3)%9)-4;
   boolean crystal=blue>red+14&&green>red+14,wood=red>green+4&&green>blue+3;
   int u=Math.floorMod(x+(y/16%2)*8,16),v=y%16;
   int d=crystal?(Math.floorMod(x+y/2,13)==0?9:-2):wood?(x%9==0?-12:x%9==1?9:grain):(u==0||v==0?-11:u==1||v==1?8:grain);
   int weight=Math.min(4,Math.min(Math.min(x-3,60-x),Math.min(y-3,60-y)));d=d*weight/4;
   b.setRGB(ox+x,oy+y,a<<24|clamp(red+d)<<16|clamp(green+d)<<8|clamp(blue+d));
  }
 }
 private static int clamp(int x){return Math.max(0,Math.min(255,x));}
 private static Color c(int rgb){return new Color(rgb);}
 private static Graphics2D graphics(BufferedImage im){Graphics2D g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);return g;}
 private static void poly(Graphics2D g,int a,int b,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.closePath();g.setPaint(new GradientPaint(8,8,c(a),52,55,c(b)));g.fill(p);g.setColor(c(0x252a29));g.setStroke(new BasicStroke(.9f));g.draw(p);}
 static BufferedImage vegetation(int r,int variant,int state){
  BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=graphics(im);Random rng=new Random(2000+r*37+variant*7+state);int[] p=P[r];
  int count=state==1?14:state==2?10:7;
  for(int i=0;i<count;i++){
   int x=8+rng.nextInt(46),y=43+rng.nextInt(14),h=state==1?20+rng.nextInt(27):state==2?7+rng.nextInt(13):4+rng.nextInt(9);int tip=Math.max(6,y-h),lean=rng.nextInt(13)-6;
   if(r==2||r==3||r==4||r==5||r==6){
    g.setStroke(new BasicStroke(state==1?2f:1.6f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.setColor(c(p[0]));g.drawLine(x,y,x+lean/2,tip+3);
    if(state!=2){g.setPaint(new GradientPaint(x-4,tip,c(p[1]),x+5,tip+6,c(p[2])));if(r==3){for(int k=0;k<4;k++){double a=k*Math.PI/2;g.fillOval(x+(int)(3*Math.cos(a))-2,tip+(int)(3*Math.sin(a))-2,5,5);}g.setColor(c(0x927c50));g.fillOval(x-1,tip-1,3,3);}else{g.fillOval(x-5,tip-2,11,6);g.setColor(c(p[0]));g.drawArc(x-4,tip,9,4,0,180);}}
   }else{poly(g,p[1],p[0],x-2,y,x+lean,tip,x+3,y);g.setColor(c(p[2]));g.setStroke(new BasicStroke(.75f));g.drawLine(x,y-2,x+lean,tip+1);}
  }
  g.dispose();return im;
 }
 static BufferedImage prop(int r,int v){BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=graphics(im);g.setColor(new Color(10,12,16,85));g.fillOval(8,49,48,11);
  if(r==1){
   poly(g,0x8f8b7f,0x3f454a,12,13,31,5,51,13,51,51,32,58,12,51);poly(g,0x333b40,0x22272b,16,18,32,12,47,18,47,47,32,53,16,47);
   for(int x:new int[]{16,23,31,39,47}){g.setStroke(new BasicStroke(3f));g.setColor(c(0x505c60));g.drawLine(x,16,x,51);g.setStroke(new BasicStroke(.8f));g.setColor(c(0xa6a7a0));g.drawLine(x-1,16,x-1,50);}g.setColor(c(0x8b8777));g.fillRect(12,30,39,3);g.fillRect(12,49,39,3);g.setColor(c(0xb6a171));g.fillRoundRect(34,32,7,9,2,2);
  }else if(r==3){
   poly(g,0x99978c,0x514c53,12,49,17,40,47,40,52,49,48,58,15,58);poly(g,0x897d77,0x4b4650,22,18,42,18,45,43,19,43);poly(g,0xaaa18d,0x5a575c,12,14,19,7,45,7,52,14,45,24,19,24);
   g.setPaint(new GradientPaint(20,12,c(v==0?0x78966d:0x93a878),44,19,c(0x334f44)));g.fillOval(20,11,24,9);g.setColor(c(0xb4a58c));g.drawOval(19,10,26,11);g.setColor(c(0x60585a));g.drawLine(22,28,42,28);g.drawLine(21,38,44,38);
  }else if(r==4){
   poly(g,v==0?0x89736b:0x77727a,0x44333b,8,43,12,27,24,18,37,29,53,25,57,45,46,57,15,56);poly(g,0xa18b7e,0x56434a,19,22,29,7,45,13,49,33,33,45,13,39);g.setColor(c(0x3d333a));g.setStroke(new BasicStroke(1.7f));g.drawLine(29,9,31,25);g.drawLine(31,25,46,31);g.drawLine(31,25,22,39);
  }else throw new IllegalArgumentException("unsupported prop");g.dispose();return im;
 }
 private static void stamp(BufferedImage atlas,int slot,BufferedImage sprite,int offset,int mode){BufferedImage tile=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=tile.createGraphics();if(mode!=2)g.drawImage(atlas.getSubimage(0,0,64,64),0,0,null);if(mode==2)g.setClip(0,48,64,16);g.drawImage(sprite,0,offset,null);g.dispose();atlas.setRGB(slot%16*64,slot/16*64,64,64,tile.getRGB(0,0,64,64,null,0,64),0,64);}
 private static void layers(BufferedImage atlas,int flat,int raised,int upper,BufferedImage sprite,int unused){stamp(atlas,flat,sprite,0,0);stamp(atlas,raised,sprite,-16,1);stamp(atlas,upper,sprite,48,2);}
}

/** Seven authored rat poses. Preserve the native 16px frame positions and unused frame. */
final class CompanionArt {
 static boolean supports(String path){return path.equals("sprites/pet.png");}
 static BufferedImage render(BufferedImage source){
  if(source.getWidth()!=128||source.getHeight()!=16)throw new IllegalArgumentException("pet atlas size");
  BufferedImage result=new BufferedImage(512,64,BufferedImage.TYPE_INT_ARGB);
  for(int f=0;f<8;f++){
   int x0=16,y0=16,x1=-1,y1=-1;
   for(int y=0;y<16;y++)for(int x=0;x<16;x++)if((source.getRGB(f*16+x,y)>>>24)>0){x0=Math.min(x0,x);y0=Math.min(y0,y);x1=Math.max(x1,x);y1=Math.max(y1,y);}
   if(x1<0)continue;
   Graphics2D g=result.createGraphics();g.clipRect(f*64+x0*4,y0*4,(x1-x0+1)*4,(y1-y0+1)*4);
   g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
   g.translate(f*64+x0*4,y0*4);g.scale((x1-x0+1)*4/52.0,(y1-y0+1)*4/52.0);
   if(f==1){g.translate(52,0);g.scale(-1,1);}
   pose(g,f);g.dispose();
  }
  return result;
 }
 private static Color c(int rgb){return new Color(rgb);}
 private static void shape(Graphics2D g,int a,int b,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.closePath();g.setPaint(new GradientPaint(12,5,c(a),42,48,c(b)));g.fill(p);g.setColor(c(0x302722));g.setStroke(new BasicStroke(1.2f));g.draw(p);}
 private static void pose(Graphics2D g,int f){
  int jump=f>=3&&f<=5?f-2:0,crouch=f==6?3:0;
  Path2D tail=new Path2D.Double();tail.moveTo(20,40-crouch);tail.curveTo(10,44,10,49,2,47-jump*4);g.setColor(c(0x75524b));g.setStroke(new BasicStroke(3.0f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(tail);g.setColor(c(0xb68b79));g.setStroke(new BasicStroke(.9f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(tail);
  shape(g,0x9a8064,0x493d32,15,34,13,22,19,14+crouch,32,14+crouch,39,26,37,42,29,48-jump*3,20,47-jump*2);
  shape(g,0x776047,0x4b3b32,18,34,28,30,34,39,28,47-jump*3,19,46-jump*2);
  g.setColor(c(0x9d7765));g.fillRoundRect(19+jump*3,46-jump*2,11,4,2,2);g.fillRoundRect(32-jump*3,46-jump*4,11,4,2,2);
  shape(g,0xb19a76,0x65503c,19,10+crouch,17,3+crouch,24,1+crouch,30,8+crouch,39,7+crouch,44,13+crouch,48,18+crouch,51,24+crouch,42,27+crouch,32,24+crouch,24,21+crouch);
  g.setColor(c(0xc39587));g.fillOval(20,5+crouch,6,6);g.setColor(c(0x4a362c));g.fillOval(36,12+crouch,6,5);g.setColor(c(f==2?0xa64c3c:0xc46b4f));g.fillOval(38,13+crouch,3,3);g.setColor(c(0xb78a83));g.fillOval(47,22+crouch,4,3);
  g.setColor(c(0xc3ac8a));g.setStroke(new BasicStroke(.75f));g.drawLine(41,25+crouch,50,29+crouch);g.drawLine(41,24+crouch,50,24+crouch);g.drawLine(18,23,21,29);g.drawLine(22,27,24,34);g.drawLine(26,29,28,35);
  g.setColor(c(0x493d32));g.drawLine(17,29,20,32);g.drawLine(21,33,24,36);g.setColor(c(0xa98c60));g.drawLine(23,23,26,25);
 }
}

/** First metal surface pass for native nine-patch frames. Never recolor functional status bars or glyphs. */
final class InterfaceSurfaceArt {
 private static final Set<String> PATHS=Set.of("interfaces/chrome.png","interfaces/status_pane.png","interfaces/menu_pane.png","interfaces/toolbar.png","interfaces/boss_hp.png");
 static boolean supports(String path){return PATHS.contains(path);}
 static boolean protectedColor(int c){int r=c>>16&255,g=c>>8&255,b=c&255;int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));return (c>>>24)==0||max-min>29||max>181||max<20;}
 private static int clamp(int n){return Math.max(0,Math.min(255,n));}
 static BufferedImage render(String path,BufferedImage src){if(!supports(path))throw new IllegalArgumentException(path);
  BufferedImage result=PanelMaterialArt.render(path,src,false);
  return path.equals("interfaces/chrome.png")?V4MaterialFinish.chrome(result):result;
 }
}

/** Authored combat marks and interface glyphs at four times native raster density. */
final class CombatGlyphArt {
 private static final Set<String> PATHS=Set.of("effects/effects.png","effects/specks.png","effects/spell_icons.png","interfaces/icons.png");
 static final int[][] FX={{0,0,16,16},{16,0,16,8},{16,8,16,8},{0,16,6,9},{6,16,5,6},{11,16,5,6},{16,16,16,7},{16,23,16,7},{16,30,16,8}};
 // Exact rectangles from Icons.java, including variable width/height.
 static final int[][] MENU={{0,0,16,16},{102,0,14,14},{136,0,17,15},{0,16,15,11},{16,16,12,16},{32,16,16,12},{48,16,14,15},{64,16,14,14},{80,16,14,11},{96,16,16,12},{112,16,15,12},{128,16,16,13},{192,16,14,9},{208,16,14,9},{224,16,15,12},{240,16,13,10},{0,32,16,16},{16,32,14,14},{32,32,14,14},{48,32,12,12},{64,32,12,12},{80,32,11,11},{96,32,11,11},{112,32,11,11},{128,32,11,11},{176,32,13,13},{192,32,13,13},{32,48,14,14}};
 static boolean supports(String p){return PATHS.contains(p);}
 static int[][] rects(String p){if(p.equals("effects/effects.png"))return FX;if(p.equals("interfaces/icons.png"))return MENU;int count=p.equals("effects/specks.png")?16:8,side=count==16?7:16;int[][] a=new int[count][4];for(int i=0;i<count;i++)a[i]=new int[]{i*side,0,side,side};return a;}
 private static Color c(int rgb){return new Color(rgb);}
 private static final int SILVER=0xc4c9c4,EDGE=0x6d7f87,GOLD=0xd1b47b,INK=0x29323a;
 private static void stroke(Graphics2D g,int col,float size,int... xy){g.setColor(c(col));g.setStroke(new BasicStroke(size,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);g.draw(p);}
 private static void polygon(Graphics2D g,int col,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.closePath();g.setColor(c(col));g.fill(p);}
 private static void oval(Graphics2D g,int col,float sw,int x,int y,int w,int h){g.setColor(c(col));g.setStroke(new BasicStroke(sw,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawOval(x,y,w,h);}
 private static void box(Graphics2D g,int col,float sw,int x,int y,int w,int h){g.setColor(c(col));g.setStroke(new BasicStroke(sw,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawRoundRect(x,y,w,h,4,4);}
 private static void fill(Graphics2D g,int col,int x,int y,int w,int h){g.setColor(c(col));g.fillRect(x,y,w,h);}
 private static void star(Graphics2D g,int col){polygon(g,col,32,4,38,23,59,32,38,39,32,60,25,39,5,32,25,24);}
 private static void arrow(Graphics2D g,int col,boolean right){int sign=right?1:-1;stroke(g,col,5,32-sign*21,32,32+sign*21,32);stroke(g,col,5,32+sign*7,15,32+sign*23,32,32+sign*7,49);}
 static BufferedImage render(String path,BufferedImage source){
  if(!supports(path))throw new IllegalArgumentException(path);
  int w=path.equals("effects/effects.png")?32:path.equals("interfaces/icons.png")?256:128;
  int h=path.equals("effects/effects.png")?64:path.equals("interfaces/icons.png")?128:path.equals("effects/specks.png")?8:16;
  if(source.getWidth()!=w||source.getHeight()!=h)throw new IllegalArgumentException("atlas dimensions "+path);
  BufferedImage out=new BufferedImage(w*4,h*4,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<h*4;y++)for(int x=0;x<w*4;x++)out.setRGB(x,y,source.getRGB(x/4,y/4));
  int[][] rect=rects(path);
  for(int i=0;i<rect.length;i++){
   int[] r=rect[i];Graphics2D g=out.createGraphics();g.clipRect(r[0]*4,r[1]*4,r[2]*4,r[3]*4);g.setComposite(AlphaComposite.Clear);g.fillRect(r[0]*4,r[1]*4,r[2]*4,r[3]*4);g.setComposite(AlphaComposite.SrcOver);
   g.translate(r[0]*4,r[1]*4);g.scale(r[2]/16.0,r[3]/16.0);g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
   if(path.equals("effects/effects.png"))fx(g,i);else if(path.equals("effects/specks.png"))speck(g,i);else if(path.equals("effects/spell_icons.png"))spell(g,i);else menu(g,i);
   g.dispose();
  }
  return out;
 }
 private static void fx(Graphics2D g,int i){
  switch(i){
   case 0: oval(g,0xb6b9b8,3,5,5,54,54);break;
   case 1: stroke(g,0x345481,10,1,39,27,39,43,17,62,38);stroke(g,0x93b7e7,6,1,39,27,39,43,17,62,38);stroke(g,0xf5f8ff,3,1,39,27,39,43,17,62,38);break;
   case 2: stroke(g,0xa7a6a6,9,3,54,22,32,58,8);stroke(g,0xf6f5ee,4,3,54,22,32,58,8);stroke(g,0xe3e0d9,3,32,44,37,51);break;
   case 3: polygon(g,0xc3a247,22,4,51,4,36,39,19,39);fill(g,0xf2d774,18,47,18,13);break;
   case 4: case 5: oval(g,i==4?0x85867c:0x5ba690,10,14,5,36,54);oval(g,i==4?0xc0c0b3:0x8bc4af,3,14,5,36,54);break;
   default: int col=i==6?0xa6333e:i==7?0xb5b9c3:0x9b58a6;g.setPaint(new GradientPaint(0,7,new Color(col),0,32,new Color(0xf4eee8),true));g.fillRect(0,8,64,44);fill(g,0xf4eee8,0,26,64,12);break;
  }
 }
 private static void speck(Graphics2D g,int i){
  switch(i){
   case 0: fill(g,0xdb393f,25,5,14,54);fill(g,0xdb393f,5,25,54,14);fill(g,0xff9b8a,28,8,5,48);break;
   case 1: star(g,0xe8c366);break;
   case 2: star(g,0xf7f7f7);break;
   case 3: stroke(g,0x438acb,7,18,13,25,6,43,6,48,17,39,28,32,36);fill(g,0x438acb,28,47,9,9);break;
   case 4: case 15: if(i==15){g.translate(64,64);g.rotate(Math.PI);}polygon(g,i==4?0x95d160:0xcf3942,32,3,59,31,43,31,43,59,21,59,21,31,5,31);break;
   case 5: fill(g,0xe15d35,2,4,9,56);fill(g,0xe15d35,53,4,9,56);break;
   case 6: stroke(g,0xdedbd1,12,12,32,52,32);for(int x:new int[]{11,53})for(int y:new int[]{22,42}){g.setColor(c(0xc8c7c1));g.fillOval(x-8,y-8,16,16);}break;
   case 7: for(int[] p:new int[][]{{18,20},{37,18},{44,35},{26,45},{15,39}}){g.setColor(c(0xcac8b9));g.fillOval(p[0]-12,p[1]-12,24,24);}break;
   case 8: polygon(g,0x777a72,9,23,25,5,44,11,58,32,48,53,21,57,5,41);stroke(g,0x969990,3,12,23,30,16,44,19);break;
   case 9: stroke(g,0x56c5c6,6,42,10,42,44);polygon(g,0x56c5c6,42,7,59,13,59,20,42,16);g.setColor(c(0x56c5c6));g.fillOval(22,39,22,16);break;
   case 10: oval(g,0x25282b,8,12,9,40,44);stroke(g,0xd0d5c9,5,13,23,25,11,36,11);stroke(g,0xd0d5c9,5,51,41,39,53,28,53);break;
   case 11: polygon(g,0xdb5273,6,19,19,7,32,19,45,7,58,19,54,35,32,58,10,35);break;
   case 12: oval(g,0x9daeb2,5,11,11,42,42);stroke(g,0xe0e8e8,3,17,27,23,17,30,15);break;
   case 13: for(int[] p:new int[][]{{16,26},{32,17},{44,31},{27,43}}){g.setColor(new Color(235,235,235,150));g.fillOval(p[0]-12,p[1]-12,24,24);}break;
   case 14: g.setColor(c(GOLD));g.fillOval(10,10,44,44);oval(g,0x947742,4,10,10,44,44);stroke(g,0xf0dc99,4,31,19,31,45);break;
  }
 }
 private static void spell(Graphics2D g,int i){
  switch(i){
   case 0: oval(g,0xe8e5d8,4,14,9,38,46);oval(g,0xa7aaa4,3,21,18,24,28);stroke(g,0xe8e5d8,4,5,9,5,54);stroke(g,0xe8e5d8,3,59,9,59,54);break;
   case 1: box(g,0xbfcbd0,3,6,6,52,52);stroke(g,0xd5dedc,4,18,7,18,21,35,21,35,42,47,42,47,57);stroke(g,0xd5dedc,3,7,33,18,33,18,49,26,49,26,57);break;
   case 2: box(g,0xb6c269,3,10,17,42,31);fill(g,0xb6c269,53,27,5,11);fill(g,0xa9d365,16,23,27,19);break;
   case 3: polygon(g,0xd65c53,9,15,25,5,40,5,55,15,54,40,42,57,22,57,10,40);fill(g,0x392c31,17,22,12,8);fill(g,0x392c31,35,22,12,8);stroke(g,0x392c31,4,21,43,43,43);break;
   case 4: oval(g,GOLD,5,22,5,20,26);stroke(g,GOLD,6,32,31,32,58);stroke(g,GOLD,6,13,37,51,37);break;
   case 5: stroke(g,0xe0d5a2,5,10,12,29,25,10,38);stroke(g,0xe0d5a2,5,34,25,53,38,34,51);break;
   case 6: polygon(g,0x7e9bc5,5,32,19,16,32,12,45,16,59,32,45,48,32,52,19,48);g.setColor(c(0xe4e8e3));g.fillOval(17,21,30,22);g.setColor(c(0x354662));g.fillOval(27,22,12,20);break;
   default: polygon(g,0x9cbf69,32,5,55,18,53,41,32,59,11,41,9,18);stroke(g,0xe3e5b3,5,20,31,28,41,45,23);break;
  }
 }
 private static void menu(Graphics2D g,int i){int col=SILVER;
  switch(i){
   case 0: box(g,col,3,9,5,32,54);polygon(g,EDGE,13,8,35,15,35,53,13,58);stroke(g,GOLD,4,28,33,52,33);stroke(g,GOLD,4,42,22,54,33,42,44);break;
   case 1: for(int k=0;k<8;k++){double a=k*Math.PI/4;g.setColor(c(col));g.fillRect(29+(int)(22*Math.cos(a)),29+(int)(22*Math.sin(a)),6,6);}oval(g,col,6,12,12,40,40);oval(g,EDGE,3,25,25,14,14);break;
   case 2: box(g,GOLD,4,8,7,48,50);stroke(g,col,3,19,15,47,15);stroke(g,col,3,19,27,47,27);stroke(g,col,3,19,39,38,39);stroke(g,EDGE,3,13,8,13,56);break;
   case 3: arrow(g,col,false);break;
   case 4: box(g,col,4,17,4,30,56);fill(g,EDGE,22,12,20,38);fill(g,col,27,53,10,2);break;
   case 5: box(g,col,4,4,11,56,36);stroke(g,col,4,32,48,32,57);stroke(g,col,4,17,58,47,58);break;
   case 6: oval(g,col,4,13,7,38,13);stroke(g,col,4,13,14,13,48,24,56,40,56,51,48,51,14);stroke(g,EDGE,3,14,30,26,36,38,36,50,30);break;
   case 7: polygon(g,col,7,23,19,23,32,9,32,55,19,41,7,41);stroke(g,EDGE,4,41,20,47,32,41,44);stroke(g,col,3,49,13,57,32,49,51);break;
   case 8: box(g,col,3,7,8,50,41);stroke(g,col,3,19,50,12,59,31,49);stroke(g,EDGE,3,18,22,45,22);stroke(g,EDGE,3,18,35,38,35);break;
   case 9: box(g,col,4,6,15,52,34);stroke(g,col,4,18,22,18,40);stroke(g,col,4,9,31,27,31);g.setColor(c(GOLD));g.fillOval(42,24,7,7);g.fillOval(49,33,7,7);break;
   case 10: box(g,col,3,4,10,56,43);for(int y=18;y<43;y+=11)for(int x=12;x<54;x+=10)fill(g,EDGE,x,y,6,5);fill(g,col,18,43,28,4);break;
   case 11: stroke(g,col,3,7,7,7,56,59,56);fill(g,EDGE,13,37,10,15);fill(g,col,29,25,10,27);fill(g,GOLD,45,11,10,41);break;
   case 12: case 13: arrow(g,col,i==13);break;
   case 14: box(g,col,3,7,12,50,46);stroke(g,col,3,7,24,57,24);stroke(g,GOLD,4,18,5,18,17);stroke(g,GOLD,4,46,5,46,17);for(int y=32;y<52;y+=10)for(int x=16;x<53;x+=12)fill(g,EDGE,x,y,5,4);break;
   case 15: stroke(g,col,5,9,19,32,44,55,19);break;
   case 16: oval(g,0xc5ac78,3,12,12,40,40);oval(g,0xc5ac78,3,23,23,18,18);stroke(g,col,3,32,4,32,17);stroke(g,col,3,32,47,32,60);stroke(g,col,3,4,32,17,32);stroke(g,col,3,47,32,60,32);break;
   case 17: g.setColor(c(0x3f688b));g.fillOval(6,6,52,52);oval(g,0x87a9c5,3,6,6,52,52);fill(g,0xf1f0df,29,25,6,22);fill(g,0xf1f0df,29,15,6,6);break;
   case 18: polygon(g,0xd6ac53,32,5,60,56,4,56);stroke(g,0x503b28,6,32,21,32,37);fill(g,0x503b28,29,45,6,6);break;
   case 19: case 20: box(g,i==19?0xa08366:0x98b780,4,9,9,46,46);if(i==20)stroke(g,0xd4e7bc,6,18,32,28,43,48,20);break;
   case 21: case 22: stroke(g,i==21?0xc36c60:0xc2c9b0,6,32,9,32,55);if(i==21){g.setComposite(AlphaComposite.Clear);g.fillRect(0,0,64,64);g.setComposite(AlphaComposite.SrcOver);stroke(g,0xc36c60,6,13,13,51,51);stroke(g,0xc36c60,6,51,13,13,51);}else stroke(g,0xc2c9b0,6,9,32,55,32);break;
   case 23: oval(g,col,5,12,12,40,40);polygon(g,col,42,6,60,15,42,27);break;
   case 24: arrow(g,GOLD,true);break;
   case 25: box(g,EDGE,3,7,7,34,38);box(g,col,4,22,19,34,38);stroke(g,col,3,29,30,49,30);stroke(g,col,3,29,40,47,40);break;
   case 26: box(g,col,3,10,10,44,48);box(g,GOLD,4,21,4,22,13);stroke(g,EDGE,3,19,29,45,29);stroke(g,EDGE,3,19,40,45,40);break;
   case 27: oval(g,col,5,7,7,34,34);stroke(g,GOLD,6,38,38,57,57);break;
  }
 }
}

/** Semantic icon redraws, with a conservative subpixel relief pass on the remaining cells. */
final class StatusTalentArt {
 static final Set<String> PATHS=Set.of("interfaces/buffs.png","interfaces/large_buffs.png","interfaces/talent_icons.png","interfaces/hero_icons.png");
 static final int[] BUFFS={0,1,2,3,7,12,15,20,21,26,34,37,41,44,46,50};
 static final int[] CLASS={0xa98c60,0x779bb5,0x8a7ea8,0x87a990,0xb18aaf,0xc5ac73};
 static boolean supports(String p){return PATHS.contains(p);}
 static int cell(String p){return p.equals("interfaces/buffs.png")?7:16;}
 static boolean isBuff(String p){return p.endsWith("/buffs.png")||p.endsWith("/large_buffs.png");}
 static boolean authored(String p,int id){if(extra(p).containsKey(id))return true;if(isBuff(p)){for(int i:BUFFS)if(id==i)return true;return false;}return p.endsWith("/talent_icons.png")&&id>=0&&id<192&&id%32<4;}
 private static int clamp(int x){return Math.max(0,Math.min(255,x));}
 private static int shade(int c,int d){return c&0xff000000|clamp((c>>>16&255)+d)<<16|clamp((c>>>8&255)+d)<<8|clamp((c&255)+d);}
 static BufferedImage render(String p,BufferedImage src){
  if(!supports(p))throw new IllegalArgumentException(p);
  int w=src.getWidth(),h=src.getHeight(),s=cell(p),cols=w/s;
  int expectedW=p.endsWith("/buffs.png")||p.endsWith("/hero_icons.png")?128:p.endsWith("/large_buffs.png")?256:512;
  int expectedH=p.endsWith("/buffs.png")?64:p.endsWith("/hero_icons.png")?256:128;
  if(w!=expectedW||h!=expectedH)throw new IllegalArgumentException("native atlas size "+p);
  BufferedImage out=new BufferedImage(w*4,h*4,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<h*4;y++)for(int x=0;x<w*4;x++){
   int sx=x/4,sy=y/4,c=src.getRGB(sx,sy);int q=c;
   // Only interior of an opaque original pixel, away from cell edges. No hue shift or new coverage.
   if((c>>>24)==255&&sx% s>0&&sx%s<s-1&&sy%s>0&&sy%s<s-1&&sx+1<w&&sy+1<h&&x%4>0&&x%4<3&&y%4>0&&y%4<3){
    int a=src.getRGB(sx-1,sy),b=src.getRGB(sx+1,sy),d=src.getRGB(sx,sy-1),e=src.getRGB(sx,sy+1);
    if(a==c&&b==c&&d==c&&e==c)q=shade(c,(x%4==1&&y%4==1)?5:-3);
   }
   out.setRGB(x,y,q);
  }
  for(int id=0;id<cols*(h/s);id++)if(authored(p,id)){
   int x=id%cols*s*4,y=id/cols*s*4;Graphics2D g=out.createGraphics();g.clipRect(x,y,s*4,s*4);g.setComposite(AlphaComposite.Clear);g.fillRect(x,y,s*4,s*4);g.setComposite(AlphaComposite.SrcOver);g.translate(x,y);g.scale(s/16.0,s/16.0);g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
   if(extra(p).containsKey(id))extraGlyph(g,p,id);else if(isBuff(p))buff(g,id);else talent(g,id/32,id%32);g.dispose();
  }
  return out;
 }
 private static Color c(int rgb){return new Color(rgb);}
 private static void line(Graphics2D g,int col,float size,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);g.setColor(c(0x282b32));g.setStroke(new BasicStroke(size+3,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(p);g.setColor(c(col));g.setStroke(new BasicStroke(size,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(p);}
 private static void poly(Graphics2D g,int col,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.closePath();g.setColor(c(col));g.fill(p);g.setColor(c(0x282b32));g.setStroke(new BasicStroke(1.7f));g.draw(p);}
 private static void oval(Graphics2D g,int col,int x,int y,int w,int h){g.setColor(c(col));g.fillOval(x,y,w,h);g.setColor(c(0x282b32));g.setStroke(new BasicStroke(1.5f));g.drawOval(x,y,w,h);}
 private static void heart(Graphics2D g,int col){poly(g,col,7,21,17,12,32,22,47,12,57,21,53,36,32,55,11,36);}
 private static void shield(Graphics2D g,int col){poly(g,col,10,12,32,6,54,12,51,39,32,56,13,39);line(g,0xe2dfd1,3,32,14,32,45);}
 private static void eye(Graphics2D g,int col){poly(g,col,5,32,18,18,32,13,46,18,59,32,46,46,32,51,18,46);oval(g,0x293d4b,23,20,18,24);oval(g,0xf0f0d8,28,23,5,7);}
 private static void star(Graphics2D g,int col){poly(g,col,32,5,40,23,58,32,40,40,32,59,24,40,6,32,24,23);}
 private static void blade(Graphics2D g,int col){poly(g,col,51,7,51,22,27,45,19,37,43,11);line(g,0xc3a17a,6,13,34,30,51);line(g,0x947555,6,20,44,10,54);}
 private static void arrow(Graphics2D g,int col){poly(g,col,32,6,55,28,43,28,43,55,21,55,21,28,9,28);}
 private static void buff(Graphics2D g,int id){switch(id){
  case 0:eye(g,0x8db0d9);break;
  case 1:line(g,0xf0f3f5,6,9,39,24,23,32,36,40,23,55,39);line(g,0xe5ebef,4,18,51,46,51);break;
  case 2:poly(g,0xe69b42,32,5,43,26,50,20,57,40,49,53,32,59,15,53,7,40,17,21,24,30);poly(g,0xffd675,32,27,42,45,32,54,23,45);break;
  case 3:poly(g,0x8dba62,32,5,53,34,54,44,43,56,21,56,10,44,11,34);oval(g,0x324a34,23,32,7,8);oval(g,0x324a34,35,32,7,8);line(g,0x324a34,3,25,48,39,48);break;
  case 7:oval(g,0xe7e5d8,8,8,48,48);line(g,0x475159,5,32,16,32,32,44,39);break;
  case 12:eye(g,0x8992a2);line(g,0xd4d8df,7,10,54,54,10);break;
  case 15:for(int a=0;a<3;a++){Graphics2D q=(Graphics2D)g.create();q.rotate(a*Math.PI/3,32,32);line(q,0xbad9e4,4,32,5,32,59);line(q,0xbad9e4,3,23,11,32,19,41,11);line(q,0xbad9e4,3,23,53,32,45,41,53);q.dispose();}break;
  case 20:shield(g,0xaab7bc);break;
  case 21:heart(g,0xd35d64);break;
  case 26:poly(g,0xc7434b,32,6,48,31,53,42,44,55,32,59,20,55,11,42,16,31);line(g,0xe99a8c,3,23,39,23,46);break;
  case 34:poly(g,0xece9db,37,5,11,35,30,35,24,59,54,27,35,27);break;
  case 37:star(g,0xe3c86e);break;
  case 41:line(g,0xecece2,7,8,18,27,32,8,46);line(g,0xecece2,7,33,18,52,32,33,46);break;
  case 44:heart(g,0x8ab67b);line(g,0xe8f2d8,6,32,23,32,43);line(g,0xe8f2d8,6,22,33,42,33);break;
  case 46:shield(g,0xd58c71);line(g,0x462e32,5,38,10,26,28,37,31,25,49);break;
  case 50:arrow(g,0xf0eee5);break;
  default:throw new IllegalArgumentException("buff");
 }}
 // M3c: explicit semantic recipes (main motif, secondary motif, palette), by native frame.
 private static Map<Integer,String> recipes(String s){Map<Integer,String> m=new HashMap<>();for(String t:s.split(" ")){int i=t.length()-3;m.put(Integer.parseInt(t.substring(0,i)),t.substring(i));}return m;}
 private static final Map<Integer,String> EXTRA_BUFF=recipes("4KZV 5MDY 6SMR 8dWG 9BFR 10SEV 11RKG 13HNV 14ADY 16EXS 17BPY 18FBR 19LCG 22U_O 23TXR 24JQG 25Q*O 27O.R 28IQV 29N.C 30N*V 31RBG 32E*C 33W.V 35K#S 36SWV 38FAR 39SDR 40BSR 42BIV 43MPG 45B_S 47VXV 48BDS 49OBS 51T^O 52+_O 53GXS 54OXR 55Y*C 56QIS 57O^V 58LZG 59$_O 60BWY 61QBY 62WBY 63TQC 64TWV 65ABY 66>ZY 67!BR 680PO 69B.V 70WXS 71HES 72Y_C 73BUO 74QUO 75MUO 76QZO 77EUO 78V^O 79^UO 80Q0O 81UOO 823_O 832ZO 84QVS 85B^S");
 private static final Map<Integer,String> EXTRA_HERO=recipes("0BFR 1BQY 2YBC 3SYV 4HBV 5T^C 6>OG 7JQG 8B*Y 9A0V 10U+O 11QUO 16T^Y 17WAY 18QIS 190WC 20YWV 21V^C 22HWS 23SOR 242NV 25B*G 26LZG 27&WG 28!BY 29BZC 30T<V 31^UO 323_O 332ZO 34%WY 40U^O 41BUO 42VQO 43E+O 44QZO 45V<O 46UZO 47EUO 48*+O 49dXO 50UWO 51BZO 52VLO 53=+O 54BXO 551CO 56Q0O 57#UO 58+*O 594UO 60ZUO 61A+O 62E3O 630+O 64&UO 65C2O 66IKO 72U^O 73BUO 74VQO 75E+O 76QZO 77V<O 78UZO 79EUO 80*+O 81dXO 82UWO 83BZO 84VLO 85=+O 86BXO 871CO 88Q0O 89#UO 90+*O 914UO 92ZUO 93A+O 94E3O 950+O 96&UO 97C2O 98IKO 104FAR 105BPY 106BIV 107TWC 108O>G 109B=Y 1100PV");
 private static final Map<Integer,String> EXTRA_TALENT=recipes("4MQY 5dAY 6V=Y 7B^Y 8#^Y 9QKY 10APY 11FIY 12SFY 130FY 14BWY 15QBY 16BPY 17ADY 18WAY 19TPY 20W^Y 21WBY 22ZAY 23BIY 24QXY 254BY 260^Y 36MZC 37VZC 38YQC 39E0C 40QZC 410DC 422=C 43YBC 44Y*C 45YPC 46SMC 47SDC 48S2C 49WOC 500FC 51QWC 52YWC 53FYC 54YKC 55VSC 56VOC 57V^C 580^C 68M*V 69VHV 70EWV 71TNV 72EIV 73$PV 74HZV 75BSV 76B^V 77GOV 78QTV 79BWV 80HWV 81T<V 822=V 83THV 84SEV 85SQV 86OPV 87BNV 88Q2V 892*V 900^V 100MWG 101dLG 102TLG 103EPG 104>QG 105>OG 106>EG 107E^G 108>*G 109>PG 110BQG 111JQG 112dQG 113BWG 114B^G 115B0G 116L^G 117LFG 118LWG 119&EG 120&OG 121&WG 1220^G 132MOR 133dTR 134BZR 135BWR 136B=R 137OBR 138BSR 1390=R 140BPR 141B2R 142HWR 143A0R 1440PR 145TOR 146C!R 147!SR 1480WR 149BAR 1500OR 151T<R 152QXR 153Q^R 1540^R 164MUO 165V<O 166UZO 167EUO 168*+O 169dXO 170=ZO 171BZO 172VLO 173=+O 1741CO 175Q0O 176#UO 177+*O 1784UO 179ZUO 180A+O 181E3O 1820+O 183&UO 184C2O 185IKO 1860^O 215%QY 216%2Y 217%!Y 218%0Y");
 private static Map<Integer,String> extra(String p){return isBuff(p)?EXTRA_BUFF:p.endsWith("/hero_icons.png")?EXTRA_HERO:EXTRA_TALENT;}
 private static int pigment(char k){switch(k){case 'R':return 0xd67b72;case 'Y':return 0xd8ad7b;case 'V':return 0xb9a3d8;case 'C':return 0x92bedb;case 'G':return 0xa2c58a;case 'O':return 0xe7d28f;default:return 0xc2cbd0;}}
 static void motif(Graphics2D g,char k,int c){
  switch(k){
   case '_':break;
   case 'C':heart(g,c);break;case 'Q':shield(g,c);break;case 'E':eye(g,c);break;case '*':star(g,c);break;case 'B':blade(g,c);break;case '^':arrow(g,c);break;
   case 'd':poly(g,c,32,5,50,30,55,43,49,54,32,60,15,54,9,43,14,30);break;
   case 'D':{Graphics2D q=(Graphics2D)g.create();q.rotate(Math.PI,32,32);arrow(q,c);q.dispose();break;}
   case 'K':oval(g,c,19,6,26,34);poly(g,c,12,25,52,25,52,56,12,56);line(g,0x29323a,4,32,35,32,45);break;
   case 'M':poly(g,c,7,28,57,28,51,46,41,54,23,54,13,46);line(g,c,4,24,20,20,12,24,6);line(g,c,4,39,20,35,12,39,6);break;
   case 'S':poly(g,c,10,17,20,7,44,7,54,17,54,39,44,45,43,56,21,56,20,45,10,39);oval(g,0x29323a,17,23,11,12);oval(g,0x29323a,36,23,11,12);line(g,0x29323a,3,25,48,25,55);break;
   case 'F':poly(g,c,32,4,43,26,50,18,57,39,48,55,32,60,16,55,7,39,18,20,24,31);poly(g,0xf6e1ab,32,29,42,44,32,55,23,44);break;
   case 'R':line(g,c,7,31,6,31,35,16,51,8,55);line(g,c,5,31,34,46,42,55,56);line(g,c,4,31,25,18,18,9,19);break;
   case 'H':poly(g,c,8,45,15,18,32,5,49,18,56,45,43,58,21,58);poly(g,0x29323a,20,27,32,17,44,27,42,43,32,50,22,43);line(g,0xe5ddd0,3,24,31,40,31);break;
   case 'A':poly(g,c,8,43,17,22,30,15,39,22,35,35,46,36,49,16,58,15,60,33,52,51,34,57,17,55);break;
   case 'L':poly(g,c,8,51,12,24,51,8,56,25,44,47,25,56);line(g,0xe5ddd0,3,10,55,43,21);break;
   case 'U':oval(g,c,19,19,26,26);for(int i=0;i<8;i++){double a=i*Math.PI/4;line(g,c,4,32+(int)(19*Math.cos(a)),32+(int)(19*Math.sin(a)),32+(int)(27*Math.cos(a)),32+(int)(27*Math.sin(a)));}break;
   case 'T':poly(g,c,15,8,36,8,35,32,49,39,57,47,55,56,12,56,10,46,16,33);line(g,0xe5ddd0,3,15,50,53,50);break;
   case 'J':line(g,0x9b8064,7,32,16,32,57);poly(g,c,32,4,48,24,40,24,54,43,10,43,24,24,16,24);break;
   case 'O':oval(g,c,9,9,46,46);oval(g,0x29323a,17,17,30,30);oval(g,c,25,25,14,14);break;
   case 'I':oval(g,c,9,9,46,46);line(g,0x29323a,5,32,16,32,32,45,39);break;
   case 'N':poly(g,c,39,6,23,12,13,27,14,43,27,55,44,57,56,48,38,45,28,32,29,17);break;
   case 'W':line(g,c,5,55,38,50,20,34,9,17,16,9,34,20,49,37,48,46,35,38,25,28,29,29,36);break;
   case '#':poly(g,c,7,53,7,20,18,20,18,9,28,9,28,20,37,20,37,9,48,9,48,20,57,20,57,53);line(g,0x29323a,3,9,35,55,35);break;
   case 'V':poly(g,c,32,5,55,22,49,49,32,59,15,49,9,22);line(g,0x29323a,4,20,40,32,15,44,40,32,33,20,40);break;
   case '+':oval(g,c,21,6,22,25);line(g,c,7,32,28,32,58);line(g,c,7,16,36,48,36);break;
   case 'G':poly(g,c,20,6,44,6,39,19,52,32,56,49,48,57,16,57,8,49,12,32,25,19);line(g,0xe5ddd0,5,22,19,42,19);break;
   case 'Y':line(g,c,8,12,54,47,19);poly(g,0xe5ddd0,48,4,52,13,61,17,52,21,48,30,44,21,35,17,44,13);break;
   case '$':poly(g,c,32,5,55,22,50,45,32,59,14,45,9,22);line(g,0xe5ddd0,3,32,7,23,25,32,56,41,25,32,7);break;
   case '>':line(g,c,6,17,7,39,13,53,32,39,51,17,57);line(g,0xe5ddd0,3,17,7,27,32,17,57);line(g,c,4,7,32,56,32,46,23);break;
   case '!':line(g,c,6,16,7,16,58);poly(g,c,18,8,54,12,44,25,54,37,18,33);break;
   case '0':oval(g,c,9,9,46,46);oval(g,0xe5ddd0,17,17,30,30);oval(g,0x29323a,27,27,10,10);break;
   case '3':oval(g,c,20,6,24,24);oval(g,c,8,32,24,24);oval(g,c,32,32,24,24);break;
   case '2':oval(g,c,11,8,18,18);oval(g,c,35,8,18,18);poly(g,c,8,54,9,34,20,28,30,34,30,54);poly(g,c,34,54,34,34,44,28,55,34,56,54);break;
   case '&':poly(g,c,5,20,25,27,32,8,39,27,59,20,49,40,38,47,32,58,26,47,15,40);break;
   case '%':poly(g,c,9,38,16,23,34,20,48,27,56,39,43,49,18,49);oval(g,c,34,13,12,15);oval(g,0x29323a,45,30,5,5);line(g,c,5,13,42,6,49,8,57,18,57);break;
   case '=':poly(g,c,5,13,30,19,32,53,5,47);poly(g,c,34,19,59,13,59,47,32,53);line(g,0x29323a,3,32,20,32,53);break;
   case '1':poly(g,c,13,28,13,13,20,10,23,29,26,7,33,7,34,27,39,10,46,12,43,30,50,18,56,22,52,43,43,55,25,56);break;
   case '4':line(g,c,5,32,7,32,54,15,55,49,55);line(g,c,5,10,16,54,16);poly(g,c,15,20,5,40,25,40);poly(g,c,49,20,39,40,59,40);break;
   case 'Z':poly(g,c,36,5,12,36,29,36,24,59,54,26,36,26);break;
   case '<':line(g,c,7,55,18,17,18,30,5);line(g,c,7,17,18,30,31);break;
   case 'X':line(g,c,7,12,12,52,52);line(g,c,7,52,12,12,52);break;
   case 'P':line(g,c,8,32,9,32,55);line(g,c,8,9,32,55,32);break;
   case '.':oval(g,c,21,21,22,22);break;
   default:throw new IllegalArgumentException("Unknown motif "+k);
  }
 }
 private static void extraGlyph(Graphics2D g,String p,int id){String s=extra(p).get(id);int c=pigment(s.charAt(2));boolean b=isBuff(p),action=p.endsWith("/hero_icons.png")&&id>=72;
  if(!b&&!action){talentFrame(g,c);}
  Graphics2D q=(Graphics2D)g.create();if(s.charAt(1)=='_'){q.translate(6,6);q.scale(.8125,.8125);motif(q,s.charAt(0),c);}else{q.translate(b?0:5,b?0:5);q.scale(.76,.76);motif(q,s.charAt(0),c);q.dispose();q=(Graphics2D)g.create();// Give the secondary mark its own recessed backing for native-size contrast.
   q.setColor(c(0x171d24));q.fillOval(34,34,25,25);q.setColor(c(0x52636c));q.setStroke(new BasicStroke(1.3f));q.drawOval(34,34,25,25);
   q.translate(33,33);q.scale(.42,.42);motif(q,s.charAt(1),0xf0e9d8);}q.dispose();
 }

 static void talentFrame(Graphics2D g,int accent){
  g.setColor(c(0x171d24));g.fillRoundRect(2,2,60,60,9,9);
  g.setPaint(new GradientPaint(5,5,c(0x3a4750),59,59,c(0x222b34)));g.fillRoundRect(4,4,56,56,7,7);
  g.setColor(c(accent));g.setStroke(new BasicStroke(2.5f));g.drawRoundRect(4,4,56,56,8,8);
  g.setColor(c(AbyssSceneFinish.tone(accent,22)));g.setStroke(new BasicStroke(1.2f));g.drawLine(13,5,50,5);g.drawLine(5,13,5,25);
  g.setColor(c(0x171d24));g.drawLine(13,59,50,59);
 }
 private static void talent(Graphics2D g,int hero,int tier){int accent=CLASS[hero];talentFrame(g,accent);Graphics2D q=(Graphics2D)g.create();q.translate(6,6);q.scale(.8125,.8125);
  switch(hero*4+tier){
   case 0:heart(q,0xcc8276);line(q,0xe3ca96,4,18,43,46,43);break;
   case 1:eye(q,0xc0a482);break;
   case 2:blade(q,0xd4b191);line(q,0xd88861,4,12,14,23,22);break;
   case 3:shield(q,0xbfa283);break;
   case 4:oval(q,0x7dacc8,10,18,44,33);line(q,0xc4e3ec,4,16,19,48,19);star(q,0xa7cfe4);break;
   case 5:poly(q,0x9cbbd1,8,12,30,18,32,53,8,46,8,12);poly(q,0xc4d6e0,32,18,56,12,56,46,32,53);line(q,0x5c7796,3,32,19,32,49);break;
   case 6:star(q,0xa8cde4);line(q,0x85a9cc,3,5,50,19,41);break;
   case 7:shield(q,0x85a9cc);oval(q,0xc9dce6,24,24,16,16);break;
   case 8:poly(q,0xa28bb3,13,25,21,13,43,13,51,25,48,54,16,54);line(q,0xd4c0dc,4,21,15,43,15);break;
   case 9:eye(q,0xb1a1c8);line(q,0x74638e,4,5,42,59,42);break;
   case 10:poly(q,0xb9a7cb,10,25,19,13,30,15,39,10,51,21,53,39,34,53,17,44);line(q,0xdecde5,3,21,22,40,22,47,31);break;
   case 11:shield(q,0x9785b0);poly(q,0x302a40,19,20,45,20,32,46);break;
   case 12:oval(q,0xb2c78a,12,24,24,27);oval(q,0x90ae78,31,18,22,30);line(q,0xa6c68b,3,31,22,40,9,50,8);break;
   case 13:eye(q,0x9aba85);line(q,0x729960,3,8,49,19,56,30,50);break;
   case 14:line(q,0xb2d0a1,5,12,12,40,32,12,52);line(q,0xe4ddbc,3,11,12,11,52);line(q,0xa1b77f,4,16,32,57,32);break;
   case 15:poly(q,0x9cba86,9,48,15,22,51,9,46,39,27,56);line(q,0xd2ddab,4,16,48,45,17);break;
   case 16:poly(q,0xc4a2c3,12,31,24,12,40,12,52,31,44,52,20,52);line(q,0xe7cce3,5,22,31,42,31);break;
   case 17:eye(q,0xc4a2c3);star(q,0xe6c6d9);break;
   case 18:blade(q,0xdbbbd1);line(q,0xe3d2df,4,7,15,19,15);break;
   case 19:shield(q,0xc4a2c3);line(q,0xebd2e3,4,18,42,46,18);break;
   case 20:oval(q,0xd9c38b,13,18,38,36);line(q,0xf3e7be,5,32,9,32,50);line(q,0xf3e7be,4,19,24,45,24);break;
   case 21:eye(q,0xe1cc8c);line(q,0xe7d59e,3,32,5,32,11);break;
   case 22:star(q,0xf0d89c);line(q,0xe6c782,4,9,52,21,41);break;
   case 23:shield(q,0xd7bd7b);star(q,0xf0dca1);break;
  }q.dispose();
 }
}

/** Button and radial surfaces: preserve original alpha, geometry and hue. */
final class ButtonFinishArt {
 static final Set<String> PATHS=Set.of("interfaces/talent_button.png","interfaces/menu_button.png","interfaces/radial_menu.png");
 static boolean supports(String p){return PATHS.contains(p);}
 static BufferedImage render(String p,BufferedImage src){if(!supports(p))throw new IllegalArgumentException(p);return PanelMaterialArt.render(p,src,true);}
}

/** Six independently composed full-body portraits, at the native splash resolution. */
final class HeroPortraitArt {
 static final String[] NAMES={"warrior","mage","rogue","huntress","duelist","cleric"};
 private static final int[][] PALETTES={{0x794b43,0x45323a,0x9e8a73,0x42454a},{0x405e75,0x293848,0x9d947d,0x41494e},{0x695060,0x2b2b35,0x9e8269,0x353c3e},{0x536d58,0x303f3c,0x989d84,0x414848},{0x7d5360,0x392f3d,0xa9a7a5,0x48515b},{0x545e78,0x33394d,0xb6a16e,0x4c4947}};
 static int hero(String p){for(int i=0;i<NAMES.length;i++)if(p.equals("splashes/"+NAMES[i]+".jpg"))return i;return -1;}
 static boolean supports(String p){return hero(p)>=0;}
 static BufferedImage render(String p,BufferedImage source){if(source.getWidth()!=800||source.getHeight()!=450)throw new IllegalArgumentException("native portrait size");int id=hero(p);if(id<0)throw new IllegalArgumentException(p);return render(id);}
 static BufferedImage render(int id){
  int[] p=PALETTES[id];BufferedImage im=new BufferedImage(800,450,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  PortraitStageArt.draw(g,p[0]);
  g.setColor(new Color(8,10,14,115));g.fillOval(311,376,178,28);
  g.translate(306,21);
  switch(id){case 0:warrior(g,p);break;case 1:mage(g,p);break;case 2:rogue(g,p);break;case 3:huntress(g,p);break;case 4:duelist(g,p);break;case 5:cleric(g,p);break;default:throw new IllegalArgumentException("hero");}
  g.dispose();return im;
 }
 private static Color c(int v){return new Color(v);}
 private static int clamp(int x){return Math.max(0,Math.min(255,x));}
 private static int shade(int rgb,int n){return clamp((rgb>>16&255)+n)<<16|clamp((rgb>>8&255)+n)<<8|clamp((rgb&255)+n);}
 private static void plate(Graphics2D g,int a,int b,int... xy){Path2D path=new Path2D.Double();path.moveTo(xy[0],xy[1]);int lo=xy[1],hi=xy[1];for(int i=2;i<xy.length;i+=2){path.lineTo(xy[i],xy[i+1]);lo=Math.min(lo,xy[i+1]);hi=Math.max(hi,xy[i+1]);}path.closePath();g.setPaint(new GradientPaint(0,lo,c(a),35,Math.max(lo+1,hi),c(b)));g.fill(path);
  // Sparse engraved texture, confined to the actual material polygon.
  Graphics2D grain=(Graphics2D)g.create();grain.clip(path);java.awt.Rectangle bounds=path.getBounds();Random rng=new Random(31L*bounds.x+37L*bounds.y+41L*bounds.width+43L*bounds.height+a);
  int count=Math.min(300,Math.max(1,bounds.width*bounds.height/60));for(int j=0;j<count;j++){int x=bounds.x+rng.nextInt(Math.max(1,bounds.width)),y=bounds.y+rng.nextInt(Math.max(1,bounds.height));grain.setColor(j%3==0?new Color(230,216,190,20):new Color(12,17,22,22));grain.fillRect(x,y,1+rng.nextInt(2),1);}
  grain.dispose();g.setColor(c(0x1e2228));g.setStroke(new BasicStroke(1.7f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(path);}
 private static void line(Graphics2D g,int a,float w,int... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);g.setColor(c(a));g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(p);}
 private static void oval(Graphics2D g,int a,int b,int x,int y,int w,int h){g.setPaint(new GradientPaint(x,y,c(a),x+w,y+h,c(b)));g.fillOval(x,y,w,h);g.setColor(c(0x22262b));g.setStroke(new BasicStroke(1.3f));g.drawOval(x,y,w,h);}
 private static void rivet(Graphics2D g,int x,int y,int col){oval(g,col,shade(col,-40),x-2,y-2,5,5);}
 private static void edge(Graphics2D g,int col,int... xy){line(g,shade(col,22),1.2f,xy);}
 private static void boots(Graphics2D g,int[] p,int stance){
  plate(g,p[2],p[3],64,213,94,210,90,258,81,300,75-stance,345,54-stance,346,56,301,60,258);
  plate(g,p[2],p[3],102,210,132,215,132,260,134,300,145+stance,345,122+stance,347,113,302,103,257);
  for(int i=0;i<2;i++){int x=i==0?60-stance/2:119+stance/2;plate(g,shade(p[3],24),p[3],x-4,293,x+20,293,x+20,329,x+27,346,x+24,355,x-10,355,x-13,350,x-5,333);for(int y=305;y<337;y+=9)line(g,p[2],1.2f,x-3,y,x+19,y+2);}
 }
 private static void belt(Graphics2D g,int[] p,int left,int right,int y){plate(g,shade(p[2],-10),0x433832,left,y,right,y-1,right+1,y+13,left-1,y+14);plate(g,0xb9a57a,0x756147,88,y-2,104,y-2,107,y+14,88,y+16);plate(g,0x38352e,0x24272b,92,y+2,101,y+2,101,y+10,92,y+10);for(int x=left+8;x<right-4;x+=12)rivet(g,x,y+7,0xa79a80);}
 private static void hood(Graphics2D g,int[] p,int kind){
  int wide=kind==1?4:0;plate(g,p[0],p[1],55-wide,75,53-wide,43,65,21,91,9,119,21,134+wide,45,128+wide,75,116,94,71,94);
  plate(g,shade(p[0],-16),0x20262d,66,46,74,30,94,22,113,33,124,48,116,77,104,89,82,89,69,76);
  plate(g,0x967867,0x58464b,75,45,94,37,113,45,112,68,104,80,85,80,76,68);
  if(kind==2||kind==3){plate(g,shade(p[1],10),0x252a31,69,56,94,62,119,56,113,81,95,89,77,80);line(g,shade(p[0],24),1.2f,76,69,94,75,111,68);}
  else if(kind==1){plate(g,0x867b70,0x4a4647,77,64,88,69,94,73,102,69,112,64,108,88,94,101,80,87);for(int i=0;i<5;i++)line(g,0x9f9080,.9f,82+i*6,77,87+i*3,92);}else{plate(g,0x6a5246,0x493b3c,79,69,94,74,109,69,103,82,93,85,84,81);}
  line(g,0x353138,3,78,52,87,51);line(g,0x353138,3,101,51,110,52);line(g,kind==1?0x9abdc5:0xb8a17d,1.3f,81,53,86,53);line(g,kind==1?0x9abdc5:0xb8a17d,1.3f,103,53,108,53);edge(g,p[0],57-wide,44,68,24,91,13,116,25,130+wide,45);line(g,p[2],1.1f,65,37,61,62,74,83);line(g,p[2],1.1f,121,37,126,60,115,82);
 }
 private static void face(Graphics2D g,int[] p,boolean duelist){
  plate(g,0xb19a81,0x75584c,72,37,87,25,108,30,119,44,116,68,106,82,91,86,77,73,70,53);plate(g,0x665145,0x332c30,66,41,66,27,83,16,107,18,125,34,120,49,111,40,103,35,86,39,73,54);line(g,0xb4a18c,1.5f,82,43,92,42);line(g,0x3e3336,3,79,52,89,51);line(g,0x3e3336,3,101,51,111,52);line(g,0xc0ad95,1.2f,95,53,92,63,97,64);line(g,0x644d47,2,88,72,102,72);
  if(!duelist){plate(g,0x735d4d,0x433a39,75,61,84,69,96,72,109,65,115,59,110,80,96,90,82,81);for(int x=82;x<=105;x+=5)line(g,0x9c8170,.9f,x,76,x+2,83);}
  else{plate(g,0x554650,0x302b35,69,34,79,20,105,19,119,32,115,39,98,36,82,42);line(g,p[2],1.4f,69,34,82,25,104,25,117,33);}
 }
 private static void arms(Graphics2D g,int[] p,int left,int right,boolean metal){
  plate(g,shade(p[0],10),p[1],50,100,66,102,63,143,left+13,177,left,174,left-4,158,40,127);
  plate(g,shade(p[0],10),p[1],122,102,138,103,149,126,right+5,158,right+2,177,right-13,177,128,143);
  for(int side=0;side<2;side++){int x=side==0?left:right-12;plate(g,metal?p[2]:0x92745e,metal?p[3]:0x4b3b37,x,151,x+16,153,x+19,174,x+9,183,x-2,174);line(g,shade(p[2],20),1.2f,x+2,155,x+14,157);for(int y=161;y<175;y+=5)line(g,p[3],1,x,y,x+16,y+1);}
 }
 private static void coat(Graphics2D g,int[] p,int hem,int width){plate(g,p[0],p[1],57,88,76,80,113,80,132,90,135,182,155+width,hem,128,hem-5,103,hem-27,89,hem-17,40-width,hem,51,194);for(int i=0;i<4;i++){int x=54+i*27;line(g,shade(p[0],-16),1.7f,x,183,x+(i-1)*7,hem-14);edge(g,shade(p[0],-3),x+2,184,x+3+(i-1)*7,hem-16);}}
 private static void torso(Graphics2D g,int[] p,boolean heavy){plate(g,p[2],p[3],55,91,76,82,110,82,134,96,129,141,113,171,94,179,73,171,58,140);for(int i=0;i<3;i++){int y=113+i*18;plate(g,shade(p[2],-i*6),p[3],65,y,94,y-6,124,y,119,y+13,94,y+20,69,y+13);edge(g,p[2],67,y+1,94,y-4,122,y+1);rivet(g,73,y+7,p[2]);rivet(g,116,y+7,p[2]);}if(heavy){plate(g,p[2],p[3],38,97,58,84,73,90,75,109,58,128,37,125,30,112);plate(g,p[2],p[3],115,90,133,84,151,98,155,113,148,127,129,128,114,111);edge(g,p[2],38,100,58,89,71,93);edge(g,p[2],118,93,133,89,149,101);}}
 private static void sword(Graphics2D g,int x,int y,int length,int angle,int gold){Graphics2D q=(Graphics2D)g.create();q.translate(x,y);q.rotate(Math.toRadians(angle));plate(q,0xc6c8c0,0x667078,-7,-length,0,-length-14,7,-length,6,-14,-6,-14);line(q,0xe1dfd3,1.3f,0,-length,0,-18);plate(q,gold,0x51483c,-21,-14,21,-14,17,-6,-17,-6);plate(q,0x886e52,0x49362c,-5,-6,5,-6,5,18,-5,18);for(int z=-3;z<17;z+=5)line(q,0x3b342d,1.5f,-5,z,5,z+2);oval(q,gold,0x51483c,-7,15,14,13);q.dispose();}
 private static void staff(Graphics2D g,int x,int color,boolean cross){plate(g,0x9a7951,0x43332a,x-4,58,x+4,58,x+4,347,x-4,349);for(int y=120;y<310;y+=44)line(g,0xb3a47c,2,x-4,y,x+4,y+2);if(cross){plate(g,0xc3ac78,0x796342,x-5,6,x+5,6,x+5,26,x+23,26,x+23,37,x+5,37,x+5,63,x-5,63,x-5,37,x-23,37,x-23,26,x-5,26);rivet(g,x,32,0xd7c799);}else{plate(g,0x9b947a,0x514a40,x-8,43,x+8,43,x+11,62,x,69,x-11,62);oval(g,color,shade(color,-54),x-14,17,28,30);oval(g,shade(color,44),color,x-7,22,8,10);line(g,0xafa891,2,x-14,41,x-9,49,x+9,49,x+14,41);}}
 private static void warrior(Graphics2D g,int[] p){coat(g,p,329,15);boots(g,p,5);arms(g,p,34,154,true);torso(g,p,true);belt(g,p,58,131,173);plate(g,0x927653,0x503b34,63,188,126,188,119,221,94,237,69,221);face(g,p,false);sword(g,38,192,132,-10,0xb49b77);plate(g,0x8c8272,0x3e4348,128,120,149,111,176,122,175,207,150,233,126,210);plate(g,0x5d6668,0x2e333a,135,127,149,120,169,129,168,202,150,221,133,203);line(g,0xc9ae82,3,150,128,150,210);line(g,0x99846a,2,135,158,166,158);for(int y=132;y<210;y+=18){rivet(g,133,y,p[2]);rivet(g,170,y,p[2]);}}
 private static void mage(Graphics2D g,int[] p){boots(g,p,0);coat(g,p,348,8);plate(g,0x5e8196,0x32424e,73,84,114,84,124,129,111,194,128,315,94,333,61,315,80,193,65,129);line(g,0xc0ab83,2,73,91,89,130,79,192,70,308,94,320,118,308,108,192,101,130,114,91);for(int y=210;y<306;y+=18){line(g,0x819ca5,1.1f,87,y,94,y+5,102,y);}arms(g,p,33,151,false);belt(g,p,58,131,178);staff(g,151,0x8eb3b7,false);hood(g,p,1);plate(g,0x7d6551,0x3f3431,28,166,56,160,63,184,49,201,23,190);line(g,0xb8a786,2,31,168,52,166,57,184);}
 private static void rogue(Graphics2D g,int[] p){coat(g,p,328,9);boots(g,p,1);plate(g,0x695b62,0x33333c,63,87,80,82,110,83,128,99,117,171,94,182,70,172);for(int i=0;i<4;i++)line(g,0xa08b79,1.4f,70+i*11,105,86+i*8,145);arms(g,p,30,157,false);belt(g,p,58,130,172);plate(g,0x8b664f,0x463731,56,185,78,184,81,210,70,220,54,211);hood(g,p,2);sword(g,30,178,55,-37,0x9e896e);sword(g,157,179,51,145,0x9e896e);plate(g,p[0],p[1],62,79,129,76,138,100,117,116,85,108,63,116,47,98);line(g,0x9e7a8a,1.6f,55,96,84,105,118,108,135,98);}
 private static void huntress(Graphics2D g,int[] p){boots(g,p,1);coat(g,p,304,0);plate(g,0x7d8776,0x35463e,64,88,82,80,111,82,127,99,119,165,94,184,69,165);line(g,0xb8aa83,2,65,98,111,166);for(int y=113;y<167;y+=15)line(g,0x5a705e,1.5f,72,y,114,y+2);arms(g,p,30,150,false);belt(g,p,61,128,174);hood(g,p,3);plate(g,0x8a6e4d,0x473b32,135,67,151,65,158,121,139,135);for(int x=140;x<=154;x+=7){line(g,0x8f8873,2,x,41,x+4,91);polyArrow(g,x,42);}Path2D bow=new Path2D.Double();bow.moveTo(27,86);bow.curveTo(-1,133,-1,205,27,257);g.setColor(c(0x352c2a));g.setStroke(new BasicStroke(8));g.draw(bow);g.setColor(c(0xa58a5f));g.setStroke(new BasicStroke(4));g.draw(bow);line(g,0xc3bfaa,1.3f,27,86,32,172,27,257);line(g,0xa59c84,2,15,171,59,155);}
 private static void polyArrow(Graphics2D g,int x,int y){plate(g,0x939c92,0x505c5b,x-3,y,x+3,y,x+5,y+9,x-1,y+8);}
 private static void duelist(Graphics2D g,int[] p){plate(g,p[0],p[1],57,84,80,75,111,80,132,99,147,249,121,284,100,239,72,286,38,263);boots(g,p,0);arms(g,p,34,153,true);torso(g,p,false);belt(g,p,62,128,176);face(g,p,true);plate(g,p[0],p[1],57,90,74,83,100,99,123,101,116,118,92,116,69,106);edge(g,p[0],61,94,91,107,118,108);sword(g,153,177,130,7,0xc6ac86);oval(g,0xc1aa86,0x554c40,139,165,28,16);plate(g,0x89766d,0x443b39,21,156,40,150,47,173,35,188,19,179);}
 private static void cleric(Graphics2D g,int[] p){boots(g,p,0);coat(g,p,352,10);plate(g,0x6c7484,0x353a4b,70,84,117,84,124,139,112,187,129,320,94,339,59,320,77,187,65,139);plate(g,0xada07a,0x5d573f,83,94,105,94,103,288,94,313,84,288);line(g,0xd2c399,2,87,108,87,284,94,304,100,284,100,108);arms(g,p,29,152,true);belt(g,p,61,130,179);staff(g,153,0xb6a16e,true);hood(g,p,0);plate(g,0x8e7957,0x4d4237,16,155,46,150,58,180,51,197,22,201);plate(g,0xc6bc9d,0x8e8063,23,158,44,155,50,178,31,183);line(g,0xbda577,2,28,162,43,160);line(g,0x807354,1,29,168,45,165);line(g,0x807354,1,32,174,47,171);}
}


/** M1: independently authored regional scenes, provisional 400x225 pixel compositions at native 800x450. */
final class RegionalSplashArt {
 static final String[] NAMES={"sewers","prison","caves","city","halls"};
 static final int[][] CENTERS={{180,485},{190,402,400},{340,625,400},{275,485,400},{145,400,400}};
 static int region(String path){for(int i=0;i<NAMES.length;i++)if(path.equals("splashes/"+NAMES[i]+".jpg"))return i;return -1;}
 static boolean supports(String path){return region(path)>=0;}
 static BufferedImage render(String path,BufferedImage source){
  int id=region(path);if(id<0||source.getWidth()!=800||source.getHeight()!=450)throw new IllegalArgumentException("regional splash "+path);
  BufferedImage small=AbyssSceneFinish.render(id);
  BufferedImage out=new BufferedImage(800,450,BufferedImage.TYPE_INT_RGB);Graphics2D h=out.createGraphics();
  h.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);h.drawImage(small,0,0,800,450,null);h.dispose();return out;
 }
}


/** M2 authored side-door profiles, hanging cage and mine ironwork.
 * The native alpha and all unrelated cells are immutable; shared wall join cells stay native.
 * The vertical door leaf is cut between the overhang in the tile above and the current tile.
 */
final class RegionalStructureArt {
 static final int[][] P=AbyssMaterialPalette.DOOR;
 static int region(String path){return RegionalFinishArt.region(path);}
 static boolean door(int t){return t>=208&&t<=223||t>=227&&t<=229;}
 static boolean cage(int r,int t){return r==1&&(t==75||t==131||t==243);}
 static boolean metal(int r,int t){return (r==2||r>=5)&&(t==74||t==75||t==130||t==131||t==242||t==243);}
 static boolean owns(int r,int t){return door(t)||cage(r,t)||metal(r,t);}
 private static int mix(int a,int b,int w){return (((a>>16&255)*(100-w)+(b>>16&255)*w)/100)<<16|(((a>>8&255)*(100-w)+(b>>8&255)*w)/100)<<8|((a&255)*(100-w)+(b&255)*w)/100;}
 private static void rect(Graphics2D g,int c,int x,int y,int w,int h){g.setColor(new Color(c));g.fillRect(x,y,w,h);}
 private static void polygon(Graphics2D g,int c,int... xy){int[] x=new int[xy.length/2],y=new int[x.length];for(int i=0;i<x.length;i++){x[i]=xy[2*i];y[i]=xy[2*i+1];}g.setColor(new Color(c));g.fillPolygon(x,y,x.length);}
 private static void line(Graphics2D g,int c,int w,int... xy){g.setColor(new Color(c));g.setStroke(new BasicStroke(w));for(int i=2;i<xy.length;i+=2)g.drawLine(xy[i-2],xy[i-1],xy[i],xy[i+1]);}
 private static void put(BufferedImage a,int t,int x,int y,int rgb){int ax=t%16*64+x,ay=t/16*64+y,old=a.getRGB(ax,ay);if((old>>>24)!=0)a.setRGB(ax,ay,old&0xff000000|rgb&0xffffff);}
 // state 1 closed, 2 locked, 3 crystal. A narrow edge-on panel, not a frontal leaf.
 static BufferedImage leaf(int r,int state){
  if(state<1||state>3)throw new IllegalArgumentException("state");
  int[] p=P[r];BufferedImage im=new BufferedImage(64,56,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();
  rect(g,0x24272b,0,0,64,56);
  if(state==3){
   polygon(g,0x285161,19,0,44,0,49,35,43,56,20,56,15,35);
   polygon(g,0x8cbbc0,20,0,32,8,27,29,17,37);polygon(g,0x4a8294,32,8,43,0,47,37,35,31);
   polygon(g,0x6a9daa,17,37,27,29,35,31,43,56,20,56);polygon(g,0x345d72,35,31,47,37,43,56);
   line(g,0xb1cbd0,1,32,8,27,29,17,37);line(g,0x9cc3c9,1,27,29,35,31,43,56);
  }else{
   rect(g,p[1],15,0,34,56);
   for(int x=20;x<44;x+=6){rect(g,mix(p[0],p[1],24+(x%3)*15),x,0,5,56);line(g,p[0],1,x,0,x,55);line(g,p[1],1,x+3,4,x+2,15,x+4,27,x+2,43,x+3,55);}
   for(int y:new int[]{11,44}){rect(g,0x282e31,16,y,32,6);rect(g,p[2],17,y+1,30,2);rect(g,mix(p[2],0x293137,48),17,y+3,30,2);for(int x:new int[]{21,42}){rect(g,0x252b30,x,y+2,3,3);rect(g,0xa98c60,x,y+2,1,1);}}
  }
  for(int x:new int[]{17,45}){rect(g,0x293135,x-1,0,4,56);line(g,p[2],1,x,0,x,55);}
  if(state>=2){int edge=state==3?0xc0d4d7:0xd3b67d,shadow=state==3?0x365568:0x735b40;
   line(g,0x22282c,5,27,28,27,23,36,23,36,28);
   line(g,edge,2,27,28,27,23,36,23,36,28);
   polygon(g,shadow,24,28,39,28,42,34,38,41,26,41,22,34);
   line(g,edge,2,24,29,38,29,40,34,37,39,27,39,24,34,24,29);
   rect(g,0x20262b,31,32,3,5);
  }
  g.dispose();return im;
 }
 static BufferedImage cageArt(){
  BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();
  line(g,0x4c555c,4,32,0,32,10,14,21,14,52,22,60,42,60,50,52,50,21,32,10);
  line(g,0xa3a59b,1,32,1,32,10,14,21,14,52,22,60,42,60,50,52,50,21,32,10);
  for(int x:new int[]{22,31,41}){line(g,0x384148,4,x,19,x,55);line(g,0x929e9c,1,x-1,19,x-1,55);}
  for(int y:new int[]{24,43,53}){line(g,0x3e484e,4,14,y,50,y);line(g,0x9ba6a2,1,15,y-1,49,y-1);}
  for(int x:new int[]{14,50})for(int y:new int[]{24,43,53})rect(g,0xb8a991,x-1,y-1,2,2);
  rect(g,0x22292c,28,35,9,10);rect(g,0xbca16d,29,36,7,8);rect(g,0x302a29,31,38,2,4);
  g.dispose();return im;
 }
 static BufferedImage iron(int r,int variant){
  int[] p=P[r];BufferedImage im=new BufferedImage(64,64,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();
  rect(g,mix(p[1],0x141c22,60),0,0,64,64);
  for(int y=0;y<64;y+=16){rect(g,0x29343a,4,y,56,3);rect(g,mix(p[2],0x303a40,45),4,y+1,56,1);}
  for(int x:new int[]{12,44}){rect(g,0x20282e,x-4,0,10,64);rect(g,mix(p[2],0x3c474c,36),x-2,0,6,64);line(g,p[2],1,x-2,0,x-2,63);line(g,0x242d32,1,x+3,0,x+3,63);}
  line(g,0x263239,7,15,13,44,49);line(g,mix(p[2],0x34414b,40),4,15,13,44,49);
  if(variant==0){line(g,0x263239,7,44,13,15,49);line(g,mix(p[2],0x34414b,40),4,44,13,15,49);}
  else {line(g,0x253137,7,15,48,29,35,44,48);line(g,mix(p[2],0x34414b,40),4,15,48,29,35,44,48);}
  for(int x:new int[]{12,44})for(int y:new int[]{10,30,51}){rect(g,0x242c31,x-3,y-3,6,6);rect(g,p[2],x-1,y-1,2,2);}
  g.dispose();return im;
 }
 static void install(String path,BufferedImage a){
  int r=region(path);if(a.getWidth()!=1024||a.getHeight()!=1024)throw new IllegalArgumentException("atlas size");
  // Four wall-neighbour variants share the same door artwork. Never repaint the masonry below y=32.
  for(int state=0;state<4;state++){
   BufferedImage panel=state==0?null:leaf(r,state);
   for(int v=0;v<4;v++){int t=208+4*state+v;
    for(int y=0;y<20;y++)for(int x=12;x<52;x++)if(state!=0)put(a,t,x,y,panel.getRGB(x,y+36));
    // Threshold exists for every state, including open; no opaque pixels added in the passage.
    for(int y=20;y<32;y++)for(int x=20;x<44;x++){int c=y==20||y==30?P[r][2]:y==21||y==31?0x343b3c:mix(P[r][1],P[r][2],48+(x%5)*3);put(a,t,x,y,c);}
   }
   if(state!=0)for(int y=28;y<64;y++)for(int x=12;x<52;x++)put(a,226+state,x,y,panel.getRGB(x,y-28));
  }
  if(r==1){BufferedImage im=cageArt();
   for(int t:new int[]{75,131,243})for(int y=0;y<64;y++)for(int x=10;x<54;x++){
    int sy=t==75?y:t==131?y+24:y-40;if(sy<0||sy>=64)continue;
    int c=im.getRGB(x,sy);
    if((c>>>24)!=0)put(a,t,x,y,c);
    else if(t!=243&&x>=12&&x<52&&sy>=7&&sy<62)put(a,t,x,y,0x121417);
   }
   // The upper hanging chain is native-shaped. Preserve transparency, brighten only its authored link faces.
   for(int y=16;y<40;y++)for(int x=26;x<38;x++)put(a,243,x,y,(y%8<3)?0x9ca5a0:0x525d61);
  }
  if(r==2||r>=5)for(int v=0;v<2;v++){BufferedImage im=iron(r,v);
   for(int t:new int[]{74+v,130+v,242+v})for(int y=4;y<60;y++)for(int x=4;x<60;x++){
    // Upper masks retain their original two supports and silhouette; the main tile retains border joins.
    int sy=t>=242?Math.floorMod(y+16,64):y;
    put(a,t,x,y,im.getRGB(x,sy));
   }
  }
 }
}

/* SPDX-License-Identifier: GPL-3.0-or-later */
/** Provisional, original title scenery. Logical frame coordinates remain those of TitleBackground. */
final class TitleSceneryArt {
 static final String[] NAMES={"archs","back_clusters","front_small","mid_mixed"};
 // atlas width, atlas height, logical frame width, logical frame height, selected frames
 static final int[][] SPEC={{1024,256,333,100,6},{512,512,450,250,2},{1024,512,112,116,20},{2048,1024,273,242,24}};
 static int index(String p){for(int i=0;i<NAMES.length;i++)if(p.equals("splashes/title/"+NAMES[i]+".png"))return i;return -1;}
 static boolean supports(String p){return index(p)>=0;}
 static final int INK=0x171d24,STONE=0x4b5961,LIGHT=0x89979b,DARK=0x2d3943,BRONZE=0xa98c60,WOOD=0x59483b;
 static void rect(Graphics2D g,int c,int x,int y,int w,int h){g.setColor(new Color(c));g.fillRect(x,y,w,h);}
 static void poly(Graphics2D g,int c,int... p){g.setColor(new Color(c));int[] x=new int[p.length/2],y=x.clone();for(int i=0;i<x.length;i++){x[i]=p[i*2];y[i]=p[i*2+1];}g.fillPolygon(x,y,x.length);}
 static void line(Graphics2D g,int c,int x,int y,int x2,int y2){g.setColor(new Color(c));g.drawLine(x,y,x2,y2);}
 static int tone(int rgb,int d){return Math.max(0,Math.min(255,(rgb>>16&255)+d))<<16|Math.max(0,Math.min(255,(rgb>>8&255)+d))<<8|Math.max(0,Math.min(255,(rgb&255)+d));}
 static void block(Graphics2D g,int x,int y,int w,int h,int c,int d){rect(g,INK,x,y,w,h);rect(g,tone(c,d),x+1,y+1,w-2,h-2);line(g,tone(c,d+20),x+1,y+1,x+w-2,y+1);line(g,tone(c,d-15),x+w-2,y+2,x+w-2,y+h-2);if(w>12&&h>8){line(g,tone(c,d-10),x+w/2,y+3,x+w/2-3,y+6);line(g,tone(c,d+9),x+2,y+h-3,x+w/3,y+h-3);line(g,tone(c,d-8),x+w-4,y+4,x+w-4,y+h-4);}}
 static void arch(Graphics2D g,int w,int h,int id){
  Random rand=new Random(1221+id);
  // Common cornice and sill in the overlap zones: all six frames share their boundaries.
  rect(g,INK,0,0,w,9);rect(g,DARK,0,2,w,5);rect(g,LIGHT,0,6,w,1);rect(g,tone(DARK,15),0,3,w,1);
  rect(g,INK,0,h-9,w,9);rect(g,DARK,0,h-8,w,6);rect(g,STONE,0,h-8,w,1);
  for(int x=11;x<w-10;x+=17)line(g,INK,x,h-7,x,h-3);
  int bays=3+(id%2),span=(w-20)/bays;
  for(int i=0;i<bays;i++){
   int cx=10+span*i+span/2,rx=span/2-5,peak=14+(id+i)%4*2,foot=h-10;
   // Voussoirs laid around a pointed arch; leave the opening transparent.
   for(int j=0;j<8;j++){
    double a=Math.PI+j*Math.PI/8,b=Math.PI+(j+1)*Math.PI/8;
    int x1=cx+(int)(rx*Math.cos(a)),x2=cx+(int)(rx*Math.cos(b));
    int y1=peak+26+(int)(26*Math.sin(a)),y2=peak+26+(int)(26*Math.sin(b));
    int x3=cx+(int)((rx-9)*Math.cos(b)),x4=cx+(int)((rx-9)*Math.cos(a));
    int y3=peak+26+(int)(17*Math.sin(b)),y4=peak+26+(int)(17*Math.sin(a));
    if(id>=3&&i==(id-3)%bays&&j==2)continue;
    poly(g,tone(STONE,rand.nextInt(19)-9),x1,y1,x2,y2,x3,y3,x4,y4);line(g,INK,x1,y1,x4,y4);line(g,LIGHT,x1,y1,x2,y2);line(g,DARK,x3,y3,x4,y4);
   }
   for(int y=peak+26;y<foot;y+=10){
    int hh=Math.min(10,foot-y);
    if(id<3||i!=(id-3)%bays||y>peak+43)block(g,cx-rx,y,10,hh,STONE,rand.nextInt(15)-7);
    block(g,cx+rx-10,y,10,hh,STONE,rand.nextInt(15)-7);
   }
   if((id+i)%3==0){rect(g,BRONZE,cx-3,9,6,9);line(g,LIGHT,cx-3,9,cx+2,9);}
  }
 }
 static void shard(Graphics2D g,int x,int y,int s,int id){
  poly(g,INK,x,y+s/4,x+s/3,y,x+s,y+s/5,x+s*4/5,y+s,x+s/5,y+s*4/5);
  poly(g,tone(STONE,id%9-4),x+2,y+s/4,x+s/3,y+2,x+s-2,y+s/5,x+s*3/5,y+s/2);
  poly(g,DARK,x+2,y+s/4,x+s*3/5,y+s/2,x+s*4/5-2,y+s-2,x+s/5,y+s*4/5-2);
  line(g,LIGHT,x+s/3,y+2,x+s-3,y+s/5);
 }
 static void cluster(Graphics2D g,int w,int h,int id){
  Random rand=new Random(2112+id);for(int k=0;k<15;k++){int s=5+rand.nextInt(18);shard(g,12+rand.nextInt(w-s-24),12+rand.nextInt(h-s-24),s,k+id);}
 }
 static void barrel(Graphics2D g,int x,int y,int w,int h,int id){
  poly(g,INK,x+8,y,x+w-8,y,x+w,y+12,x+w,y+h-12,x+w-8,y+h,x+8,y+h,x,y+h-12,x,y+12);
  for(int j=4;j<w-3;j+=6)rect(g,tone(WOOD,j<w/3?16:j>w*2/3?-12:0),x+j,y+8,5,h-16);
  for(int k:new int[]{h/4,h*3/4}){rect(g,DARK,x+2,y+k,w-4,5);line(g,LIGHT,x+2,y+k,x+w-3,y+k);}
  g.setColor(new Color(BRONZE));g.drawOval(x+6,y+1,w-12,11);line(g,INK,x+12,y+5,x+w-12,y+5);
  if(id%3==2)rect(g,BRONZE,x+w/2-3,y+h/2-3,6,6);
 }
 static void chest(Graphics2D g,int x,int y,int w,int h,int id){
  poly(g,INK,x,y+10,x+10,y,x+w-10,y,x+w,y+10,x+w,y+h,x,y+h);
  rect(g,WOOD,x+3,y+14,w-6,h-17);rect(g,tone(WOOD,20),x+5,y+5,w-10,8);
  for(int p=8;p<w-6;p+=9){line(g,tone(WOOD,-15),x+p,y+15,x+p,y+h-4);line(g,tone(WOOD,13),x+p+1,y+15,x+p+1,y+h-6);}
  for(int p:new int[]{5,w-10}){rect(g,BRONZE,x+p,y+3,4,h-6);line(g,LIGHT,x+p,y+3,x+p,y+h-4);}
  rect(g,BRONZE,x+w/2-6,y+12,12,10);rect(g,INK,x+w/2-1,y+15,2,4);
  if(id%3==2){rect(g,INK,x+3,y+3,w-6,9);line(g,BRONZE,x+3,y+2,x+w-4,y+2);}
 }
 static void wood(Graphics2D g,int x,int y,int w,int h,int id){
  int slant=id%2==0?1:-1;for(int j=0;j<3+id%3;j++){
   int dx=j*7,dy=j*9;poly(g,INK,x+dx,y+dy,x+w+dx,y+dy+slant*7,x+w+dx,y+dy+slant*7+h,x+dx,y+dy+h);
   poly(g,tone(WOOD,j*4-7),x+dx+2,y+dy+2,x+w+dx-2,y+dy+slant*7+2,x+w+dx-2,y+dy+slant*7+h-2,x+dx+2,y+dy+h-2);
   line(g,tone(WOOD,20),x+dx+2,y+dy+2,x+w+dx-2,y+dy+slant*7+2);
   rect(g,BRONZE,x+dx+5,y+dy+3,2,2);
  }
 }
 static void small(Graphics2D g,int id){
  if(id<6){for(int k=0;k<3+id%3;k++)shard(g,17+(k%3)*25,35+(k/3)*25,22+id%3*3,k+id);}
  else if(id<9)barrel(g,31,29,50,59,id);
  else if(id<12)chest(g,16,39,80,40,id);
  else if(id<16)wood(g,13,31,56,11,id);
  else{wood(g,12,32,55,8,id);if(id%2==1)shard(g,76,76,14,id);}
 }
 static void wall(Graphics2D g,int x,int y,int w,int h,int id,boolean door){
  int gap=door?Math.max(18,w/4):0;Random rand=new Random(831+id);
  for(int j=0;j<h/12;j++)for(int k=0;k<w/20;k++){
   int xx=x+k*20+(j%2)*5,yy=y+j*12;
   if(gap>0&&Math.abs(xx+10-x-w/2)<gap/2+6&&yy>y+h/4)continue;
   if(id>=12&&j<(id+k)%4)continue;
   block(g,xx,yy,20,12,STONE,rand.nextInt(25)-12);
  }
  if(door){int cx=x+w/2;rect(g,DARK,cx-gap/2-5,y+h/4,5,h-h/4);rect(g,LIGHT,cx+gap/2,y+h/4,4,h-h/4);rect(g,BRONZE,cx-7,y+h/4-5,14,5);}
  rect(g,DARK,x-3,y+h,w+8,7);line(g,LIGHT,x-3,y+h,x+w+4,y+h);
 }
 static void mid(Graphics2D g,int id){
  if(id<2){for(int k=0;k<5;k++)shard(g,37+k*36,96+(k%2)*24,38+id*8,id+k);}
  else if(id<6){wood(g,39,82,132,17,id);wood(g,62,132,109,14,id+3);}
  else if(id<12){wall(g,39,47,180,132,id,id>=8);if(id>=10)wall(g,130,80,100,96,id+2,false);}
  else if(id<20){wall(g,48,53,160,120,id,false);for(int k=0;k<3;k++)shard(g,37+k*56,178-k%2*13,33,id+k);}
  else if(id<22){wall(g,63,38,140,144,id,true);rect(g,INK,60,182,148,7);line(g,LIGHT,60,182,207,182);}
  else{for(int k=0;k<2;k++){int x=73+k*90;rect(g,INK,x,42,30,162);rect(g,STONE,x+4,48,22,148);rect(g,DARK,x+20,48,6,148);for(int y=55;y<190;y+=16)line(g,INK,x+4,y,x+25,y);rect(g,BRONZE,x,61,30,7);rect(g,BRONZE,x,173,30,7);if(id==23)line(g,LIGHT,x+7,65,x+19,170);}}
 }
 static BufferedImage frame(int kind,int id){
  int[] s=SPEC[kind];BufferedImage f=new BufferedImage(s[2],s[3],BufferedImage.TYPE_INT_ARGB);Graphics2D g=f.createGraphics();
  if(kind==0)arch(g,s[2],s[3],id);else if(kind==1)cluster(g,s[2],s[3],id);else if(kind==2)small(g,id);else mid(g,id);
  g.dispose();
  // Subtle deterministic hand-grain; never adds opacity. Arch edges are left unmodified for overlaps.
  for(int y=0;y<s[3];y++)for(int x=0;x<s[2];x++){int c=f.getRGB(x,y);if((c>>>24)==0||kind==0&&(x<10||x>=s[2]-10||y<9||y>=s[3]-9))continue;
   int n=Math.floorMod(x*73+y*131+(x*y)*17+id*19+kind*11,9)-4;f.setRGB(x,y,0xff000000|tone(c,n));}
  return f;
 }
 static BufferedImage render(String path,BufferedImage source){
  int kind=index(path);if(kind<0)throw new IllegalArgumentException(path);int[] s=SPEC[kind];
  if(source.getWidth()!=s[0]||source.getHeight()!=s[1])throw new IllegalArgumentException("Unexpected title atlas dimensions: "+path);
  BufferedImage result=new BufferedImage(s[0],s[1],BufferedImage.TYPE_INT_ARGB);
  result.setRGB(0,0,s[0],s[1],source.getRGB(0,0,s[0],s[1],null,0,s[0]),0,s[0]);
  int cols=s[0]/s[2];
  for(int id=0;id<s[4];id++){BufferedImage f=frame(kind,id);result.setRGB((id%cols)*s[2],(id/cols)*s[3],s[2],s[3],f.getRGB(0,0,s[2],s[3],null,0,s[2]),0,s[2]);}
  return result;
 }
}

/* SPDX-License-Identifier: GPL-3.0-or-later */
/** Identity lettering and historical changelog graphics must remain their original artwork. */
final class RetainedInterfaceArt {
 static boolean supports(String p){return p.equals("interfaces/abyss_banners.png")||p.equals("interfaces/change_icons.png");}
 static String status(String p){if(!supports(p))throw new IllegalArgumentException(p);return p.equals("interfaces/abyss_banners.png")?"retained_identity_art":"retained_historical_art";}
 static BufferedImage render(String p,BufferedImage src){
  if(!supports(p))throw new IllegalArgumentException(p);
  BufferedImage result=new BufferedImage(src.getWidth(),src.getHeight(),BufferedImage.TYPE_INT_ARGB);
  result.setRGB(0,0,src.getWidth(),src.getHeight(),src.getRGB(0,0,src.getWidth(),src.getHeight(),null,0,src.getWidth()),0,src.getWidth());return result;
 }
}

/* SPDX-License-Identifier: GPL-3.0-or-later */
/** M3c2: original UI scenery, achievement medals and result lettering, native UVs. */
final class InterfaceDecorationArt {
 static final Set<String> PATHS=Set.of("interfaces/arcs1.png","interfaces/arcs2.png","interfaces/badges.png","interfaces/locked_badge.png","interfaces/surface.png","interfaces/banners.png");
 static final String FR="interfaces/abyss_result_fr.png";
 static final Map<Integer,String> BADGES=new TreeMap<>();
 static {for(String t:"1Y_0 2H_0 3>_0 4B_0 5+_0 6SB1 7SB2 8$_1 9$_2 10B^1 11^_1 12A_1 13M_1 14V_1 15S!1 16B=1 17SF0 18Sd0 19SW0 20SM0 21SD0 22=_1 23G_1 24*_1 32SX0 33S$0 34SB3 35SB4 36$_3 37$_4 38B^2 39B^3 40^_2 41^_3 42A_2 43A_3 44M_2 45M_3 46V_2 47V_3 48S!2 49S!3 50d=0 51SY0 52S+0 53S!0 54S20 55=_2 56G_2 57*_2 64V!0 65WB0 66BS0 67GP0 68BP0 69SB5 70$_5 71B^4 72^_4 73A_4 74A_5 75M_4 76M_5 77V_4 78V_5 79S!4 80S*0 81SV0 82$_0 83!S1 84!S2 85=_3 86G_3 87*_3 963P0 97B^5 98^_5 99U_0 100$W0 101U$0 102H=0 103$20 104S30 105S2B 106!S3 107!S4 108=_4 109G_4 110*_4 111!_1 120^U0 121%*0 122!S5 123=_5 124G_5 125*_5 126!_2 127!_3".split(" ")){int j=t.length()-3;BADGES.put(Integer.parseInt(t.substring(0,j)),t.substring(j));}}
 static boolean supports(String p){return PATHS.contains(p);}
 static int[] pix(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
 static BufferedImage scaled(BufferedImage s){BufferedImage b=new BufferedImage(s.getWidth()*4,s.getHeight()*4,BufferedImage.TYPE_INT_ARGB);for(int y=0;y<b.getHeight();y++)for(int x=0;x<b.getWidth();x++)b.setRGB(x,y,s.getRGB(x/4,y/4));return b;}
 static Graphics2D area(BufferedImage b,int x,int y,int w,int h){Graphics2D g=b.createGraphics();g.clipRect(x*4,y*4,w*4,h*4);g.setComposite(AlphaComposite.Clear);g.fillRect(x*4,y*4,w*4,h*4);g.setComposite(AlphaComposite.SrcOver);g.translate(x*4,y*4);return g;}
 static void box(Graphics2D g,int c,int x,int y,int w,int h){g.setColor(new Color(c));g.fillRect(x,y,w,h);}
 static void poly(Graphics2D g,int c,int... xy){int[] x=new int[xy.length/2],y=x.clone();for(int i=0;i<x.length;i++){x[i]=xy[2*i];y[i]=xy[2*i+1];}g.setColor(new Color(c));g.fillPolygon(x,y,x.length);}
 static int shade(int c,int d){return Math.max(0,Math.min(255,(c>>16&255)+d))<<16|Math.max(0,Math.min(255,(c>>8&255)+d))<<8|Math.max(0,Math.min(255,(c&255)+d));}
 static int tier(int id){return id<32?0:id<64?1:id<96?2:id<120?3:4;}
 static final int[] METAL={0xa98c60,0xb7c5c7,0xd7b778,0xb2c5e0,0x88d7da};
 static BufferedImage badge(int id,boolean locked){
  BufferedImage b=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=b.createGraphics();
  int metal=locked?0x67717d:METAL[tier(id)];
  poly(g,0x171d24,13,2,51,2,62,13,62,51,51,62,13,62,2,51,2,13);
  poly(g,metal,14,5,50,5,59,14,59,50,50,59,14,59,5,50,5,14);
  poly(g,shade(metal,-70),15,9,49,9,55,15,55,49,49,55,15,55,9,49,9,15);
  poly(g,0x27323b,16,12,48,12,52,16,52,47,47,52,17,52,12,47,12,16);
  box(g,shade(metal,30),14,5,36,2);box(g,shade(metal,-35),14,57,36,2);
  // Inset corner studs, restrained tier-specific highlight.
  for(int x:new int[]{8,53})for(int y:new int[]{13,48}){box(g,shade(metal,-55),x,y,3,3);box(g,shade(metal,22),x,y,1,1);}
  if(locked){Graphics2D q=(Graphics2D)g.create();q.translate(11,11);q.scale(.65,.65);StatusTalentArt.motif(q,'K',0x87919b);q.dispose();}
  else{
   String s=BADGES.get(id);if(s==null)throw new IllegalArgumentException("Badge "+id);
   int rank=s.charAt(2)>='0'&&s.charAt(2)<='9'?s.charAt(2)-'0':0;
   Graphics2D q=(Graphics2D)g.create();q.translate(12,10);q.scale(.60,.60);StatusTalentArt.motif(q,s.charAt(0),shade(metal,24));q.dispose();
   if(s.charAt(1)!='_'){q=(Graphics2D)g.create();q.setColor(new Color(0x171d24));q.fillOval(34,28,21,21);q.translate(34,28);q.scale(.34,.34);StatusTalentArt.motif(q,s.charAt(1),0xf0e3c4);q.dispose();}
   if(rank>0)for(int i=0;i<rank;i++)box(g,shade(metal,32),32-rank*3+i*6,49,4,3);
   if(s.charAt(2)=='B')box(g,0xf0e3c4,12,48,8,4);
  }
  g.dispose();return b;
 }
 static BufferedImage arcs(BufferedImage src,boolean front){
  int w=src.getWidth()*4,h=src.getHeight()*4;BufferedImage b=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
  int period=w/2;for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   int u=x%period,dx=Math.min(u,period-1-u),v=y%h,cy=Math.min(v,h-1-v),radius=period/2-6;
   int t=front?0x303841:0x202830;boolean pillar=dx<8,beam=cy<5;
   // Paired arches have the same repeating cross section on opposite boundaries.
   int xx=Math.abs(u-period/2),top=h/5;boolean arch=v>=top&&v<top+radius&&Math.abs(xx*xx+(v-top)*(v-top)-radius*radius)<radius*8;
   if(pillar||beam||arch)t=front?0x465059:0x2d3941;
   if((pillar||arch)&&Math.floorMod(v,16)<2)t=shade(t,-9);
   if(beam)t=shade(t,cy==2?7:-3);
   int a=src.getRGB(x/4,y/4)>>>24;b.setRGB(x,y,a<<24|t);
  }return b;
 }
 static void surface(BufferedImage b){
  Graphics2D g=area(b,0,0,88,125);
  // Angular engraved frame with a clear interior. Draw the four sides rather than filtering the old art.
  g.scale(4,4);
  int[] outer={9,5,79,5,88,14,88,116,79,125,9,125,0,116,0,14};
  poly(g,0x27303a,outer);
  poly(g,0x9ca6aa,10,7,78,7,85,14,85,115,78,122,10,122,3,115,3,14);
  poly(g,0x555e65,10,9,78,9,83,15,83,114,77,120,11,120,5,114,5,15);
  g.setComposite(AlphaComposite.Clear);poly(g,0,11,10,77,10,83,16,83,113,77,119,11,119,5,113,5,16);g.setComposite(AlphaComposite.SrcOver);
  poly(g,0xb39c68,44,0,52,6,44,14,36,6);poly(g,0x527a83,44,3,48,6,44,10,40,6);
  for(int y:new int[]{21,103})for(int x:new int[]{1,84})box(g,0xb39c68,x,y,3,4);
  g.dispose();
  int[] ys={0,20,42},ws={49,49,50},hs={20,22,18};
  for(int i=0;i<3;i++){g=area(b,88,ys[i],ws[i],hs[i]);g.scale(4,4);
   int h=hs[i],w=ws[i];poly(g,0x8796a2,2,h-4,9,h-7,14,h-13,22,h-14,28,2+i,36,5,40,h-8,47,h-5,w-1,h-2,5,h-2);
   poly(g,0xc0cbd0,6,h-5,14,h-8,20,h-14,25,h-10,30,4+i,36,7,39,h-5,44,h-4);
   poly(g,0xe2e4dd,16,h-10,21,h-13,26,h-10,30,5+i,34,8,36,h-6,29,h-7);g.dispose();
  }
  for(int i=0;i<4;i++){g=area(b,88+16*i,60,16,14);g.scale(4,4);Random r=new Random(511+i);
   for(int x=0;x<16;x+=2){int h=4+r.nextInt(9);poly(g,0x546347,x,14,x+1,14-h,x+2,14);poly(g,0x7d9261,x+1,14,x+2,14-h/2,x+3,14);}g.dispose();}
  g=area(b,88,74,16,22);g.scale(4,4);poly(g,0x303c45,1,21,2,4,5,1,11,1,14,4,15,21);poly(g,0x7d8788,3,19,4,5,6,3,10,3,12,5,13,19);box(g,0x313a40,7,6,2,10);box(g,0x313a40,5,9,6,2);box(g,0xa8ad9f,3,19,10,1);g.dispose();
 }
 // Bitmap letters: deterministic without relying on fonts installed on CI.
 static final String LETTERS="ABCEÉFGILMNOPRSTUVY ";
 static final String[] GLYPHS={
 "01110/10001/10001/11111/10001/10001/10001","11110/10001/10001/11110/10001/10001/11110","01111/10000/10000/10000/10000/10000/01111",
 "11111/10000/10000/11110/10000/10000/11111","00100/01000/11111/10000/11110/10000/11111",
 "11111/10000/10000/11110/10000/10000/10000","01111/10000/10000/10111/10001/10001/01111","11111/00100/00100/00100/00100/00100/11111",
 "10000/10000/10000/10000/10000/10000/11111","10001/11011/10101/10101/10001/10001/10001","10001/11001/10101/10011/10001/10001/10001","01110/10001/10001/10001/10001/10001/01110",
 "11110/10001/10001/11110/10000/10000/10000","11110/10001/10001/11110/10100/10010/10001","01111/10000/10000/01110/00001/00001/11110",
 "11111/00100/00100/00100/00100/00100/00100","10001/10001/10001/10001/10001/10001/01110","10001/10001/10001/10001/10001/01010/00100","10001/10001/01010/00100/00100/00100/00100",
 "00000/00000/00000/00000/00000/00000/00000"};
 static void words(Graphics2D g,String s,int w,int top,int scale,int metal){
  int x=(w-(s.length()*6-1)*scale)/2;
  for(char ch:s.toCharArray()){int i=LETTERS.indexOf(ch);if(i<0)throw new IllegalArgumentException("Missing letter "+ch);String[] rows=GLYPHS[i].split("/");
   for(int y=0;y<7;y++)for(int u=0;u<5;u++)if(rows[y].charAt(u)=='1'){box(g,0x23252b,x+u*scale-1,top+y*scale-1,scale+2,scale+2);}
   for(int y=0;y<7;y++)for(int u=0;u<5;u++)if(rows[y].charAt(u)=='1'){box(g,shade(metal,8-y*2),x+u*scale,top+y*scale,scale,scale);}
   x+=6*scale;
  }
 }
 static BufferedImage result(BufferedImage src,boolean french){
  BufferedImage b=scaled(src);Graphics2D g=area(b,0,157,127,68);g.scale(4,4);
  int m=0xd4b982;
  poly(g,0x41515d,63,2,67,8,65,58,63,66,61,58,59,8);
  box(g,0xb9c6c8,63,7,1,51);box(g,0xb29b70,54,51,19,3);
  words(g,"BOSS",127,17,2,m);words(g,french?"VAINCU":"SLAIN",127,34,2,m);g.dispose();
  g=area(b,128,157,128,35);g.scale(4,4);
  if(french){words(g,"PARTIE",128,1,2,0xd69b90);words(g,"TERMINÉE",128,17,2,0xd69b90);}
  else words(g,"GAME OVER",128,10,2,0xd69b90);g.dispose();return b;
 }
 static BufferedImage render(String p,BufferedImage src){
  if(p.endsWith("/arcs1.png")||p.endsWith("/arcs2.png"))return arcs(src,p.endsWith("/arcs2.png"));
  if(p.endsWith("/banners.png"))return result(src,false);
  if(p.endsWith("/locked_badge.png"))return badge(0,true);
  BufferedImage b=scaled(src);
  if(p.endsWith("/badges.png")){for(int id:BADGES.keySet())b.setRGB(id%8*64,id/8*64,64,64,pix(badge(id,false)),0,64);}
  else if(p.endsWith("/surface.png"))surface(b);
  else throw new IllegalArgumentException(p);return b;
 }
 static void installFrench(Path dest,BufferedImage src)throws IOException{
  BufferedImage hd=result(src,true),logical=new BufferedImage(src.getWidth(),src.getHeight(),BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<logical.getHeight();y++)for(int x=0;x<logical.getWidth();x++)logical.setRGB(x,y,hd.getRGB(4*x+2,4*y+2));
  Path p=dest.resolve(FR),q=dest.resolve("abyss_hd").resolve(FR+".png");Files.createDirectories(p.getParent());Files.createDirectories(q.getParent());
  if(!ImageIO.write(logical,"png",p.toFile())||!ImageIO.write(hd,"png",q.toFile()))throw new IOException("French result art");
 }
}

/* SPDX-License-Identifier: GPL-3.0-or-later */
/** Native functional UI geometry is retained on purpose: nine-patch margins, bars,
 * notches, numbers, quick slots and hit targets must not move. Neutral materials
 * use independently specified slate and engraved metal palettes per role. */
final class PanelMaterialArt {
 // x,y,width,height,edge margin. These are native consumer rectangles, not hitboxes.
 static final int[][] CHROME={{0,0,20,20,6},{86,0,22,22,7},{20,0,9,9,4},{20,9,9,9,4},{29,9,9,9,4},{29,0,9,9,4},{38,0,6,6,2},{38,6,6,6,2},{22,18,16,14,3},{0,32,32,32,13},{32,32,32,32,5},{64,0,20,20,6},{65,22,8,13,3},{75,22,8,13,3}};
 static final int[][] STATUS={{0,0,82,38,5},{90,0,12,9,2},{0,64,41,39,4}};
 static final int[][] MENU={{1,0,31,21,3},{1,22,6,8,2}};
 static final int[][] TOOL={{0,0,24,26,2},{24,0,20,26,2},{44,0,20,26,2},{64,0,22,24,2},{86,0,20,24,2},{106,0,19,24,2},{125,0,25,24,2}};
 static final int[][] BOSS={{0,0,64,16,2},{0,16,128,30,3}};
 static final int[][] TALENT={{0,0,20,26,3},{20,0,20,26,3},{40,0,20,26,3},{60,0,20,26,3},{80,0,20,26,3}};
 static final int[][] BUTTON={{2,2,13,11,2},{17,2,12,11,2}};
 static final int[][] RADIAL={{0,0,200,200,2},{200,0,140,140,2},{340,0,120,120,2},{340,120,90,90,2}};
 static final int[][][] RECTS={CHROME,STATUS,MENU,TOOL,BOSS,TALENT,BUTTON,RADIAL};
 static final String[] NAMES={"chrome","status_pane","menu_pane","toolbar","boss_hp","talent_button","menu_button","radial_menu"};
 // ink, interior, raised, rim: material values, not multipliers of the source palette.
 static final int[][] PALETTES={{0x171d24,0x303943,0x52636c,0x9ba9ad},{0x171d24,0x28343d,0x52636c,0x91a3a6},{0x171d24,0x303943,0x52636c,0xa2a79c},{0x202730,0x36434d,0x60727a,0x9caaa8},{0x241d26,0x38313b,0x65535a,0xa18b84},{0x171d24,0x303943,0x52636c,0xa0a99e},{0x20242a,0x36434d,0x606d74,0xa7a08e},{0x171d24,0x303943,0x52636c,0x899b9f}};
 static int index(String p){for(int i=0;i<NAMES.length;i++)if(p.equals("interfaces/"+NAMES[i]+".png"))return i;throw new IllegalArgumentException(p);}
 static int[] rect(int k,int x,int y){for(int[] r:RECTS[k])if(x>=r[0]&&y>=r[1]&&x<r[0]+r[2]&&y<r[1]+r[3])return r;return null;}
 static int mix(int a,int b,int n,int d){return (((a>>16&255)*(d-n)+(b>>16&255)*n)/d)<<16|(((a>>8&255)*(d-n)+(b>>8&255)*n)/d)<<8|((a&255)*(d-n)+(b&255)*n)/d;}
 static int shade(int c,int d){return Math.max(0,Math.min(255,(c>>16&255)+d))<<16|Math.max(0,Math.min(255,(c>>8&255)+d))<<8|Math.max(0,Math.min(255,(c&255)+d));}
 static boolean protect(int c,boolean button){int r=c>>16&255,g=c>>8&255,b=c&255,max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));return button?c>>>24!=255||max-min>25||max<32||max>180:InterfaceSurfaceArt.protectedColor(c);}
 static BufferedImage render(String p,BufferedImage src,boolean button){
  int k=index(p);int[] palette=PALETTES[k];BufferedImage out=new BufferedImage(src.getWidth()*4,src.getHeight()*4,BufferedImage.TYPE_INT_ARGB);
  for(int y=0;y<out.getHeight();y++)for(int x=0;x<out.getWidth();x++){
   int sx=x/4,sy=y/4,c=src.getRGB(sx,sy),n=c;int[] r=rect(k,sx,sy);
   if(r!=null&&!protect(c,button)){
    int lum=(54*(c>>16&255)+183*(c>>8&255)+19*(c&255))/256;
    int tone=lum<45?mix(palette[0],palette[1],Math.max(0,lum-20),25):lum<85?mix(palette[1],palette[2],lum-45,40):mix(palette[2],palette[3],Math.min(95,lum-85),95);
    // Keep stretchable centres uniform. Sculpt only fixed high-luminance rim texels.
    int lx=sx-r[0],ly=sy-r[1],edge=Math.min(Math.min(lx,r[2]-1-lx),Math.min(ly,r[3]-1-ly));
    if(k==7){
     double dx=(x+.5)/4-r[0]-r[2]/2.0,dy=(y+.5)/4-r[1]-r[3]/2.0;
     double dist=r[2]/2.0-Math.hypot(dx,dy);
     // Four radial sizes receive the same three-layer rim in logical pixels.
     // Stretch-free centre, raised outer face and recessed inner channel.
     if(lum<85&&dist>2.0&&dist<3.0)tone=shade(palette[2],dy<0?14:-5);
     else if(lum<85&&dist>=3.0&&dist<4.2)tone=palette[2];
     else if(lum<85&&dist>=4.2&&dist<5.2)tone=palette[0];
     else if(lum<85&&dist>=5.2&&dist<6.0)tone=shade(palette[1],dy<0?8:-4);
    }else if(edge<r[4]&&lum>=85){
     // Microscopic bevel, at the same native edges; no pattern crosses a NinePatch seam.
     int d=(x%4==0||y%4==0)?6:(x%4==3||y%4==3)?-6:0;tone=shade(tone,d);
     // Fixed corner rivet reflection only inside the existing high-luminance rim.
     if((lx==1||lx==r[2]-2)&&(ly==1||ly==r[3]-2)&&x%4==1&&y%4==1)tone=mix(tone,0xa98c60,1,3);
    }
    n=c&0xff000000|tone;
   }
   out.setRGB(x,y,n);
  }
  return out;
 }
}

/* SPDX-License-Identifier: GPL-3.0-or-later */
/** M4a. Independent native animation frames for the remaining visible actors and relics.
 * Existing frame indices and all unused atlas cells are retained. */
final class RemainingActorArt {
 static final String[] NAMES={"amulet","avatars","guardian","pylon","vault_boss_elemental","vault_tokens_door"};
 static final int[][] SPEC={{32,32,32,32,1},{256,32,24,32,7},{256,16,12,15,16},{32,32,10,20,3},{512,128,31,30,42},{16,16,16,16,1}};
 static final String[] HERO={"warrior","mage","rogue","huntress","duelist","cleric","artificer"};
 static final int INK=0x171d24,STONE=0x607583,EDGE=0xa7b0aa,BRONZE=0xa98c60;
 static int index(String p){for(int i=0;i<NAMES.length;i++)if(p.equals("sprites/"+NAMES[i]+".png"))return i;return -1;}
 static boolean supports(String p){return index(p)>=0;}
 static boolean used(int k,int id){return k==4?id/16<3&&id%16<14:id<SPEC[k][4];}
 static void box(Graphics2D g,int c,int x,int y,int w,int h){g.setColor(new Color(c));g.fillRect(x,y,w,h);}
 static void poly(Graphics2D g,int c,int... xy){int[] x=new int[xy.length/2],y=x.clone();for(int i=0;i<x.length;i++){x[i]=xy[2*i];y[i]=xy[2*i+1];}g.setColor(new Color(c));g.fillPolygon(x,y,x.length);}
 static void line(Graphics2D g,int c,int w,int... xy){g.setColor(new Color(c));g.setStroke(new BasicStroke(w,BasicStroke.CAP_SQUARE,BasicStroke.JOIN_MITER));for(int i=2;i<xy.length;i+=2)g.drawLine(xy[i-2],xy[i-1],xy[i],xy[i+1]);}
 static int shade(int c,int d){return InterfaceDecorationArt.shade(c,d);}
 static void stone(Graphics2D g,int x,int y,int w,int h,int d){poly(g,INK,x+2,y,x+w-2,y,x+w,y+3,x+w-1,y+h,x+1,y+h,x,y+3);poly(g,shade(STONE,d),x+2,y+2,x+w-3,y+2,x+w-2,y+4,x+w-3,y+h-2,x+3,y+h-2,x+2,y+4);line(g,shade(EDGE,d/2),1,x+3,y+2,x+w-4,y+2);line(g,shade(STONE,d-25),1,x+w-4,y+5,x+w-4,y+h-3);}
 static BufferedImage guardian(int pose){
  BufferedImage b=new BufferedImage(48,60,BufferedImage.TYPE_INT_ARGB);Graphics2D g=b.createGraphics();
  if(pose>=11){
   int stage=pose-11;
   if(stage==0){stone(g,8,33,30,17,-8);stone(g,4,43,12,12,-15);stone(g,32,40,13,13,-12);box(g,0x829e8f,19,39,5,2);}
   else{int chunks=5-stage;for(int i=0;i<=chunks;i++){int x=4+i*8+(stage%2)*2,y=49+(i%2)*3;stone(g,x,y,8,7-stage/2,-15-stage*4);}}
  }else{
   int bob=pose==1||pose==3||pose==5||pose==7?-1:0;
   int stride=pose>=2&&pose<=7?new int[]{-3,-2,0,3,2,0}[pose-2]:0;
   int attack=pose>=8?pose-7:0;
   stone(g,10+stride,44+bob,12,14,-8);stone(g,27-stride,44+bob,12,14,-4);
   stone(g,11,24+bob,27,24,0);poly(g,0x87908a,13,26+bob,24,21+bob,36,26+bob,32,32+bob,16,32+bob);
   line(g,0x343b3c,1,25,30+bob,21,36+bob,26,43+bob);box(g,0x8db5a5,21,34+bob,5,3);
   line(g,0x40525e,1,14,39+bob,17,37+bob,20,40+bob);
   int ay=attack==1?13:attack==2?22:attack==3?36:29+bob;
   stone(g,3,29+bob-stride/2,11,18,-6);stone(g,35,ay,11,18,attack>0?10:2);
   stone(g,15,8+bob,20,19,7);box(g,INK,18,17+bob,14,5);box(g,0xa0bca9,20,18+bob,4,2);box(g,0xa0bca9,27,18+bob,4,2);
   line(g,0x48514e,1,27,10+bob,24,15+bob,27,17+bob);
   line(g,BRONZE,2,14,45+bob,33,45+bob);
  }
  g.dispose();return b;
 }
 static BufferedImage pylon(int state){
  BufferedImage b=new BufferedImage(40,80,BufferedImage.TYPE_INT_ARGB);Graphics2D g=b.createGraphics();
  poly(g,INK,1,72,8,61,32,61,39,72,35,79,5,79);poly(g,STONE,7,69,12,64,28,64,34,69,32,75,8,75);line(g,EDGE,2,8,69,31,69);
  if(state==2){poly(g,0x49505b,6,62,15,51,26,60,33,69,7,69);poly(g,0x8d7562,15,51,22,44,28,57,20,61);line(g,0x3e464e,2,19,50,24,55,18,58);}
  else{
   poly(g,INK,11,64,13,30,9,20,15,9,20,2,25,9,31,20,27,30,29,64);
   poly(g,0x53616b,14,62,16,31,12,20,17,11,20,7,23,11,28,20,24,31,26,62);
   poly(g,0x829297,14,20,20,9,20,29,16,32);poly(g,0x34434f,20,29,27,20,24,31,26,62,20,60);
   line(g,BRONZE,2,14,39,26,39);line(g,BRONZE,2,13,55,27,55);box(g,INK,17,42,6,10);
   box(g,state==1?0xe4c26c:0x768a89,18,43,4,8);
   if(state==1){line(g,0xecd59c,2,20,9,15,20,20,29,25,20,20,9);box(g,0xf0dfb0,19,18,2,4);}
  }
  g.dispose();return b;
 }
 static BufferedImage elemental(int form,int pose){
  BufferedImage b=new BufferedImage(124,120,BufferedImage.TYPE_INT_ARGB);Graphics2D g=b.createGraphics();
  int[] dark={0x713830,0x345d72,0x69603a},mid={0xb96645,0x79aabb,0xb5a355},light={0xe7b27c,0xc0e2e0,0xe3d995};
  int d=dark[form],m=mid[form],l=light[form];
  int cx=62,cy=56+(pose%2==0?1:-2);
  if(pose>=7){
   int stage=pose-7;
   if(stage<=3){int r=24-stage*6;poly(g,d,cx-r,cy,cx-r/2,cy-r,cx+r/2,cy-r,cx+r,cy,cx+r/2,cy+r,cx-r/2,cy+r);poly(g,m,cx-r/2,cy,cx,cy-r/2,cx+r/2,cy,cx,cy+r/2);}
   int count=Math.max(1,8-stage);for(int i=0;i<count;i++){double ang=i*Math.PI*2/count+stage*.37;int x=cx+(int)((25+stage*5)*Math.cos(ang)),y=cy+(int)((22+stage*4)*Math.sin(ang)),s=Math.max(2,7-stage);poly(g,i%2==0?m:l,x,y-s,x+s,y,x,y+s,x-s,y);}
  }else{
   int r=pose>=4?42:36;int[] outer=new int[32],inner=new int[32];
   for(int i=0;i<16;i++){double ang=i*Math.PI/8;int rr=r+(i%2==0?7:0)+((i+pose)%3-1)*3;outer[2*i]=cx+(int)(rr*Math.cos(ang));outer[2*i+1]=cy+(int)(rr*Math.sin(ang));int in=rr-7;inner[2*i]=cx+(int)(in*Math.cos(ang));inner[2*i+1]=cy+(int)(in*Math.sin(ang));}
   poly(g,INK,outer);poly(g,d,inner);
   if(form==0){
    for(int i=0;i<5;i++){int x=28+i*14,y=cy-21-(i+pose)%3*4;poly(g,m,x-7,cy+9,x-9,y+8,x,y-18,x+5,y+4,x+10,cy+8);poly(g,l,x-3,cy+4,x,y-5,x+4,cy+4);}
   }else if(form==1){
    for(int i=0;i<5;i++){int x=28+i*17,y=cy-29+(i+pose)%3*5;poly(g,m,x-8,cy+17,x-8,y+12,x,y-6,x+8,y+12,x+8,cy+17);line(g,l,2,x,y-5,x,cy+8);}
   }else{
    for(int i=0;i<4;i++){int y=cy-26+i*15;line(g,m,5,cx-33,y,cx-13,y-8,cx+3,y+3,cx+28,y-7);line(g,l,2,cx-33,y,cx-13,y-8,cx+3,y+3,cx+28,y-7);}
   }
   poly(g,INK,41,cy-7,53,cy-12,60,cy-5,56,cy+6,44,cy+5);poly(g,INK,64,cy-5,71,cy-12,84,cy-7,81,cy+5,68,cy+6);
   box(g,l,48,cy-5,7,3);box(g,l,72,cy-5,7,3);line(g,INK,4,53,cy+17,62,cy+20,72,cy+17);
   if(pose>=4){int s=pose-3;for(int side:new int[]{-1,1}){int x=cx+side*(42+s*3);poly(g,l,x,cy-14,x+side*7,cy,x,cy+14,x-side*5,cy);}}
  }
  g.dispose();return b;
 }
 static BufferedImage amulet(){
  BufferedImage b=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);Graphics2D g=b.createGraphics();
  poly(g,INK,64,2,106,18,125,64,106,107,64,126,21,107,3,64,21,18);
  poly(g,BRONZE,64,6,103,23,121,64,103,103,64,122,25,103,7,64,25,23);
  poly(g,0xd1b87c,64,11,99,27,116,64,99,99,64,117,29,99,12,64,29,27);
  poly(g,0x383c42,64,18,94,34,110,64,94,94,64,110,34,94,18,64,34,34);
  int[] c={0xa95a49,0x729ba9,0x9b9e66,0x89759e};
  for(int i=0;i<4;i++){Graphics2D q=(Graphics2D)g.create();q.rotate(i*Math.PI/2,64,64);poly(q,c[i],64,25,87,42,64,58,41,42);line(q,shade(c[i],38),3,64,28,82,42,64,53);q.dispose();}
  poly(g,0xb59a65,64,48,79,64,64,80,49,64);poly(g,0xe0d4ad,64,53,75,64,64,75,53,64);
  for(int i=0;i<8;i++){double t=i*Math.PI/4;int x=64+(int)(52*Math.cos(t)),y=64+(int)(52*Math.sin(t));box(g,0xede0aa,x-2,y-2,4,4);}
  g.dispose();return b;
 }
 static BufferedImage door(){
  BufferedImage b=new BufferedImage(64,64,BufferedImage.TYPE_INT_ARGB);Graphics2D g=b.createGraphics();
  box(g,INK,0,0,64,64);box(g,0x3e474f,3,3,58,58);box(g,0x171f29,9,8,46,49);
  for(int x:new int[]{11,24,37,50}){box(g,BRONZE,x,9,5,45);box(g,0xc8b183,x,9,1,45);}
  for(int y:new int[]{9,28,51}){box(g,0x82734f,7,y,50,5);box(g,0xc3ac77,7,y,50,1);}
  poly(g,0x65727b,21,24,43,24,47,37,43,47,21,47,17,37);poly(g,0x9fbdba,32,27,39,36,32,43,25,36);
  box(g,INK,30,34,4,6);g.dispose();return b;
 }
 static BufferedImage avatar(Path root,int id)throws IOException{
  BufferedImage pose;
  if(id==6)pose=ForgedHeroArt.frame(0,0);
  else{
   BufferedImage sheet=ImageIO.read(root.resolve("abyss_source/"+HERO[id]+"_poses.png").toFile());
   BufferedImage atlas=EngravedWarriorArt.render(sheet,256,128,HERO[id]);pose=atlas.getSubimage(0,0,48,60);
  }
  BufferedImage b=new BufferedImage(96,128,BufferedImage.TYPE_INT_ARGB);Graphics2D g=b.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);g.drawImage(pose,4,12,88,110,null);g.dispose();return b;
 }
 static BufferedImage frame(Path root,int k,int id)throws IOException{
  switch(k){case 0:return amulet();case 1:return avatar(root,id);case 2:return guardian(id);case 3:return pylon(id);case 4:return elemental(id/16,id%16);case 5:return door();default:throw new IllegalArgumentException();}
 }
 static BufferedImage render(Path root,String p,BufferedImage src)throws IOException{
  int k=index(p);if(k<0)throw new IllegalArgumentException(p);int[] s=SPEC[k];
  if(src.getWidth()!=s[0]||src.getHeight()!=s[1])throw new IllegalArgumentException("Native actor atlas "+p);
  BufferedImage b=InterfaceDecorationArt.scaled(src);int cols=s[0]/s[2],rows=s[1]/s[3];
  for(int id=0;id<cols*rows;id++)if(used(k,id)){BufferedImage f=frame(root,k,id);int w=s[2]*4,h=s[3]*4;
   if(f.getWidth()!=w||f.getHeight()!=h)throw new IllegalStateException("Frame size "+p+":"+id);
   b.setRGB(id%cols*w,id/cols*h,w,h,InterfaceDecorationArt.pix(f),0,w);
  }return b;
 }
}

/** M4b: native item glyph rectangles, combat text states and restrained title flames. */
final class RemainingEffectArt {
 static final String[] PATHS={"sprites/item_icons.png","effects/text_icons.png","effects/fireball-short.png","effects/fireball-tall.png"};
 static final int[][] SPEC={{128,64,8,8,60},{128,64,7,8,58},{256,256,47,47,24},{256,512,61,61,24}};
 static final int[] BASE={0,32,48,80,96};
 static final int[][] DIMS={{7,7},{7,7},{7,7},{7,5},{7,7},{5,6},{7,6},{6,6},{7,7},{7,7},{6,6},{7,6},{7,7},{4,7},{7,7},{7,5},{7,5},{7,7},{7,6},{7,7},{6,6},{5,6},{5,7},{7,7},{7,7},{7,6},{7,7},{5,7},{7,5},{5,7},{7,6},{7,5},{7,7},{5,6},{5,7},{7,7},{7,7},{6,7},{7,5},{7,7},{5,7},{7,7},{6,6},{5,7},{6,7},{7,7},{5,7},{7,7},{7,7},{6,6},{7,5},{7,7},{7,7},{7,7},{6,6},{7,7},{7,7},{6,6},{7,7},{7,7}};
 static final String[] MOTIFS={"tY3ZT1x^AbQc","^EX2ZWN=FBSr","YEQ2Z>Nt!*Sr","APEfFg^NLgU*","AQEfFgTNZ#U*"};
 static final String[] ITEM_NAMES={"RING_ACCURACY","RING_ARCANA","RING_ELEMENTS","RING_ENERGY","RING_EVASION","RING_FORCE","RING_FUROR","RING_HASTE","RING_MIGHT","RING_SHARPSHOOT","RING_TENACITY","RING_WEALTH","SCROLL_UPGRADE","SCROLL_IDENTIFY","SCROLL_REMCURSE","SCROLL_MIRRORIMG","SCROLL_RECHARGE","SCROLL_TELEPORT","SCROLL_LULLABY","SCROLL_MAGICMAP","SCROLL_RAGE","SCROLL_RETRIB","SCROLL_TERROR","SCROLL_TRANSMUTE","SCROLL_ENCHANT","SCROLL_DIVINATE","SCROLL_ANTIMAGIC","SCROLL_PRISIMG","SCROLL_MYSTENRG","SCROLL_PASSAGE","SCROLL_SIREN","SCROLL_FORESIGHT","SCROLL_CHALLENGE","SCROLL_PSIBLAST","SCROLL_DREAD","SCROLL_METAMORPH","POTION_STRENGTH","POTION_HEALING","POTION_MINDVIS","POTION_FROST","POTION_LIQFLAME","POTION_TOXICGAS","POTION_HASTE","POTION_INVIS","POTION_LEVITATE","POTION_PARAGAS","POTION_PURITY","POTION_EXP","POTION_MASTERY","POTION_SHIELDING","POTION_MAGISIGHT","POTION_SNAPFREEZ","POTION_DRGBREATH","POTION_CORROGAS","POTION_STAMINA","POTION_SHROUDFOG","POTION_STRMCLOUD","POTION_EARTHARMR","POTION_CLEANSE","POTION_DIVINE"};
 static final int[][] ITEM_COLORS={{0xc8d5d8,0xbaa0dc,0xa6caa7,0xe9ca76,0x83c5b8,0xd1b294,0xe58e81,0xb6d59c,0xd3a379,0xc4c6df,0xa7b9cc,0xe0bd79},{0xc5ad75,0xc0d0e0,0xb3d2c1,0xadc0d6,0xe5cc83,0xaeafd9,0xc4b8db,0xd3c4a0,0xe4a178,0xe08e7e,0xbaa4c8,0xb9d1c9},{0xd1b6ec,0xedd6ae,0xa1c8b7,0xc7dce5,0xdcc0f1,0xb9c9de,0xceaddf,0xc5dbc8,0xe0b48d,0xcdacd8,0xb0a1c3,0xd5bd85},{0xd6a17b,0xa2d49b,0x9cc6d7,0xc0e0e6,0xe5a56f,0x9cc084,0xb2d49a,0xa6afc2,0xbac9da,0xc8b18b,0xc7ddd4,0xe1cb8d},{0xd7be83,0xb5d5e0,0xc8b8e3,0xa2d2e7,0xdf876c,0xc2c876,0xb5cca0,0xb8c5cc,0xb9d7e6,0xa9a08b,0xd6ded1,0xf0d7a1}};
 static final int[] TEXT_IDS={0,1,2,3,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,23,24};
 static final String TEXT_MOTIFS="BBYpMFZfddggSoIV$PQ*AcZ";
 static final String[] TEXT_NAMES={"PHYS_DMG","PHYS_DMG_NO_BLOCK","MAGIC_DMG","PICK_DMG","HUNGER","BURNING","SHOCKING","FROST","WATER","BLEEDING","TOXIC","CORROSION","POISON","OOZE","DEFERRED","CORRUPTION","AMULET","HEALING","SHIELDING","EXPERIENCE","STRENGTH","GOLD","ENERGY"};
 static final int[] TEXT_COLORS={0xcbd6db,0xeac18a,0xa4c7e9,0xb6c1c6,0xd5b786,0xe68c60,0xefd176,0xbfe2ee,0x8fc5e1,0xd87972,0xb1c982,0xc5bd73,0xa8c18c,0x7dba98,0xa7a9ce,0xc8a4dd,0xe2bf80,0xb1dca2,0x9ccde1,0xe8d28e,0xd6a581,0xe2bd6d,0x9cdbd3};
 static final String HIT="BQ*VWOTdxEt^",MISS="BQ*VWOTdQL^";
 static final String[] HIT_NAMES={"HIT_WEP","HIT_ARM","HIT_BLS","HIT_HEX","HIT_DAZE","HIT_ACC","HIT_EVA","HIT_LIQ","HIT_DANCE","HIT_SUPR","HIT_PRES","HIT_MOMEN"},MISS_NAMES={"MISS_WEP","MISS_ARM","MISS_BLS","MISS_HEX","MISS_DAZE","MISS_ACC","MISS_EVA","MISS_LIQ","MISS_DEF","MISS_TUFT","MISS_RUN"};
 static int index(String p){for(int i=0;i<PATHS.length;i++)if(PATHS[i].equals(p))return i;return -1;}
 static boolean supports(String p){return index(p)>=0;}
 static int item(int id){for(int j=0;j<BASE.length;j++)if(id>=BASE[j]&&id<BASE[j]+12)return j*12+id-BASE[j];return -1;}
 static int text(int id){for(int j=0;j<TEXT_IDS.length;j++)if(TEXT_IDS[j]==id)return j;return -1;}
 static boolean used(int k,int id){return k==0?item(id)>=0:k==1?text(id)>=0||id>=36&&id<48||id>=54&&id<66||id>=72&&id<83:id<24;}
 static BufferedImage render(String p,BufferedImage src){
  int k=index(p);int[] s=SPEC[k];if(src.getWidth()!=s[0]||src.getHeight()!=s[1])throw new IllegalArgumentException("Unexpected atlas "+p);
  BufferedImage out=InterfaceDecorationArt.scaled(src);int cols=s[0]/s[2],rows=s[1]/s[3];
  for(int id=0;id<cols*rows;id++)if(used(k,id)){
   Graphics2D g=InterfaceDecorationArt.area(out,id%cols*s[2],id/cols*s[3],s[2],s[3]);
   if(k==0){int i=item(id),j=i/12;int[] d=DIMS[i];g.clipRect(0,0,d[0]*4,d[1]*4);g.scale(d[0]/16.0,d[1]/16.0);glyph(g,MOTIFS[j].charAt(i%12),ITEM_COLORS[j][i%12]);}
   else if(k==1){int i=text(id);char m;int color;
    if(i>=0){m=TEXT_MOTIFS.charAt(i);color=TEXT_COLORS[i];}
    else if(id>=72){m=MISS.charAt(id-72);color=0x9fa9bc;}
    else{m=HIT.charAt((id-36)%18);color=id>=54?0xe7be80:0xcbd8e0;}
    g.scale(7/16.0,8/16.0);glyph(g,m,color);
    if(id==1||id>=54&&id<66){g.setColor(new Color(0xffe6ad));g.fillRect(48,4,10,10);}
    if(id>=72){g.setColor(new Color(0x171d24));g.fillRect(43,43,17,17);g.setColor(new Color(0xb7c0cf));g.setStroke(new BasicStroke(3));g.drawLine(46,46,57,57);g.drawLine(57,46,46,57);}
   }else flame(g,s[2]*4,id);
   g.dispose();
  }return out;
 }
 static void mark(Graphics2D g,int c,int w,int... xy){AbyssSceneFinish.line(g,0x171d24,w+4,xy);AbyssSceneFinish.line(g,c,w,xy);}
 static void glyph(Graphics2D g,char m,int c){
  int hi=AbyssSceneFinish.tone(c,20);
  switch(m){
   case 'p': // Pickaxe, not a castle wall.
    mark(g,0xa98c60,7,14,55,43,18);mark(g,c,8,20,13,35,7,50,14,57,29);mark(g,hi,2,23,11,35,8,49,15);break;
   case 'f': // Six-point ice crystal.
    for(int k=0;k<6;k++){double a=Math.PI*k/3;int x=32+(int)(25*Math.cos(a)),y=32+(int)(25*Math.sin(a));mark(g,c,4,32,32,x,y);
     int u=32+(int)(16*Math.cos(a)),v=32+(int)(16*Math.sin(a));mark(g,c,3,u+(int)(8*Math.cos(a+1.1)),v+(int)(8*Math.sin(a+1.1)),u,v,u+(int)(8*Math.cos(a-1.1)),v+(int)(8*Math.sin(a-1.1)));}
    AbyssSceneFinish.oval(g,hi,28,28,8,8);break;
   case 'g': // Gas, three distinct rounded clouds and escaping bubbles.
    AbyssSceneFinish.oval(g,0x171d24,4,22,56,31);AbyssSceneFinish.oval(g,c,8,25,48,25);
    AbyssSceneFinish.oval(g,c,18,14,25,25);AbyssSceneFinish.oval(g,hi,22,16,14,10);
    AbyssSceneFinish.oval(g,c,43,8,10,10);AbyssSceneFinish.oval(g,c,10,8,7,7);break;
   case 'o': // Slime pool / ooze, distinct from a single drop.
    AbyssSceneFinish.poly(g,0x171d24,5,50,12,39,23,38,27,17,34,11,41,38,52,40,59,50,51,57,14,57);
    AbyssSceneFinish.poly(g,c,9,49,15,42,26,41,29,20,34,15,38,41,49,44,55,50,49,54,15,54);
    AbyssSceneFinish.line(g,hi,3,14,47,24,44,37,47);break;
   case 'c': // Stacked coin, readable at 7px.
    AbyssSceneFinish.oval(g,0x171d24,8,11,48,45);AbyssSceneFinish.oval(g,AbyssSceneFinish.tone(c,-35),10,18,44,36);
    AbyssSceneFinish.oval(g,c,10,10,44,35);AbyssSceneFinish.oval(g,hi,14,13,36,26);
    AbyssSceneFinish.oval(g,c,19,17,26,18);mark(g,AbyssSceneFinish.tone(c,-40),3,32,19,32,32);break;
   case 't': // Target with crosshair.
    AbyssSceneFinish.oval(g,0x171d24,9,9,46,46);AbyssSceneFinish.oval(g,c,12,12,40,40);
    AbyssSceneFinish.oval(g,0x29323a,18,18,28,28);AbyssSceneFinish.oval(g,c,26,26,12,12);
    mark(g,hi,3,32,3,32,17);mark(g,hi,3,32,47,32,61);mark(g,hi,3,3,32,17,32);mark(g,hi,3,47,32,61,32);break;
   case 'b': // Bow and arrow.
    mark(g,c,5,13,6,36,15,48,32,36,49,13,58);mark(g,hi,2,13,6,13,58);
    mark(g,c,4,8,32,57,32);AbyssSceneFinish.poly(g,hi,58,32,46,25,46,39);break;
   case 'x': // Crossed blades.
    mark(g,c,7,13,9,50,50);mark(g,hi,7,51,9,14,50);mark(g,0xa98c60,5,9,43,22,56);mark(g,0xa98c60,5,42,56,55,43);break;
   case 'r': // Opposing arrows / exchange.
    mark(g,c,6,8,21,51,21);AbyssSceneFinish.poly(g,hi,58,21,43,10,43,32);
    mark(g,c,6,56,43,13,43);AbyssSceneFinish.poly(g,hi,6,43,21,32,21,54);break;
   default:StatusTalentArt.motif(g,m,c);
  }
 }
 static void flame(Graphics2D g,int size,int id){
  double t=2*Math.PI*id/24.0;int x=size/2,y=(int)(size*.71),w=size/9,h=size/3;
  int dx=(int)(Math.sin(t)*w*.28),dy=(int)(Math.cos(t*2)*h*.07);
  int[] colors={0x324a50,0x526e6b,0x87a990,0xc4d8ad};
  for(int i=0;i<4;i++){int a=w-i*w/5,b=h-i*h/5;
   g.setColor(new Color(colors[i]));
   g.fillPolygon(new int[]{x-a,x-a*3/4,x+dx/2-a/3,x+dx,x+a/2+dx/2,x+a,x+a/2,x-a/2},new int[]{y-b/5,y-b*2/3,y-b/2,y-b+dy,y-b/2,y-b/4,y,y},8);
  }
  g.setColor(new Color(0x9ac4aa));int spark=id%12;g.fillRect(x+dx/2+w/2,y-h-spark*size/240,Math.max(2,size/80),Math.max(2,size/80));
 }
}

/** M6a — illustrative architecture. One material language, five deliberately distinct biomes.
 * Drawn in a 400x225 raster; no inherited pixels or simulated full-screen glow. */
final class AbyssSceneFinish {
 static final int INK=0x171d24,IRON=0x52636c,BRONZE=0xa98c60,BONE=0xc4baa1;
 // near stone, middle stone, distant stone, accent, edge light
 static final int[][] P={
  {0x344c49,0x263936,0x192a2d,0x87a990,0x7d9787},
  {0x514346,0x37313a,0x24232d,0xc39c72,0x9b827a},
  {0x354858,0x263847,0x182732,0x9bc7ca,0x819da8},
  {0x51483e,0x38383a,0x24282d,0xc5ac73,0xa59980},
  {0x49313c,0x342631,0x231e2a,0xd18c73,0xb1847d}};
 static int mix(int a,int b,int n,int d){return (((a>>16&255)*(d-n)+(b>>16&255)*n)/d)<<16|(((a>>8&255)*(d-n)+(b>>8&255)*n)/d)<<8|((a&255)*(d-n)+(b&255)*n)/d;}
 static int tone(int a,int d){return Math.max(0,Math.min(255,(a>>16&255)+d))<<16|Math.max(0,Math.min(255,(a>>8&255)+d))<<8|Math.max(0,Math.min(255,(a&255)+d));}
 static void box(Graphics2D g,int c,int x,int y,int w,int h){g.setColor(new Color(c));g.fillRect(x,y,w,h);}
 static void poly(Graphics2D g,int c,int... p){g.setColor(new Color(c));int[] x=new int[p.length/2],y=x.clone();for(int i=0;i<x.length;i++){x[i]=p[2*i];y[i]=p[2*i+1];}g.fillPolygon(x,y,x.length);}
 static void line(Graphics2D g,int c,int w,int... p){g.setColor(new Color(c));g.setStroke(new BasicStroke(w,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER));for(int i=2;i<p.length;i+=2)g.drawLine(p[i-2],p[i-1],p[i],p[i+1]);}
 static void oval(Graphics2D g,int c,int x,int y,int w,int h){g.setColor(new Color(c));g.fillOval(x,y,w,h);}
 static void stone(Graphics2D g,int c,int x,int y,int w,int h,int seed){
  if(w<3||h<3)return;
  box(g,tone(c,-18),x,y,w,h);box(g,c,x+1,y+1,w-2,h-2);
  line(g,tone(c,14),1,x+1,y+1,x+w-2,y+1);
  line(g,tone(c,-12),1,x+w-2,y+2,x+w-2,y+h-2);
  int t=Math.floorMod(seed*17,w-2);
  if(w>8&&h>5)line(g,tone(c,-7),1,x+1+t,y+3,x+Math.max(1,t-2),y+5);
 }
 static void masonry(Graphics2D g,int c,int x,int y,int w,int h,int bw,int bh,int seed){
  Graphics2D q=(Graphics2D)g.create();q.clipRect(x,y,w,h);
  Random r=new Random(seed);for(int j=0;j*bh<h;j++)for(int xx=x-(j%2)*bw/2;xx<x+w;xx+=bw)stone(q,tone(c,r.nextInt(13)-6),xx,y+j*bh,bw,bh,r.nextInt());
  q.dispose();
 }
 static void arch(Graphics2D g,int[] p,int x,int y,int w,int h,int layer,int seed){
  int stone=p[layer],shadow=mix(INK,p[2],1,2),cx=x+w/2,peak=y+Math.max(7,w/7),spring=y+w/2,foot=y+h,rim=Math.max(4,w/12);
  // Reveal and side return are drawn before the outer blocks.
  poly(g,shadow,x+rim,foot,x+rim,spring,cx,peak+rim,x+w-rim,spring,x+w-rim,foot);
  poly(g,tone(stone,-15),x+rim,foot,x+rim,spring,cx,peak+rim,cx+rim,peak+rim+4,x+rim*2,spring+4,x+rim*2,foot);
  poly(g,tone(stone,-20),cx,peak+rim,x+w-rim,spring,x+w-rim,foot,x+w-rim*2,foot,x+w-rim*2,spring+6,cx-rim,peak+rim+4);
  for(int side=0;side<2;side++){
   int sx=side==0?x:x+w-rim;int col=side==0?stone:tone(stone,-12);
   for(int yy=spring;yy<foot;yy+=Math.max(5,rim+2))stone(g,col,sx,yy,rim,Math.min(rim+2,foot-yy),seed+yy);
   poly(g,tone(col,9),sx-2,foot-5,sx+rim+2,foot-5,sx+rim+3,foot,sx-3,foot);
   line(g,tone(col,19),1,sx,spring,sx,foot-6);
  }
  for(int side=0;side<2;side++)for(int j=0;j<7;j++){
   int sign=side==0?-1:1;
   double a=j/7.0,b=(j+1)/7.0;
   int ax=cx+sign*(int)(a*w/2),bx=cx+sign*(int)(b*w/2);
   int ay=peak+(int)((spring-peak)*a*a),by=peak+(int)((spring-peak)*b*b);
   int ai=cx+sign*(int)(a*(w/2-rim)),bi=cx+sign*(int)(b*(w/2-rim));
   int col=tone(stone,(side==0?5:-9)+(j%3)*3);
   poly(g,col,ax,ay,bx,by,bi,by+rim,ai,ay+rim);line(g,tone(col,-24),1,bx,by,bi,by+rim);
   line(g,tone(col,20),1,ax,ay,bx,by);
  }
  poly(g,tone(stone,19),cx-rim/2,peak-2,cx+rim/2,peak-2,cx+rim/3,peak+rim+3,cx-rim/3,peak+rim+3);
 }
 static void perspectiveFloor(Graphics2D g,int[] p,int horizon,int vx){
  for(int y=horizon;y<225;y++){
   int t=(y-horizon)*100/(225-horizon);
   box(g,mix(p[2],p[0],Math.min(90,t+15),100),0,y,400,1);
  }
  for(int x=-360;x<800;x+=53)line(g,tone(p[1],-12),1,vx,horizon,x,225);
  int last=horizon;for(int i=1;i<=9;i++){
   int y=horizon+(225-horizon)*i*i/81;if(y<=last)continue;
   line(g,tone(p[1],-15),1,0,y,400,y);if(y>horizon+4)line(g,tone(p[0],5),1,0,y+1,400,y+1);last=y;
  }
 }
 static void lamp(Graphics2D g,int[] p,int x,int y,int size){
  line(g,tone(IRON,-10),2,x,y-14,x,y);poly(g,INK,x-size,y,x+size,y,x+size-2,y+size*2,x-size+2,y+size*2);
  poly(g,p[0],x-size+2,y+2,x+size-2,y+2,x+size-4,y+size*2-2,x-size+4,y+size*2-2);
  poly(g,p[3],x,y+3,x+size/2,y+size+2,x,y+size*2-3,x-size/2,y+size+2);
  line(g,BRONZE,1,x-size,y,x+size,y);line(g,tone(BRONZE,12),1,x-size+2,y+size*2,x+size-2,y+size*2);
 }
 static void rubble(Graphics2D g,int[] p,int x,int y,int size,int seed){
  Random r=new Random(seed);for(int i=0;i<5;i++){
   int w=size/3+r.nextInt(Math.max(1,size/2)),h=w/2,xx=x+r.nextInt(size+1)-size/2,yy=y+r.nextInt(Math.max(1,size/3));
   poly(g,INK,xx,yy,xx+w/3,yy-h,xx+w,yy-h/2,xx+w+2,yy+1);
   poly(g,tone(p[0],r.nextInt(13)-4),xx+1,yy-1,xx+w/3,yy-h+1,xx+w-1,yy-h/2,xx+w-3,yy-1);
   line(g,p[4],1,xx+w/3,yy-h+1,xx+w-1,yy-h/2);
  }
 }
 static void crystal(Graphics2D g,int[] p,int x,int y,int w,int h,int skew){
  poly(g,INK,x-w-1,y,x-w/2,y-h*2/3,x+skew,y-h,x+w/2,y-h*2/3,x+w+1,y+1);
  poly(g,tone(p[0],12),x-w,y,x-w/2,y-h*2/3,x+skew,y-h,x+skew/2,y);
  poly(g,p[4],x+skew,y-h,x+w/2,y-h*2/3,x+w,y,x+skew/2,y);
  poly(g,p[3],x+skew,y-h,x+w/3,y-h*2/3,x+skew/2,y-h/4,x+skew/2,y);
  line(g,tone(p[3],15),1,x+skew,y-h,x+skew/2,y-h/4);
  line(g,tone(p[0],-12),1,x-w+2,y-2,x+w-2,y-2);
 }
 static void cage(Graphics2D g,int[] p,int x,int y,int w,int h){
  for(int yy=0;yy<y;yy+=6){box(g,INK,x+w/2-2,yy,4,6);box(g,p[4],x+w/2-1,yy,2,3);}
  poly(g,INK,x,y+7,x+w/2,y,x+w,y+7,x+w,y+h,x,y+h);
  for(int xx=x+3;xx<x+w;xx+=6){line(g,IRON,3,xx,y+7,xx,y+h-3);line(g,p[4],1,xx-1,y+7,xx-1,y+h-3);}
  for(int yy:new int[]{y+7,y+h/2,y+h-4}){box(g,tone(IRON,-9),x,yy,w,3);line(g,p[4],1,x,yy,x+w-1,yy);}
  box(g,BRONZE,x+w/2-4,y+h/2-1,8,7);box(g,INK,x+w/2,y+h/2+1,2,3);
 }
 static void bookcase(Graphics2D g,int[] p,int x,int y,int w,int h,int seed){
  Random r=new Random(seed);box(g,INK,x,y,w,h);box(g,tone(p[0],-8),x+2,y+2,4,h-4);box(g,p[0],x+w-6,y+2,4,h-4);
  for(int yy=y+18;yy<y+h-2;yy+=19){
   for(int xx=x+7;xx<x+w-9;){int bw=3+r.nextInt(5),bh=7+r.nextInt(9);int c=mix(p[0],new int[]{0x75634d,0x58685d,0x725255,0x858073}[r.nextInt(4)],1,2);
    box(g,c,xx,yy-bh,bw,bh);line(g,tone(c,18),1,xx,yy-bh,xx,yy-1);if(bh>10)box(g,tone(BRONZE,-10),xx,yy-4,bw,1);xx+=bw+1;}
   box(g,p[0],x+5,yy,w-10,3);line(g,p[4],1,x+5,yy,x+w-6,yy);
  }
 }
 static void foreground(Graphics2D g,int[] p,int seed){
  // Broken near columns provide framing without covering the portrait crop centre.
  for(int side=0;side<2;side++){
   int x=side==0?-11:390;int w=22;
   masonry(g,tone(p[2],-5),x,0,w,181,11,15,seed+side);
   box(g,INK,x-2,0,4,181);box(g,tone(p[0],-9),x+w-3,0,3,181);
   rubble(g,p,side==0?12:382,206,25,seed+side);
  }
 }
 static BufferedImage render(int id){
  int[] p=P[id];BufferedImage im=new BufferedImage(400,225,BufferedImage.TYPE_INT_RGB);
  Graphics2D g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
  // Depth from staggered masonry, framed occlusion and local light, not particles.
  for(int y=0;y<225;y++)box(g,mix(INK,p[2],Math.max(0,100-Math.abs(y-92)),100),0,y,400,1);
  if(id!=2){
   masonry(g,p[2],0,0,400,163,19,10,630+id);
   for(int x=20;x<400;x+=72)arch(g,p,x,27,62,132,2,32+x);
   for(int x=-32;x<400;x+=123)arch(g,p,x,2,106,167,1,123+x);
  }
  perspectiveFloor(g,p,159,201);
  switch(id){
   case 0:
    // Deep aqueduct: stone banks and a reflective, bounded water channel.
    for(int y=160;y<225;y++){
     int left=165-(y-160)*2,right=236+(y-160)*2;
     box(g,mix(p[2],p[0],(y-160)/2+15,100),left,y,right-left,1);
     if(y%5==0){line(g,p[4],1,left-3,y,left+1,y);line(g,p[4],1,right-1,y,right+3,y);}
    }
    for(int x:new int[]{77,249,354}){arch(g,p,x-32,25,64,126,0,51+x);for(int b=0;b<4;b++)line(g,tone(p[0],-15),3,x-16+b*10,74,x-16+b*10,147);}
    for(int x:new int[]{111,286}){lamp(g,p,x,83,7);for(int j=0;j<5;j++)line(g,mix(p[0],p[3],2,5),1,x-10-j*2,173+j*8,x+6+j,173+j*8);}
    Random water=new Random(271);for(int i=0;i<125;i++){int y=162+water.nextInt(62),left=165-(y-160)*2,right=236+(y-160)*2;int x=left+water.nextInt(right-left);box(g,mix(p[0],p[3],water.nextInt(3)+1,9),x,y,Math.min(right-x,2+water.nextInt(11)),1);}
    for(int x:new int[]{73,110,304}){int y=186+x%12;poly(g,INK,x-13,y,x-9,y-7,x+4,y-10,x+12,y-5,x+15,y,x+2,y+2);poly(g,p[0],x-8,y-6,x+2,y-9,x+9,y-5);oval(g,p[4],x+3,y-10,5,5);box(g,BONE,x+12,y-4,2,1);line(g,p[4],1,x-12,y,x-23,y-4,x-28,y+1);}
    break;
   case 1:
    for(int x:new int[]{69,202,317}){arch(g,p,x-38,10,76,151,0,113+x);cage(g,p,x-19,45+x%18,38,77);}
    for(int x:new int[]{128,274})lamp(g,p,x,82,7);
    for(int x:new int[]{90,102,114})line(g,BONE,2,x,181,x+10,189);
    oval(g,tone(BONE,-15),87,166,12,10);box(g,INK,89,169,3,2);box(g,INK,95,169,2,2);
    rubble(g,p,304,193,35,102);break;
   case 2:
    // Deep cave facets, mine timber, rails and refractive crystal faces.
    for(int layer=2;layer>=0;layer--){
     Random r=new Random(22+layer);int base=layer==2?132:layer==1?154:172,step=34+layer*7;
     for(int x=-25;x<425;x+=step){int top=base-20-r.nextInt(65);poly(g,p[layer],x,base,x+step/3,top,x+step,base,x+step,base+15,x,base+15);line(g,tone(p[layer],10),1,x+step/3,top,x+step,base);}
    }
    for(int x=-20;x<420;x+=40){int h=25+Math.floorMod(x*13,57);poly(g,p[1],x,0,x+40,0,x+21,h);poly(g,p[2],x+21,h,x+40,0,x+30,0);}
    for(int[] q:new int[][]{{78,171,17,66,-4},{113,169,9,36,2},{173,165,23,92,7},{216,175,12,52,-4},{302,166,24,80,-6},{334,177,15,54,4}})crystal(g,p,q[0],q[1],q[2],q[3],q[4]);
    for(int x:new int[]{252,352}){box(g,INK,x-4,76,10,111);box(g,0x71624e,x-2,77,5,107);line(g,BRONZE,1,x-2,78,x-2,185);}
    poly(g,INK,243,76,361,65,363,75,243,86);line(g,BRONZE,2,246,77,358,67);
    for(int y=188;y<225;y+=7){int a=284-(y-188),b=320+(y-188);line(g,0x675a49,3,a,y,b,y);}
    line(g,IRON,3,284,188,247,225);line(g,IRON,3,320,188,357,225);line(g,p[4],1,284,188,247,225);line(g,p[4],1,320,188,357,225);
    poly(g,INK,263,169,340,169,329,190,274,190);poly(g,0x776a57,267,172,336,172,327,185,276,185);
    for(int x:new int[]{280,324}){oval(g,INK,x-5,185,10,10);oval(g,IRON,x-3,187,6,6);}break;
   case 3:
    for(int x:new int[]{58,282})bookcase(g,p,x,36,57,125,133+x);
    arch(g,p,145,5,111,155,0,322);bookcase(g,p,170,54,63,96,44);
    for(int x:new int[]{126,267}){masonry(g,p[0],x,15,10,148,10,12,x);box(g,p[4],x-3,12,16,5);box(g,p[4],x-3,159,16,5);}
    for(int x:new int[]{84,318})lamp(g,p,x,26,6);
    poly(g,INK,174,197,196,145,247,145,272,197);poly(g,p[0],179,193,200,149,243,149,267,193);poly(g,p[2],192,184,207,154,236,154,254,184);
    poly(g,p[3],223,157,236,169,223,181,210,169);poly(g,p[1],223,161,231,169,223,177,215,169);
    line(g,p[4],1,179,193,267,193);rubble(g,p,67,191,25,33);break;
   default:
    arch(g,p,125,-6,150,168,0,573);
    for(int x:new int[]{63,204,336}){
     arch(g,p,x-30,15,60,143,1,16+x);
     for(int y=0;y<44;y+=7){box(g,INK,x-2,y,4,7);box(g,BRONZE,x-1,y,2,3);}
     poly(g,INK,x-20,53,x,38,x+20,53,x+16,88,x,104,x-16,88);
     poly(g,p[0],x-17,54,x,41,x+17,54,x+13,86,x,99,x-13,86);
     line(g,p[3],1,x,51,x-8,68,x,86,x+8,68,x,51);
    }
    for(int x:new int[]{109,290}){poly(g,INK,x-5,184,x-3,135,x+3,135,x+5,184);poly(g,p[3],x-6,137,x+1,119,x+7,137);poly(g,BONE,x-2,135,x+1,127,x+3,135);}
    for(int x:new int[]{49,183,321})rubble(g,p,x,189,34,x+1);
    line(g,p[3],2,0,225,101,184,144,197,198,172,252,205,296,181,400,225);line(g,tone(p[0],-8),1,0,221,101,180,144,193,198,168,252,201,296,177,400,221);
    break;
  }
  foreground(g,p,92+id);
  // Soft bottom framing, quantized to avoid a band of washed-out highlight.
  for(int y=208;y<225;y++){g.setColor(new Color(12,15,21,(y-208)*3));g.fillRect(0,y,400,1);}
  g.dispose();return im;
 }
}

/** M6b — shared, explicit regional materials. Palettes are role-specific, not a global filter. */
final class AbyssMaterialPalette {
 // Floor, wall, bevel, mortar. Common upper-left light and subdued floor exposure.
 static final int[][] STONE={
  {0x344542,0x596c66,0x879a8d,0x243633},
  {0x46403f,0x796c67,0x9f8c7c,0x302b31},
  {0x303d48,0x607583,0x8da4ad,0x23303b},
  {0x454039,0x746e60,0xa69b83,0x302e2e},
  {0x40303a,0x72565c,0xa67d77,0x29232e}};
 // Weathered wood, end grain and metal face; the mine variants are deliberately separate.
 static final int[][] DOOR={
  {0x967b58,0x493d32,0x849790},
  {0xa08a69,0x4d3e35,0xa39b91},
  {0x887968,0x39464e,0x8fa6ae},
  {0xad916b,0x54463a,0xb4a58c},
  {0x8b6a61,0x412f39,0xa28b86},
  {0x857a70,0x34434c,0x9db6bf},
  {0x9b835f,0x514536,0xaaa79a}};
 static int mix(int a,int b,int n,int d){return (((a>>16&255)*(d-n)+(b>>16&255)*n)/d)<<16|(((a>>8&255)*(d-n)+(b>>8&255)*n)/d)<<8|((a&255)*(d-n)+(b&255)*n)/d;}
 // Sparse engraved wear; confined to a face, not the mortar/joins.
 static int wear(int x,int y,int seed,boolean floor){
  int pit=RegionalTerrainArt.noise(x/2,y/2,seed+61);
  if(pit%23==0)return floor?-3:-7;
  if(!floor&&pit%23==1)return 3;
  return 0;
 }
}

/** M6c1: quiet shared architectural portrait stage, no glow or particles. */
final class PortraitStageArt {
 static void draw(Graphics2D g,int accent){
  g.setPaint(new RadialGradientPaint(400,190,420,new float[]{0,.48f,1},new Color[]{new Color(0x3c4147),new Color(0x292f36),new Color(0x171d24)}));g.fillRect(0,0,800,450);
  Graphics2D q=(Graphics2D)g.create();q.clipRect(244,20,312,404);
  int stone=AbyssMaterialPalette.mix(0x323941,accent,1,9);
  // Distant arched alcove with stone courses and a muted edge light.
  for(int side=0;side<2;side++){
   int x=side==0?252:516;
   for(int y=110;y<384;y+=19){
    AbyssSceneFinish.stone(q,AbyssSceneFinish.tone(stone,(y/19%3-1)*3),x,y,29,19,side*71+y);
   }
   AbyssSceneFinish.box(q,0x252b32,x-5,365,39,11);
   AbyssSceneFinish.line(q,0x51575a,1,x-4,365,x+32,365);
  }
  for(int j=0;j<12;j++){
   double a=Math.PI+j*Math.PI/12,b=Math.PI+(j+1)*Math.PI/12;
   int x1=400+(int)(142*Math.cos(a)),y1=138+(int)(108*Math.sin(a));
   int x2=400+(int)(142*Math.cos(b)),y2=138+(int)(108*Math.sin(b));
   int x3=400+(int)(119*Math.cos(b)),y3=138+(int)(85*Math.sin(b));
   int x4=400+(int)(119*Math.cos(a)),y4=138+(int)(85*Math.sin(a));
   AbyssSceneFinish.poly(q,AbyssSceneFinish.tone(stone,j<6?4:-5),x1,y1,x2,y2,x3,y3,x4,y4);
   AbyssSceneFinish.line(q,0x222931,1,x2,y2,x3,y3);
   AbyssSceneFinish.line(q,0x51575a,1,x1,y1,x2,y2);
  }
  for(int y:new int[]{391,410})AbyssSceneFinish.line(q,0x353c42,1,244,y,556,y);
  for(int x=258;x<=542;x+=47)AbyssSceneFinish.line(q,0x333a40,1,400+(x-400)/2,377,x,424);
  q.dispose();
 }
}

/** M6c2. Material-specific clusters drawn only inside already authored flat pigment areas.
 * Does not touch reserved frames, outlines, alpha, high-saturation cues or pale highlights.
 * Geometry is authored by CreatureArt; this is a finish pass, not a new sprite claim. */
final class CreatureMaterialFinish {
 enum Kind { FUR, CHITIN, BONE, CLOTH, STEEL, STONE, ENERGY, FLESH, GEL }
 static Kind kind(String name){
  switch(name){
   case "rat":case "gnoll":case "bat":case "brute":return Kind.FUR;
   case "crab":case "snake":case "swarm":case "spinner":case "scorpio":return Kind.CHITIN;
   case "skeleton":return Kind.BONE;
   case "thief":case "guard":case "necromancer":case "tengu":case "shaman":case "monk":case "warlock":case "king":return Kind.CLOTH;
   case "dm100":case "dm200":case "dm300":return Kind.STEEL;
   case "golem":return Kind.STONE;
   case "elemental":case "yog_fists":return Kind.ENERGY;
   case "ghoul":case "succubus":case "eye":case "ripper":case "spawner":case "yog":return Kind.FLESH;
   case "slime":case "goo":return Kind.GEL;
   default:throw new IllegalArgumentException("Unclassified creature "+name);
  }
 }
 static int luminance(int c){return RegionalTerrainArt.luminance(c);}
 static int chroma(int c){int r=c>>16&255,g=c>>8&255,b=c&255;return Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));}
 static boolean protectedPixel(int c){int l=luminance(c);return c>>>24!=255||l<38||l>169||chroma(c)>62;}
 static int adjust(int c,int d){return c&0xff000000|AbyssSceneFinish.tone(c,d);}
 static int[] finish(String name,int[] p,int w,int h){
  if(p.length!=w*h)throw new IllegalArgumentException("material frame");
  Kind k=kind(name);int[] q=p.clone();
  for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){
   int i=y*w+x,c=p[i];
   if(protectedPixel(c))continue;
   // Confine the detail to a solid face; never paint through a seam, eye, or edge.
   if(p[i-1]!=c||p[i+1]!=c||p[i-w]!=c||p[i+w]!=c)continue;
   int u=x%8,v=y%8,d=0;
   switch(k){
    case FUR:if(Math.floorMod(x+2*y,9)==0)d=-10;else if(Math.floorMod(x+2*y,9)==1)d=5;break;
    case CHITIN:if(v==1&&u>=2&&u<=5)d=9;else if(v==6&&u>=2&&u<=5)d=-10;break;
    case BONE:if(x%9==2&&y%11<=3)d=-7;else if(x%9==1&&y%11<=2)d=5;break;
    case CLOTH:if(Math.floorMod(x-y/3,11)==0)d=-8;else if(Math.floorMod(x-y/3,11)==1)d=4;break;
    case STEEL:if(v==1&&u>=1&&u<=5)d=12;else if(v==2&&u==1)d=6;else if(v==6&&u>=2&&u<=6)d=-9;break;
    case STONE:if(Math.floorMod(x+y/2,13)==0&&v<5)d=-11;else if(Math.floorMod(x+y/2,13)==1&&v<5)d=6;break;
    case ENERGY:if(Math.floorMod(x+y,11)==1&&v<3)d=7;break;
    case FLESH:if(Math.floorMod(x-y,13)==0&&v<4)d=-8;else if(Math.floorMod(x-y,13)==1&&v<3)d=4;break;
    case GEL:if(v==1&&u>=2&&u<=5)d=6;else if(v==2&&u==2)d=3;break;
   }
   q[i]=adjust(c,d);
  }
  return q;
 }
}

/** Same-size, bounded material finish on the three fork-native atlases.
 * Keep the original poses, alpha and high-chroma state indicators, including the range overlay.
 * Each 48px cell is independent: no modification of shared edges or transparent pixels. */
final class ForkActorFinish {
 static final String ACTORS="sprites/abyss_actors.png",TOWERS="sprites/abyss_towers.png",CHAMPION="sprites/abyss_chest_champion.png";
 static boolean supports(String p){return p.equals(ACTORS)||p.equals(TOWERS)||p.equals(CHAMPION);}
 static boolean used(String p,int row,int col){return p.equals(ACTORS)?row<7||row==7&&col<3:p.equals(TOWERS)?col<6:col<8;}
 static boolean protect(String path,int c){int l=RegionalTerrainArt.luminance(c);boolean champion=path.equals(CHAMPION);return c>>>24<(champion?96:255)||l<38||l>178||CreatureMaterialFinish.chroma(c)>(champion?85:62);}
 static BufferedImage render(String path,BufferedImage source){
  if(!supports(path)||source==null)throw new IllegalArgumentException(path);
  int w=path.equals(TOWERS)?336:384,h=path.equals(ACTORS)?384:48;
  if(source.getWidth()!=w||source.getHeight()!=h)throw new IllegalArgumentException("fork dimensions "+path);
  int[] p=source.getRGB(0,0,w,h,null,0,w),q=p.clone();
  for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){
   int u=x%48,v=y%48,i=y*w+x,c=p[i],row=y/48,col=x/48;
   if(!used(path,row,col)||u==0||u==47||v==0||v==47||protect(path,c))continue;
   // Flat interior only, so the state-specific eyes, crystal facets and pose contours survive.
   int l=RegionalTerrainArt.luminance(c);
   boolean champion=path.equals(CHAMPION);
   int minAlpha=champion?96:255;
   if(p[i-1]>>>24<minAlpha||p[i+1]>>>24<minAlpha||p[i-w]>>>24<minAlpha||p[i+w]>>>24<minAlpha)continue;
   int maxDelta=champion?60:10;
   if(Math.abs(l-RegionalTerrainArt.luminance(p[i-1]))>maxDelta||Math.abs(l-RegionalTerrainArt.luminance(p[i+1]))>maxDelta||Math.abs(l-RegionalTerrainArt.luminance(p[i-w]))>maxDelta||Math.abs(l-RegionalTerrainArt.luminance(p[i+w]))>maxDelta)continue;
   int d=0;
   if(path.equals(TOWERS)){
    // Brass/steel strips and facets, never alter the range ring (slot six).
    if(v>=34&&v<=43){if(u%7==2)d=8;else if(u%7==3)d=-7;}
    else if(col/2==0){if((u+2*v)%11==1)d=7;}
    else if(col/2==1){if((u-v+48)%13==0)d=6;}
    else if(v%6==1)d=7;
   }else if(path.equals(ACTORS)&&row==7){
    if(v>=33&&u%7==2)d=9;else if(v>=33&&u%7==3)d=-6;
   }else if(champion){
    // The antialiased champion has fractional coverage on its quantized armour.
    // Etch the shield and breastplate interior only, preserving every alpha value.
    if(v>=19&&v<=34&&u>=7&&u<=31){if(v%5==1)d=8;else if(v%5==3)d=-6;}
    else if(v>=8&&v<=16&&u>=18&&u<=28&&(u+v)%5==0)d=5;
   }else{
    // Short, upper-left armour bevels and split cloth seams. Death frames retain their orientation.
    if(v%9==2&&u%8>=2&&u%8<=5)d=9;
    else if(v%9==6&&u%8>=3&&u%8<=5)d=-8;
    else if((u+2*v)%17==2)d=-5;
   }
   if(d!=0)q[i]=c&0xff000000|AbyssSceneFinish.tone(c,d);
  }
  BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);out.setRGB(0,0,w,h,q,0,w);return out;
 }
}

// SPDX-License-Identifier: GPL-3.0-or-later

/** Directional pigment modelling on authored animation frames; preserves silhouettes and cues. */
final class V4MaterialFinish {
    private static int channel(int c,int shift){return c>>>shift&255;}
    private static int lum(int c){return (54*channel(c,16)+183*channel(c,8)+19*channel(c,0))/256;}
    private static int clamp(int n){return Math.max(0,Math.min(255,n));}
    private static int chroma(int c){int r=channel(c,16),g=channel(c,8),b=channel(c,0);return Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));}
    private static boolean protectedPixel(int c){return c>>>24!=255||lum(c)<36||lum(c)>191||chroma(c)>62;}
    static int[] volume(int[] p,int w,int h,boolean hero){
        if(w<=0||h<=0||p.length!=(long)w*h)throw new IllegalArgumentException("frame dimensions");
        int[] out=p.clone();
        for(int y=2;y<h-2;y++)for(int x=2;x<w-2;x++){
            int i=y*w+x,c=p[i],l=lum(c);if(protectedPixel(c))continue;
            if(p[i-1]>>>24!=255||p[i+1]>>>24!=255||p[i-w]>>>24!=255||p[i+w]>>>24!=255)continue;
            // Shade the broad pigment mass, not the eye, outline or action colour.
            int near=lum(p[i-w-1]),far=lum(p[i+w+1]);
            if(Math.abs(near-l)>40||Math.abs(far-l)>40)continue;
            double u=x/(double)(w-1),v=y/(double)(h-1);
            double form=13*(.83-u-v)+2.5*Math.sin(Math.PI*2*u+Math.PI*v)+.12*(near-far);
            int d=(int)Math.round(Math.max(-16,Math.min(14,form)));
            int warm=hero&&d>0?2:0,cool=!hero&&d<0?2:0;
            out[i]=0xff000000|clamp(channel(c,16)+d+warm-cool)<<16|clamp(channel(c,8)+d)<<8|clamp(channel(c,0)+d-warm+cool);
        }
        return out;
    }
    /** Native RED_BUTTON rectangle only, at four times the original raster density. */
    static BufferedImage chrome(BufferedImage source){
        int w=source.getWidth(),h=source.getHeight();if(w<176||h<24||w%4!=0||h%4!=0)throw new IllegalArgumentException("chrome dimensions");
        BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);out.setRGB(0,0,w,h,source.getRGB(0,0,w,h,null,0,w),0,w);
        for(int y=0;y<24;y++)for(int x=152;x<176;x++){
            int c=source.getRGB(x,y),alpha=c>>>24;if(alpha==0)continue;
            int l=lum(c),edge=Math.min(Math.min(x-152,175-x),Math.min(y,23-y));
            int tone=l*3/5+(edge<4?12:0)+(y<4?8:y>=20?-8:0);
            out.setRGB(x,y,alpha<<24|clamp(23+tone)<<16|clamp(17+tone*88/100)<<8|clamp(12+tone*68/100));
        }
        return out;
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
final class V4ChitinArt {
    private static final java.awt.Color INK=new java.awt.Color(0x28252c);
    private static java.awt.Color c(int rgb){return new java.awt.Color(rgb);}
    private static java.awt.geom.Path2D path(double... p){java.awt.geom.Path2D s=new java.awt.geom.Path2D.Double();s.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)s.lineTo(p[i],p[i+1]);return s;}
    private static void line(java.awt.Graphics2D g,java.awt.Shape s,int color,float w){g.setColor(c(color));g.setStroke(new java.awt.BasicStroke(w,1,1));g.draw(s);}
    private static void paint(java.awt.Graphics2D g,java.awt.Shape s,int light,int dark){java.awt.Rectangle b=s.getBounds();g.setPaint(new java.awt.GradientPaint(b.x,b.y,c(light),b.x+b.width*.5f,b.y+Math.max(1,b.height),c(dark)));g.fill(s);g.setColor(INK);g.setStroke(new java.awt.BasicStroke(1.15f,1,1));g.draw(s);}
    private static java.awt.geom.Path2D shell(double x,double y,double w,double h){java.awt.geom.Path2D s=new java.awt.geom.Path2D.Double();s.moveTo(x,y+h*.63);s.curveTo(x-w*.03,y+h*.20,x+w*.20,y-w*.05,x+w*.50,y);s.curveTo(x+w*.87,y,x+w*1.04,y+h*.27,x+w,y+h*.65);s.curveTo(x+w*.86,y+h,x+w*.24,y+h*1.08,x,y+h*.63);s.closePath();return s;}
    private static void leg(java.awt.Graphics2D g,int x,int y,int jx,int jy,int tx,int ty,int light,int dark){java.awt.geom.Path2D p=path(x,y,jx,jy,tx,ty);line(g,p,0x28252c,4.6f);line(g,p,dark,3.0f);line(g,path(x,y-1,jx,jy-1),light,1.05f);paint(g,new java.awt.geom.Ellipse2D.Double(jx-1.6,jy-1.6,3.2,3.2),light,dark);}
    private static void fungus(java.awt.Graphics2D g,int x,int y,int size){line(g,path(x,y+size,x-1,y+2),0x6d5144,2.5f);java.awt.geom.Path2D s=new java.awt.geom.Path2D.Double();s.moveTo(x-size,y+2);s.curveTo(x-size*.7,y-size,x+size*.7,y-size,x+size,y+2);s.quadTo(x,y+5,x-size,y+2);s.closePath();paint(g,s,0xc58b66,0x794647);for(int i=-1;i<=1;i++)line(g,path(x,y+3,x+i*(size-1),y+1),0xe2c098,.7f);}
    static java.awt.image.BufferedImage render(String name,int f,int v){
        boolean spider=name.equals("spinner");if(!spider&&!name.equals("crab")||f<0||f>9||v<0||v>(spider?0:1))throw new IllegalArgumentException("chitin frame");
        java.awt.image.BufferedImage a=new java.awt.image.BufferedImage(64,64,java.awt.image.BufferedImage.TYPE_INT_ARGB);java.awt.Graphics2D g=a.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.clipRect(2,2,60,60);
        int collapse=spider&&f>=6?f-5:0,step=spider?(f==2?-4:f==3?4:0):(f>=3&&f<=6?(f%3-1)*3:0);
        int reach=spider?(f==4?3:f==5?5:0):(f>=7?3+(f-7)*2:0),bob=collapse==0?(f==1?1:0):0;
        int light=spider?0xc2b68b:v==1?0xd4c0a1:0xc2a06f,dark=spider?0x464e3e:v==1?0x55474a:0x5b4740;
        if(collapse>0){g.translate(0,42+collapse*2);g.scale(1,(20-collapse*2)/57.0);}
        int n=spider?4:3;
        for(int side:new int[]{-1,1})for(int k=0;k<n;k++){int y=(spider?24:31)+k*6+bob;leg(g,32+side*(10+k%2*3),y,32+side*(20+k%2*3),y-6+step*(k%2==0?1:-1),32+side*(26+k%2*2),Math.min(58,y+10),light,dark);}
        if(spider||v==1){
            // Mushroom fans grow from the shell itself, not a separate state icon.
            fungus(g,21,spider?15:13,7);fungus(g,33,spider?9:10,8);fungus(g,44,spider?17:15,6);
        }
        java.awt.geom.Path2D body=shell(spider?18:12,spider?13+bob:20+bob,spider?28:40,spider?30:28);
        paint(g,body,light,dark);java.awt.Graphics2D h=(java.awt.Graphics2D)g.create();h.clip(body);
        for(int i=0;i<5;i++){int x=(spider?20:15)+i*(spider?5:7);java.awt.geom.Path2D rib=new java.awt.geom.Path2D.Double();rib.moveTo(x,spider?15:22);rib.quadTo(x+7,34,x-1,47);line(h,rib,dark,2);line(h,rib,light,0.65f);}
        java.util.Random r=new java.util.Random(spider?462:901+v);for(int i=0;i<55;i++){int x=13+r.nextInt(39),y=15+r.nextInt(32);h.setColor(new java.awt.Color(30,26,27,70));h.fillOval(x,y,1+r.nextInt(2),1);}
        if(spider||v==1)for(int k=0;k<6;k++){int x=21+(k%3)*10,y=27+k/3*9;paint(h,new java.awt.geom.Ellipse2D.Double(x-2,y-2,5,4),dark,0x302a31);line(h,path(x-1,y-2,x+2,y-2),light,.8f);}h.dispose();
        if(spider){paint(g,shell(22,35+bob,20,15),light,dark);for(int side:new int[]{-1,1}){int x=32+side*5;paint(g,new java.awt.geom.Ellipse2D.Double(x-1.7,40+bob,3.4,3.4),0xf3b480,0x9a473f);line(g,path(x,47+bob,x+side*(3+reach),53+bob),0xd6c6a4,2.2f);}}
        else{
            for(int side:new int[]{-1,1}){
                int x=32+side*20,y=29-reach+bob;leg(g,32+side*15,37+bob,x,y+7,x,y+4,light,dark);
                java.awt.geom.Path2D claw=new java.awt.geom.Path2D.Double();claw.moveTo(x-side*3,y+10);claw.curveTo(x-side*9,y+7,x-side*8,y-3,x-side*4,y-8);claw.lineTo(x-side*1,y+1);claw.lineTo(x+side*5,y-7);claw.curveTo(x+side*10,y+2,x+side*7,y+9,x-side*3,y+10);claw.closePath();paint(g,claw,light,dark);
                paint(g,new java.awt.geom.Ellipse2D.Double(32+side*5-1.5,40+bob,3,3),0xedab77,0xa84b41);
            }
        }
        g.dispose();return a;
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
final class V4HeroMedallions {
    /** Seven independent crops of the authored full-size portraits; eighth frame stays empty. */
    static java.awt.image.BufferedImage compose(java.awt.image.BufferedImage[] portraits){
        if(portraits.length!=7)throw new IllegalArgumentException("seven heroes required");
        java.awt.image.BufferedImage atlas=new java.awt.image.BufferedImage(512,256,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for(int i=0;i<7;i++){
            java.awt.image.BufferedImage portrait=portraits[i];if(portrait.getWidth()!=800||portrait.getHeight()!=450)throw new IllegalArgumentException("portrait size");
            java.awt.Graphics2D g=atlas.createGraphics();g.translate(i%4*128,i/4*128);g.clipRect(3,3,122,122);g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            java.awt.geom.Ellipse2D outer=new java.awt.geom.Ellipse2D.Double(4,4,120,120),inner=new java.awt.geom.Ellipse2D.Double(11,11,106,106);
            g.setPaint(new java.awt.GradientPaint(18,4,new java.awt.Color(0xe4c89e),104,124,new java.awt.Color(0x5c4235)));g.fill(outer);
            g.setColor(new java.awt.Color(0x312a2b));g.setStroke(new java.awt.BasicStroke(2));g.draw(outer);
            java.awt.Graphics2D p=(java.awt.Graphics2D)g.create();p.clip(inner);p.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            p.drawImage(portrait,11,11,117,117,337,20,463,146,null);p.dispose();
            g.setColor(new java.awt.Color(0x735943));g.setStroke(new java.awt.BasicStroke(2));g.draw(inner);
            g.setColor(new java.awt.Color(0xe7d2ab));g.setStroke(new java.awt.BasicStroke(1.3f));g.drawArc(7,7,114,114,38,122);
            for(int j=0;j<4;j++){double a=Math.PI/4+j*Math.PI/2;int x=64+(int)Math.round(56*Math.cos(a)),y=64+(int)Math.round(56*Math.sin(a));g.setColor(new java.awt.Color(0xb99d75));g.fillOval(x-2,y-2,4,4);}
            g.dispose();
        }
        return atlas;
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
final class V4BossArt {
 private static final int INK=0x29232c;
 private static java.awt.Color c(int rgb){return new java.awt.Color(rgb);}
 private static java.awt.geom.Path2D p(double... xy){java.awt.geom.Path2D a=new java.awt.geom.Path2D.Double();a.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)a.lineTo(xy[i],xy[i+1]);return a;}
 private static java.awt.geom.Path2D poly(double... xy){java.awt.geom.Path2D a=p(xy);a.closePath();return a;}
 private static void line(java.awt.Graphics2D g,java.awt.Shape a,int col,float w){g.setColor(c(col));g.setStroke(new java.awt.BasicStroke(w,1,1));g.draw(a);}
 private static void paint(java.awt.Graphics2D g,java.awt.Shape a,int light,int dark){java.awt.Rectangle b=a.getBounds();g.setPaint(new java.awt.GradientPaint(b.x,b.y,c(light),b.x+b.width*.5f,b.y+Math.max(1,b.height),c(dark)));g.fill(a);line(g,a,INK,1.1f);}
 private static java.awt.geom.Ellipse2D oval(double x,double y,double w,double h){return new java.awt.geom.Ellipse2D.Double(x,y,w,h);}
 private static void strand(java.awt.Graphics2D g,double x,double y,double tx,double ty,int light,int dark,float width){java.awt.geom.Path2D a=new java.awt.geom.Path2D.Double();a.moveTo(x,y);a.curveTo(x+7,y+8,tx-7,ty-5,tx,ty);line(g,a,INK,width+2);line(g,a,dark,width);line(g,a,light,.8f);}
 private static void eye(java.awt.Graphics2D g,int f,boolean boss){
  int light=boss?0xc6a28d:0xa98e86,dark=boss?0x593743:0x51404a;
  if(f>=7){int stage=f-7;for(int k=0;k<5-stage;k++){int x=10+k*9,y=44+stage*4+k%2*4;paint(g,oval(x,y,13-stage*2,10-stage*2),light,dark);strand(g,x+3,y+4,x+11,y+10,light,dark,2);}return;}
  int cy=26+(boss?0:f%3),rx=boss?28:21,ry=boss?22:17;
  for(int k=0;k<(boss?9:5);k++){double x=32-rx*.82+k*(rx*1.64/(boss?8:4));strand(g,x,cy+ry*.55,x+(k%2==0?-4:4)+(f>=5&&!boss?(f==5?-3:3):0),56-k%3,light,dark,boss?4:3);}
  java.awt.geom.Path2D body=new java.awt.geom.Path2D.Double();body.moveTo(32-rx,cy+4);body.curveTo(32-rx-2,cy-ry*.63,32-rx*.55,cy-ry,32,cy-ry);body.curveTo(32+rx*.70,cy-ry-2,32+rx+1,cy-ry*.34,32+rx,cy+4);body.curveTo(32+rx*.88,cy+ry,32-rx*.76,cy+ry+2,32-rx,cy+4);body.closePath();paint(g,body,light,dark);
  for(int k=0;k<(boss?7:5);k++){double x=32-rx+5+k*(2*rx-10.0)/(boss?6:4),y=cy-ry+3+Math.abs(x-32)*.27;java.awt.geom.Path2D rib=new java.awt.geom.Path2D.Double();rib.moveTo(x,y);rib.quadTo(x-3,cy-7,x+2,cy+11);line(g,rib,dark,2.4f);line(g,rib,light,.8f);if(boss)paint(g,poly(x-2,y+2,x+1,y-5,x+4,y+2,x+2,y+8),0xd1b7a0,dark);}
  int slit=boss?(f==0?20:f%2==1?13:6):f==1?12:19;
  boolean charge=!boss&&(f==3||f==4);int px=boss?(f<=2?32:f<=4?25:39):32;
  java.awt.geom.Path2D iris=new java.awt.geom.Path2D.Double();iris.moveTo(32-rx+5,cy);iris.quadTo(32,cy-slit,32+rx-5,cy);iris.quadTo(32,cy+slit,32-rx+5,cy);iris.closePath();paint(g,iris,charge?0xffdc92:0xe1cfb5,charge?0xdb813f:0x8c7471);
  java.awt.Graphics2D q=(java.awt.Graphics2D)g.create();q.clip(iris);paint(q,oval(px-8,cy-8,16,16),charge?0xffca63:boss?0xc77674:0xb18466,charge?0xd37425:0x704050);paint(q,oval(px-3,cy-7,6,14),0x41303b,0x211c28);q.setColor(c(0xffe6bc));q.fill(oval(px-4,cy-5,3,3));q.dispose();
  if(charge)for(int side:new int[]{-1,1})line(g,p(32+side*13,cy-10,32+side*18,cy-15-(f-3)*2,32+side*20,cy-12),0xf9bc69,1.8f);
  if(boss)for(int side:new int[]{-1,1}){paint(g,oval(32+side*20-3,cy-10,6,5),0xd49d88,dark);line(g,p(32+side*20,cy-9,32+side*20,cy-7),INK,1.1f);}
 }
 private static final int[] LIGHT={0xf2ab67,0xb6b27a,0xc4aa89,0xb6b9b1,0xffe4b6,0xaf91be};
 private static final int[] DARK={0x8c4538,0x536147,0x73534d,0x53606b,0x9e8d70,0x493850};
 private static void ornament(java.awt.Graphics2D g,int v,int x,int y,int k){int l=LIGHT[v],d=DARK[v];switch(v){
  case 0:paint(g,poly(x-4,y+7,x-5,y-1,x,y-9-k%2*3,x+1,y-1,x+5,y-5,x+4,y+7),l,d);break;
  case 1:strand(g,x,y+10,x+(k%2==0?-6:5),y-6,l,d,3);paint(g,oval(x-5,y-5,9,5),l,d);break;
  case 2:paint(g,oval(x-6,y-2,11,8),l,d);paint(g,oval(x-2,y,4,4),d,INK);break;
  case 3:paint(g,poly(x-5,y+6,x-5,y-7,x+4,y-8,x+6,y+5),l,d);paint(g,oval(x-2,y-2,4,4),0xd9bd91,INK);break;
  case 4:paint(g,poly(x-4,y+6,x-6,y-1,x,y-12-k%2*2,x+6,y-1,x+3,y+6),l,d);line(g,p(x,y-10,x,y+4),0xfff2d2,1.1f);break;
  default:paint(g,poly(x-4,y+6,x-7,y-1,x+2,y-9,x+5,y-5,x+1,y+1,x+5,y+6),l,d);break;
 }}
 private static void fist(java.awt.Graphics2D g,int f,int v){int l=LIGHT[v],d=DARK[v];
  if(f>=2&&f<=4){int stage=f-2;for(int k=0;k<5-stage;k++){int x=11+k*9,y=47+stage*3+k%2*3;paint(g,poly(x-4,y+3,x,y-4,x+8,y-1,x+5,y+6),l,d);}return;}
  int lift=f==1?2:0,reach=f>=5?f-4:0;g.translate(0,-lift);
  for(int k=0;k<4;k++)ornament(g,v,18+k*9,19+(k%2)*2,k);
  java.awt.geom.Path2D palm=new java.awt.geom.Path2D.Double();palm.moveTo(11,38);palm.curveTo(10,25,20,20,31,20);palm.curveTo(45,18,57,25,55,40);palm.curveTo(52,54,24,60,14,49);palm.closePath();paint(g,palm,l,d);
  for(int k=0;k<4;k++){int x=17+k*9,y=23+k%2*2;java.awt.geom.Path2D knuckle=new java.awt.geom.Path2D.Double();knuckle.moveTo(x-5,y+8);knuckle.curveTo(x-6,y-8,x+8,y-9,x+7,y+3);knuckle.curveTo(x+6,y+17,x-3,y+19,x-5,y+8);knuckle.closePath();paint(g,knuckle,l,d);line(g,p(x-2,y+9,x+4,y+8),INK,1.1f);}
  paint(g,oval(7,32,16,17),l,d);line(g,p(17,45,28,49,38,47,48,42),INK,1.8f);
  for(int k=0;k<3;k++)ornament(g,v,24+k*10,43,k);
  if(reach>0){line(g,p(44,23,53,18-reach,59,24-reach),l,2);paint(g,oval(55,12-reach,4+reach,4+reach),l,d);}
 }
 static java.awt.image.BufferedImage render(String name,int f,int v){
  boolean fists=name.equals("yog_fists");if(!fists&&!name.equals("eye")&&!name.equals("yog")||f<0||f>=(fists?7:10)||v<0||v>=(fists?6:1))throw new IllegalArgumentException("boss frame");
  java.awt.image.BufferedImage a=new java.awt.image.BufferedImage(64,64,java.awt.image.BufferedImage.TYPE_INT_ARGB);java.awt.Graphics2D g=a.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.clipRect(2,2,60,60);
  if(fists)fist(g,f,v);else eye(g,f,name.equals("yog"));g.dispose();return a;
 }
}

// SPDX-License-Identifier: GPL-3.0-or-later
/** A single continuous frieze for the existing nine-cell Yog sanctuary. */
final class V4BossHallArt {
    static final String PATH="abyss/v4/yog-hall.png";
    private static final int[] TILES={8,9,10,11,11,11,12,13,14,16,17,18,27,19,27,20,21,22,24,25,26,19,19,19,28,29,30,24,25,26,19,19,19,28,29,30,24,25,26,19,19,19,28,29,30,24,25,34,35,35,35,34,29,30,40,41,36,36,36,36,36,40,41,48,49,36,36,36,36,36,48,49,19,31,31};
    private static java.awt.image.BufferedImage frieze(){
        java.awt.image.BufferedImage art=new java.awt.image.BufferedImage(576,576,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g=art.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        for(int side=0;side<2;side++){
            java.awt.Graphics2D p=(java.awt.Graphics2D)g.create();
            if(side==1){p.translate(576,0);p.scale(-1,1);}
            p.clipRect(0,64,192,384);
            java.awt.geom.Path2D mass=new java.awt.geom.Path2D.Double();
            mass.moveTo(12,65);mass.curveTo(173,83,187,172,111,250);mass.curveTo(62,305,177,351,153,448);mass.lineTo(0,448);mass.lineTo(0,64);mass.closePath();
            p.setPaint(new java.awt.GradientPaint(0,0,new java.awt.Color(0x30202a),167,0,new java.awt.Color(0x694b45)));p.fill(mass);
            p.clip(mass);
            for(int rib=0;rib<6;rib++){
                int y=85+rib*58;
                java.awt.geom.Path2D curve=new java.awt.geom.Path2D.Double();
                curve.moveTo(3,y+42);curve.curveTo(30,y-22,140,y-23,177,y+49);
                p.setStroke(new java.awt.BasicStroke(24,java.awt.BasicStroke.CAP_ROUND,java.awt.BasicStroke.JOIN_ROUND));p.setColor(new java.awt.Color(0x2d1a26));p.draw(curve);
                p.setStroke(new java.awt.BasicStroke(16,java.awt.BasicStroke.CAP_ROUND,java.awt.BasicStroke.JOIN_ROUND));p.setPaint(new java.awt.GradientPaint(15,y,new java.awt.Color(0xb28b72),162,y+40,new java.awt.Color(0x67423b)));p.draw(curve);
                p.setStroke(new java.awt.BasicStroke(3));p.setColor(new java.awt.Color(0xe4b69a));p.translate(0,-5);p.draw(curve);p.translate(0,5);
            }
            java.util.Random rng=new java.util.Random(8207+side);
            for(int i=0;i<1300;i++){int x=rng.nextInt(192),y=64+rng.nextInt(384);p.setColor(i%4==0?new java.awt.Color(234,177,139,65):new java.awt.Color(31,20,28,75));p.drawLine(x,y,x+2+rng.nextInt(5),y-2-rng.nextInt(5));}
            p.dispose();
        }
        g.dispose();return art;
    }
    private static int blend(int base,int paint,double w){
        int rgb=base&0xff000000;
        for(int shift=0;shift<24;shift+=8)rgb|=(int)Math.round(((base>>>shift)&255)*(1-w)+((paint>>>shift)&255)*w)<<shift;
        return rgb;
    }
    static java.awt.image.BufferedImage compose(java.awt.image.BufferedImage source,int size){
        if((size!=16&&size!=64)||source.getWidth()!=8*size||source.getHeight()!=8*size)throw new IllegalArgumentException("boss hall atlas dimensions");
        java.awt.image.BufferedImage out=new java.awt.image.BufferedImage(9*size,9*size,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.image.BufferedImage art=size==64?frieze():null;
        for(int i=0;i<TILES.length;i++)for(int y=0;y<size;y++)for(int x=0;x<size;x++){
            int tile=TILES[i],c=source.getRGB(tile%8*size+x,tile/8*size+y),gx=i%9*size+x,gy=i/9*size+y;
            if(art!=null&&i<72&&i/9>0&&i/9<7&&(i%9<3||i%9>5)&&(c>>>24)==255){
                int p=art.getRGB(gx,gy),distance=Math.min(Math.min(gy-64,447-gy),gx<192?191-gx:gx-384);
                int r=c>>>16&255,green=c>>>8&255,b=c&255,lum=(r*3+green*6+b)/10;
                // The old voids, glowing signs and state indicators remain intact.
                if(lum>20&&lum<185&&Math.max(r,Math.max(green,b))-Math.min(r,Math.min(green,b))<105){
                    double weight=.72*(p>>>24)/255.0*Math.max(0,Math.min(1,distance/22.));c=blend(c,p,weight);
                }
            }
            out.setRGB(gx,gy,c);
        }
        return out;
    }
}
