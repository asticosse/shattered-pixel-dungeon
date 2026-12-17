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
    private static int crowns,diagonals,vaults,sideRuns,compactCliffs,nativeDecks,chasmRoomDecks,blockedTimber,eternalFire;
    private static void classifyBlocker(Level l,int cell){
        blockedTimber++;
        com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob fire=l.blobs.get(
            com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom.EternalFire.class);
        boolean active=fire!=null && fire.volume>0 && fire.cur[cell]>0;
        if(active){
            eternalFire++;
            require(!l.passable[cell] && !l.avoid[cell],"fire barrier no longer blocks movement");
        }
        System.out.println("Native EMPTY_SP blocker seed="+Dungeon.seed+" floor="+Dungeon.depth+" cell="+cell
                +" eternalFire="+active+" solid="+l.solid[cell]+" avoid="+l.avoid[cell]);
    }
    private static int relief(Level l,Region r){
        if(r==Region.PRISON)return 0;
        boolean compact=r==Region.CITY||r==Region.HALLS;
        int[] before=l.map.clone(),frames=new int[l.length()];
        boolean[] passable=l.passable.clone(),pit=l.pit.clone();
        RegionalRenderCache c=new RegionalRenderCache(r);
        require(c.ensureFresh(l.map,l.width())==1,"first composition absent");
        require(c.ensureFresh(l.map,l.width())==-1,"unnecessary recheck on second layer");
        for(int i=0;i<frames.length;i++){
            int top=c.overlay(i);
            frames[i]=c.ground(i);
            int lip=compact?19:140;
            boolean vault=compact?top>=120&&top<=130:(top==16||top==32||top==79||top==111||top>=160&&top<=166);
            boolean sideRun=compact?top>=88&&top<=102:top>=168&&top<=182;
            require(top==-1 || vault || sideRun || (top>=(compact?12:129)&&top<lip+19),"invalid wall overlay");
            if(sideRun){
                int direction=(top-(compact?88:168))/5;
                int expected=direction==0?129:direction==1?130:132;
                require(PrisonLayout.sideWallFrame(l.map,l.width(),i)==expected&&frames[i]==-1,"side run outside wall");
                sideRuns++;
            }
            if(vault){
                int t=l.map[i];
                require(t==Terrain.WALL||t==Terrain.WALL_DECO||t==Terrain.SECRET_DOOR,"vault outside wall");
                require(i+l.width()<l.length()&&c.ground(i)<0&&c.ground(i+l.width())>=0&&c.ground(i+l.width())<12,"vault lacks lower facade");
                vaults++;
            }
            if(top>=lip&&top<lip+4){
                require(PrisonLayout.crown(l.map,l.width(),i)>=0,"native overhang incorrectly suppressed");
                crowns++;
            }
            if(!vault&&!sideRun&&top>=lip+4)diagonals++;
            int cell=l.map[i];
            if(cell==Terrain.ENTRANCE||cell==Terrain.EXIT||cell==Terrain.DOOR||cell==Terrain.LOCKED_DOOR
                    ||cell==Terrain.CRYSTAL_DOOR||cell==Terrain.PEDESTAL||cell==Terrain.BOOKSHELF)
                require(top==-1 && frames[i]==-1,"landmark obscured");
        }
        require(Arrays.equals(before,l.map)&&Arrays.equals(passable,l.passable)&&Arrays.equals(pit,l.pit),"decoration changes gameplay");
        int bridge=0;
        for(int i=0;i<frames.length;i++){
            int t=frames[i];require(t>=-1&&(compact?(t<12||t>=40&&t<=85||t>=104&&t<=118):t<140),"invalid atlas frame");
            if(compact&&t>=104&&t<=118){
                require(l.map[i]==Terrain.CHASM&&l.pit[i],"compact cliff outside actual chasm");
                compactCliffs++;
            }
            if(t>=136 && r==Region.CAVES){
                int across=t<138?l.width():1;
                require(l.map[i]==Terrain.EMPTY_SP && !l.pit[i] && l.insideMap(i)
                    && l.map[i-across]==Terrain.CHASM && l.map[i+across]==Terrain.CHASM,"invalid cave deck");
                nativeDecks++;
                if(l instanceof RegularLevel && ((RegularLevel)l).room(i) instanceof
                        com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ChasmBridgeRoom)chasmRoomDecks++;
            } else if(t>=136){
                require(r==Region.SEWERS&&l.map[i]==Terrain.EMPTY_SP&&l.insideMap(i),"painted wood on non-special or border cell");
                // A visual replacement of the native EMPTY_SP timber is not a new bridge.
                // Live blockers can override passability; the earlier array equality check
                // is the correct invariant. Preserve blockers and document their presence.
                if(!l.passable[i])classifyBlocker(l,i);
            }
            if(t>=12&&t<=15){
                require(r==Region.CAVES&&!l.pit[i]&&(l.passable[i]||l.avoid[i]),"bridge outside walkable route");
                bridge++;
            }
        }
        return bridge;
    }
    // A repeatable source for offline comparisons. No player saves or actors exported.
    private static void export(Path output,Level l,long seed,int depth)throws Exception{
        StringBuilder text=new StringBuilder();
        text.append(seed).append(' ').append(depth).append(' ').append(l.width()).append(' ').append(l.height()).append('\n');
        for(int i=0;i<l.length();i++)text.append(l.map[i]).append((i+1)%l.width()==0?'\n':' ');
        Files.writeString(output.resolve("map-"+seed+"-"+depth+".txt"),text);
        // Inspect generated terrain only. No saves, actor IDs or inventory contents.
        StringBuilder grass=new StringBuilder("cell terrain blocksSight occupied heap\n");
        for(int i=0;i<l.length();i++){
            int t=l.map[i];
            if(t!=Terrain.GRASS && t!=Terrain.HIGH_GRASS)continue;
            grass.append(i).append(' ').append(t).append(' ').append(l.losBlocking[i]?1:0)
                .append(' ').append(l.findMob(i)!=null?1:0).append(' ').append(l.heaps.get(i)!=null?1:0).append('\n');
        }
        Files.writeString(output.resolve("grass-"+seed+"-"+depth+".txt"),grass);
    }

    private static void run(Path output,boolean replay)throws Exception{
        Files.createDirectories(output);
        Path profile=Files.createTempDirectory("abyss-generation-profile-");
        FileUtils.setDefaultFileProperties(com.badlogic.gdx.Files.FileType.Absolute,profile.toString()+java.io.File.separator);
        new Game(null,null);
        Game.version="0.1.0-alpha.35-ENCRE-INDEV";
        Game.versionCode=972;
        SPDSettings.challenges(0);
        Journal.loadGlobal();
        StringBuilder report=new StringBuilder("seed floor width height class wandmakers blacksmiths bridges organicCorners organicWideCorners organicPassageTurns\n");
        int[] contours=new int[5];
        int[] directions=new int[4]; // north, east, south, west
        int normal=0;
        int maps=0,bridges=0,organic=0,wide=0,passages=0,buttresses=0;
        for(long seed:replay?new long[]{1}:new long[]{1,17,42,1001,17923,77777}){
            Dungeon.level=null;Dungeon.seed=seed;Dungeon.daily=false;Dungeon.dailyReplay=false;
            GamesInProgress.selectedClass=HeroClass.WARRIOR;
            Dungeon.init();
            int wandmakers=0,smiths=0;
            for(int d:replay?new int[]{1}:new int[]{1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25}){
                Dungeon.depth=d;Dungeon.branch=0;
                Level l=Dungeon.newLevel();
                Dungeon.level=l;Dungeon.hero.pos=l.entrance();
                require(l.map.length==l.width()*l.height(),"invalid map size");
                require(d!=6||l instanceof PrisonLevel,"floor 6 not prison");
                require(d<7||d>9||l instanceof CavesLevel,"upper caves routing failed");
                require(d!=10||l instanceof PrisonBossLevel,"floor 10 boss missing");
                Class<?> expected=d<=4?SewerLevel.class:d==5?SewerBossLevel.class:d==6?PrisonLevel.class
                    :d==10?PrisonBossLevel.class:d<15?CavesLevel.class:d==15?CavesBossLevel.class
                    :d<20?CityLevel.class:d==20?CityBossLevel.class:d<25?HallsLevel.class:HallsBossLevel.class;
                require(l.getClass()==expected,"incorrect level class "+l.getClass().getSimpleName());
                if(d==15||d==20||d==25){
                    require(l.entrance()>=0&&l.entrance()<l.length(),"boss entrance outside map");
                    int exits=0;
                    for(LevelTransition t:l.transitions)if(t.type==LevelTransition.Type.REGULAR_EXIT){
                        require(t.destDepth==d+1&&t.destBranch==0,"incorrect boss descent");exits++;
                    }
                    require(exits==1,"missing boss descent");
                }
                if(l instanceof RegularLevel)regular(l,d);
                else if(d==10)require(((PrisonBossLevel)l).state()==PrisonBossLevel.State.START,"incorrect initial boss state");
                int wand=(int)l.mobs.stream().filter(m->m instanceof Wandmaker).count();
                int smith=(int)l.mobs.stream().filter(m->m instanceof Blacksmith).count();
                require(wand==0||d>=7&&d<=9,"wandmaker outside intended region");
                require(smith==0||d>=12&&d<=14,"blacksmith outside intended floors");
                wandmakers+=wand;smiths+=smith;
                int b=relief(l,Region.at(d,0));bridges+=b;maps++;
                if(l instanceof RegularLevel){
                    int changed=((RegularLevel)l).contourCells;
                    require(changed==0 || (d>5 && d%5!=0),"contour on protected level");
                    contours[Region.at(d,0).splash-1]+=changed;
                }
                if(d%5!=0){
                    normal++;
                    int w=l.width(),start=l.entrance(),end=l.exit();
                    int dx=end%w-start%w,dy=end/w-start/w;
                    // Assign exact diagonals clockwise, preserving rotational symmetry.
                    double angle=Math.atan2(dx,-dy);
                    directions[Math.floorMod((int)Math.round(angle/(Math.PI/2)),4)]++;
                }
                export(output,l,seed,d);
                int corners=l instanceof SewerLevel?((SewerLevel)l).organicCorners:0;
                int projections=l instanceof SewerLevel?((SewerLevel)l).organicButtresses:0;
                require((corners==0 && projections==0) || (d>=1 && d<=4 && l.getClass()==SewerLevel.class),
                        "changed room on protected floor");
                if(corners+projections>0)System.out.println("Sewer contours seed="+seed+" depth="+d+
                        " corners="+corners+" projections="+projections);
                buttresses+=projections;
                organic+=corners;
                int wideCorners=l instanceof SewerLevel?((SewerLevel)l).organicWideCorners:0;
                require(wideCorners>=0&&wideCorners<=corners,"invalid wide corner count");
                require(wideCorners==0||d>=1&&d<=4,"wide corner on protected floor");
                wide+=wideCorners;
                int turns=l instanceof RegularLevel?((RegularLevel)l).organicPassageTurns:0;
                require(turns>=0&&(turns==0||l.getClass()==SewerLevel.class||l.getClass()==CavesLevel.class),"passage outside ordinary sewer/cave floor");
                passages+=turns;
                report.append(seed).append(' ').append(d).append(' ').append(l.width()).append(' ').append(l.height()).append(' ')
                    .append(l.getClass().getSimpleName()).append(' ').append(wand).append(' ').append(smith).append(' ').append(b).append(' ').append(corners).append(' ').append(wideCorners).append(' ').append(turns).append('\n');
            }
            if(replay){
                Files.writeString(output.resolve("generated-levels.txt"),report);
                Dungeon.level=null;Dungeon.hero=null;Actor.clear();return;
            }
            require(wandmakers==1,"expected one wandmaker, got "+wandmakers);
            require(smiths==1,"expected one blacksmith, got "+smiths);
        }
        System.out.println("Extra contour cells "+java.util.Arrays.toString(contours));
        require(contours[1]+contours[2]+contours[3]+contours[4]>0,"missing regional contours");
        System.out.println("Exit directions N E S W "+java.util.Arrays.toString(directions));
        require(normal==120,"incomplete ordinary floor sample");
        // Detect a forced heading without imposing quotas on any single run.
        for(int count:directions){
            require(count>0 && count<normal/2,"missing or dominant exit direction");
        }
        require(maps==150,"incomplete 25-floor matrix");
        require(organic>0,"organic pass did not reach any actual sewer room");
        require(crowns>0 && diagonals>0 && vaults>0 && sideRuns>0,"generated maps lack regional volumes");
        require(chasmRoomDecks>0,"no native ChasmBridgeRoom deck in sample");
        require(compactCliffs>0,"no city or halls cliff in sample");
        String coverage="crowns="+crowns+" diagonalJoints="+diagonals+" vaults="+vaults+" sideRuns="+sideRuns+" compactCliffs="+compactCliffs+" specialCaveDecks="+nativeDecks
            +" inChasmBridgeRoom="+chasmRoomDecks+" blockedTimber="+blockedTimber
            +" eternalFire="+eternalFire;
        System.out.println(coverage);
        Files.writeString(output.resolve("volumes.txt"),coverage+"\n");
        Files.writeString(output.resolve("generated-levels.txt"),report);
        System.out.println("RegionalGenerationCheck: "+maps+" real levels, "+assertions+" assertions, "+bridges+" bridge cells, "+organic+" organic corners, "+wide+" wide corners, "+passages+" widened turns, "+buttresses+" buttresses");
        Dungeon.level=null;Dungeon.hero=null;Actor.clear();
    }
    public static void main(String[] args)throws Exception{
        Path output=Path.of(args[0]);
        boolean replay=args.length>1&&"replay".equals(args[1]);
        java.io.PrintStream original=System.out;
        java.io.PrintStream trace=null;
        if(replay){
            Files.createDirectories(output);
            trace=new java.io.PrintStream(Files.newOutputStream(output.resolve("trace.txt")),true,"UTF-8");
            System.setOut(trace);
        }
        HeadlessApplicationConfiguration config=new HeadlessApplicationConfiguration();
        config.preferencesDirectory=Files.createTempDirectory("abyss-generation-prefs-").toString()+java.io.File.separator;
        CompletableFuture<Void> done=new CompletableFuture<>();
        new HeadlessApplication(new ApplicationAdapter(){
            @Override public void create(){
                try{run(output,replay);done.complete(null);}
                catch(Throwable t){done.completeExceptionally(t);}
                finally{Gdx.app.exit();}
            }
        },config);
        try{done.get(120,TimeUnit.SECONDS);}
        catch(Exception e){e.printStackTrace();System.exit(1);}
        finally{if(trace!=null){System.setOut(original);trace.close();}}
    }
}
