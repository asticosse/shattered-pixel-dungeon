// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.noosa.Game;
import com.watabou.utils.FileUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Real Dungeon.init/newLevel, with only the platform and file location isolated. */
public final class RegionalGenerationCheck {
    private static int assertions;
    private static void require(boolean value,String msg) {
        if(!value)throw new AssertionError("seed "+Dungeon.seed+", floor "+Dungeon.depth+": "+msg);
        assertions++;
    }
    private static boolean routeTile(Level l,int i,boolean structural){
        if(l.pit[i]||!l.insideMap(i))return false;
        int t=l.map[i];
        return l.passable[i]||l.avoid[i]||t==Terrain.LOCKED_DOOR||t==Terrain.HERO_LKD_DR||t==Terrain.CRYSTAL_DOOR||t==Terrain.LOCKED_EXIT||(structural&&(t==Terrain.SECRET_DOOR||t==Terrain.BARRICADE||t==Terrain.BOOKSHELF));
    }
    private static boolean[] reachable(Level l,int start,boolean structural){
        boolean[] seen=new boolean[l.length()];
        ArrayDeque<Integer> q=new ArrayDeque<>();
        q.add(start);seen[start]=true;
        int w=l.width();
        while(!q.isEmpty()){
            int i=q.remove();
            for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
                if(dx==0&&dy==0)continue;
                int x=i%w+dx,y=i/w+dy;
                if(x<0||y<0||x>=w||y>=l.height())continue;
                int n=y*w+x;
                if(!seen[n]&&routeTile(l,n,structural)){seen[n]=true;q.add(n);}
            }
        }
        return seen;
    }
    private static void regular(Level l,int d){
        int up=0,down=0;
        for(LevelTransition t:l.transitions){
            if(t.type==LevelTransition.Type.REGULAR_EXIT){
                down++;require(t.destDepth==d+1&&t.destBranch==0,"incorrect descent");
            }
            if(t.type==LevelTransition.Type.REGULAR_ENTRANCE||t.type==LevelTransition.Type.SURFACE){
                up++;require(t.destDepth==d-1&&t.destBranch==0,"incorrect entrance destination");
            }
        }
        require(up==1&&down==1,"ordinary floor must have one entrance and descent");
        require(l.insideMap(l.entrance())&&l.insideMap(l.exit()),"stairs outside playable map");
        boolean[] strict=reachable(l,l.entrance(),false), structural=reachable(l,l.entrance(),true);
        if(!strict[l.exit()]){
            System.out.println("Route diagnostic seed="+Dungeon.seed+" floor="+d+" after allowing searchable/burnable obstacles="+structural[l.exit()]);
            for(int y=0;y<l.height();y++){
                StringBuilder row=new StringBuilder();
                for(int x=0;x<l.width();x++){
                    int i=y*l.width()+x,t=l.map[i];
                    row.append(i==l.entrance()?'E':i==l.exit()?'X':strict[i]?'.':structural[i]?'o':t==Terrain.CHASM?'~':t==Terrain.SECRET_DOOR?'s':t==Terrain.BARRICADE?'b':t==Terrain.BOOKSHELF?'B':l.solid[i]?'#':'?');
                }
                System.out.println(row);
            }
        }
        require(structural[l.exit()],"no structural route even allowing searchable and burnable obstacles");
    }
    private static int relief(Level l,Region r){
        if(r!=Region.SEWERS&&r!=Region.CAVES)return 0;
        int[] before=l.map.clone(),frames=new int[l.length()];
        boolean[] passable=l.passable.clone(),pit=l.pit.clone();
        PrisonLayout.regionalRelief(l.map,l.width(),frames,r==Region.CAVES);
        require(Arrays.equals(before,l.map)&&Arrays.equals(passable,l.passable)&&Arrays.equals(pit,l.pit),"decoration changes gameplay");
        int bridge=0;
        for(int i=0;i<frames.length;i++){
            int t=frames[i];require(t>=-1&&t<144,"invalid atlas frame");
            if(t>=136){
                require(r==Region.SEWERS&&l.map[i]==Terrain.EMPTY_SP&&l.insideMap(i),"painted wood on non-special or border cell");
                // A visual replacement of the native EMPTY_SP timber is not a new bridge.
                // Live blockers can override passability; the earlier array equality check
                // is the correct invariant. Preserve blockers and document their presence.
                if(!l.passable[i])System.out.println("Native EMPTY_SP blocker seed="+Dungeon.seed+" floor="+Dungeon.depth+" cell="+i+" solid="+l.solid[i]+" avoid="+l.avoid[i]);
            }
            if(t>=12&&t<=15){
                require(r==Region.CAVES&&!l.pit[i]&&(l.passable[i]||l.avoid[i]),"bridge outside walkable route");
                bridge++;
            }
        }
        return bridge;
    }
    private static void run(Path output)throws Exception{
        Files.createDirectories(output);
        Path profile=Files.createTempDirectory("abyss-generation-profile-");
        FileUtils.setDefaultFileProperties(com.badlogic.gdx.Files.FileType.Absolute,profile.toString()+java.io.File.separator);
        new Game(null,null);
        Game.version="0.1.0-alpha.34-ENCRE-INDEV";
        Game.versionCode=971;
        SPDSettings.challenges(0);
        Journal.loadGlobal();
        StringBuilder report=new StringBuilder("seed floor width height class wandmakers blacksmiths bridges organicCorners\n");
        int maps=0,bridges=0,organic=0;
        for(long seed:new long[]{1,17,42,1001,17923,77777}){
            Dungeon.level=null;Dungeon.seed=seed;Dungeon.daily=false;Dungeon.dailyReplay=false;
            GamesInProgress.selectedClass=HeroClass.WARRIOR;
            Dungeon.init();
            int wandmakers=0,smiths=0;
            for(int d=1;d<=14;d++){
                Dungeon.depth=d;Dungeon.branch=0;
                Level l=Dungeon.newLevel();
                Dungeon.level=l;Dungeon.hero.pos=l.entrance();
                require(l.map.length==l.width()*l.height(),"invalid map size");
                require(d!=6||l instanceof PrisonLevel,"floor 6 not prison");
                require(d<7||d>9||l instanceof CavesLevel,"upper caves routing failed");
                require(d!=10||l instanceof PrisonBossLevel,"floor 10 boss missing");
                if(l instanceof RegularLevel)regular(l,d);
                else if(d==10)require(((PrisonBossLevel)l).state()==PrisonBossLevel.State.START,"incorrect initial boss state");
                int wand=(int)l.mobs.stream().filter(m->m instanceof Wandmaker).count();
                int smith=(int)l.mobs.stream().filter(m->m instanceof Blacksmith).count();
                require(wand==0||d>=7&&d<=9,"wandmaker outside intended region");
                require(smith==0||d>=12&&d<=14,"blacksmith outside intended floors");
                wandmakers+=wand;smiths+=smith;
                int b=relief(l,Region.at(d,0));bridges+=b;maps++;
                int corners=l instanceof SewerLevel?((SewerLevel)l).organicCorners:0;
                organic+=corners;
                report.append(seed).append(' ').append(d).append(' ').append(l.width()).append(' ').append(l.height()).append(' ')
                    .append(l.getClass().getSimpleName()).append(' ').append(wand).append(' ').append(smith).append(' ').append(b).append(' ').append(corners).append('\n');
            }
            require(wandmakers==1,"expected one wandmaker, got "+wandmakers);
            require(smiths==1,"expected one blacksmith, got "+smiths);
        }
        require(organic>0,"organic pass did not reach any actual sewer room");
        Files.writeString(output.resolve("generated-levels.txt"),report);
        System.out.println("RegionalGenerationCheck: "+maps+" real levels, "+assertions+" assertions, "+bridges+" bridge cells, "+organic+" organic corners");
        Dungeon.level=null;Dungeon.hero=null;Actor.clear();
    }
    public static void main(String[] args)throws Exception{
        Path output=Path.of(args[0]);
        HeadlessApplicationConfiguration config=new HeadlessApplicationConfiguration();
        config.preferencesDirectory=Files.createTempDirectory("abyss-generation-prefs-").toString()+java.io.File.separator;
        CompletableFuture<Void> done=new CompletableFuture<>();
        new HeadlessApplication(new ApplicationAdapter(){
            @Override public void create(){
                try{run(output);done.complete(null);}
                catch(Throwable t){done.completeExceptionally(t);}
                finally{Gdx.app.exit();}
            }
        },config);
        try{done.get(120,TimeUnit.SECONDS);}
        catch(Exception e){e.printStackTrace();System.exit(1);}
    }
}
