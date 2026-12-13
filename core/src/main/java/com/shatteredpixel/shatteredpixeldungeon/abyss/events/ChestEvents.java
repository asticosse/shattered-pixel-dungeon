/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.events;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.WaveState;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.DocumentPage;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.Guidebook;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import java.util.ArrayList;

/** Only ordinary chest openings. Never overrides locks, quests, arena rewards or daily runs. */
public final class ChestEvents {
    private ChestEvents(){}
    public static boolean ordinary(Heap heap){
        if(heap.type!=Heap.Type.CHEST||heap.haunted||heap.isEmpty())return false;
        for(Item item:heap.items)if(item.unique||item instanceof Key||item instanceof DocumentPage||item instanceof Guidebook)return false;
        return true;
    }
    private static boolean safe(Level l,int c){
        return l.insideMap(c)&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&!l.avoid[c]
            &&l.traps.get(c)==null&&l.plants.get(c)==null;
    }
    private static boolean vacant(Level l,int c){
        if(!safe(l,c)||Actor.findChar(c)!=null||l.heaps.get(c)!=null)return false;
        int t=l.map[c];return t==Terrain.EMPTY||t==Terrain.EMPTY_DECO||t==Terrain.EMPTY_SP;
    }
    private static boolean connected(Level l,int from,int to){
        if(!safe(l,from)||!safe(l,to))return false;
        boolean[] seen=new boolean[l.length()];int[] queue=new int[l.length()];
        int head=0,tail=0;queue[tail++]=from;seen[from]=true;
        int w=l.width();
        while(head<tail){
            int c=queue[head++];if(c==to)return true;
            for(int n:new int[]{c-w,c+w,c-1,c+1}){
                if(n<0||n>=seen.length||seen[n]||Math.abs(n%w-c%w)+Math.abs(n/w-c/w)!=1||!safe(l,n))continue;
                seen[n]=true;queue[tail++]=n;
            }
        }
        return false;
    }
    private static int[] encounter(RegularLevel l,Hero h){
        Room origin=l.room(h.pos),entrance=l.room(l.entrance()),exit=l.room(l.exit());
        for(Room room:l.rooms()){
            if(!(room instanceof StandardRoom)||room==origin||room==entrance||room==exit)continue;
            boolean occupied=false;
            for(Mob mob:l.mobs)if(l.room(mob.pos)==room){occupied=true;break;}
            if(occupied)continue;
            ArrayList<Integer> cells=new ArrayList<>();
            for(int c=0;c<l.length();c++)if(l.room(c)==room&&vacant(l,c))cells.add(c);
            for(int c:cells){
                if(l.distance(h.pos,c)<4||!connected(l,h.pos,c))continue;
                for(int target:cells){
                    int dist=l.distance(c,target);
                    if(dist>=2&&dist<=3&&connected(l,c,target))return new int[]{c,target};
                }
            }
        }
        return null;
    }
    public static void onOpened(Hero hero,Heap heap){
        if(hero!=Dungeon.hero||!hero.isAlive()||Dungeon.daily||Dungeon.dailyReplay||Dungeon.branch!=0
            ||!(Dungeon.level instanceof RegularLevel))return;
        final RegularLevel level=(RegularLevel)Dungeon.level;
        if(level.abyssRelay!=null&&(level.abyssRelay.phase()==WaveState.Phase.ACTIVE||level.abyssRelay.phase()==WaveState.Phase.CHOICE))return;
        Room room=level.room(heap.pos);
        if(!(room instanceof StandardRoom)||room==level.room(level.entrance())||room==level.room(level.exit()))return;
        int depth=Dungeon.depth;
        ChestEventRules.Kind kind=ChestEventRules.roll(hero.abyssRunId,depth,heap.pos,hero.abyssChestMask);
        if(kind==ChestEventRules.Kind.NONE)return;
        // Consume once before any side effects; persistent run mask prevents reload farming.
        hero.abyssChestMask=ChestEventRules.record(hero.abyssChestMask,depth);
        if(kind==ChestEventRules.Kind.MIMIC&&safe(level,heap.pos)&&Actor.findChar(heap.pos)==null){
            Mimic m=new Mimic();m.setLevel(Dungeon.scalingDepth());m.pos=heap.pos;
            m.items=new ArrayList<>(heap.items);
            m.alignment=Char.Alignment.ENEMY;m.state=m.HUNTING;
            heap.destroy();GameScene.add(m,1f);m.beckon(hero.pos);
            GLog.w("Le coffre prend vie ! Éliminez le mimic pour récupérer son contenu.");
            return;
        }
        if(kind==ChestEventRules.Kind.ELITE&&hero.HP>=Math.max(1,hero.HT/3)){
            int[] pair=encounter(level,hero);
            if(pair!=null){
                Item reward=(hero.abyssRunId.hashCode()&1)==0?Generator.randomWeapon(true):Generator.randomArmor();
                if(reward!=null&&!Challenges.isItemBlocked(reward)){
                    ChestElite elite=new ChestElite();elite.configure(depth,reward);elite.pos=pair[1];
                    ScrollOfTeleportation.appear(hero,pair[0]);
                    if(hero.pos==pair[0]){
                        GameScene.add(elite,1f);elite.beckon(hero.pos);
                        Dungeon.observe();GameScene.updateFog();
                        GLog.w("Le coffre vous transporte auprès d’un champion. Il laisse un équipement et une potion de soin. Votre coffre reste à son emplacement.");
                        return;
                    }
                }
            }
        }
        if(kind==ChestEventRules.Kind.CHOICE){
            final int cell=heap.pos,amount=ChestEventRules.gold(depth);
            Game.runOnRenderThread(new Callback(){
                @Override public void call(){
                    if(Dungeon.hero!=hero||Dungeon.level!=level||!hero.isAlive())return;
                    GameScene.show(new WndOptions("Offrande oubliée","Le coffre renferme une offrande. Choisissez un bonus ; le contenu initial reste disponible.",
                        amount+" pièces d’or","Une ration","Renoncer"){
                        private boolean resolved;
                        @Override protected void onSelect(int i){
                            if(resolved||Dungeon.hero!=hero||Dungeon.level!=level||!hero.isAlive())return;
                            resolved=true;
                            if(i==0)level.drop(new Gold().quantity(amount),cell).sprite.drop();
                            else if(i==1)level.drop(new Food(),cell).sprite.drop();
                        }
                    });
                }
            });
            return;
        }
        // Cache, or safe fallback if the mimic/teleport cannot be placed.
        level.drop(new Gold().quantity(ChestEventRules.gold(depth)),heap.pos).sprite.drop();
        GLog.i("Une cache secrète contient quelques pièces supplémentaires.");
    }
}
