/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import java.io.*;
import java.util.*;

/** Integration smoke test on real engine classes. No GL, Android or actor loop.
 * Round trips use the production compressed JSON bundle format. */
public final class AbyssIntegrationCheck {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    private static Bundle bytes(Bundle b)throws IOException{
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        check(Bundle.write(b,out,true),"bundle encoding");
        return Bundle.read(new ByteArrayInputStream(out.toByteArray()));
    }
    private static <T extends Bundlable> T copy(T x,Class<T> cls)throws IOException{
        Bundle b=new Bundle();b.put("object",x);
        Bundlable y=bytes(b).get("object");
        check(cls.isInstance(y),"restore actual "+cls.getSimpleName());return cls.cast(y);
    }
    private static void talent(Hero h,int tier,Talent t,int points){
        check(h.talents.get(tier).containsKey(t),"registered talent "+t.name());
        h.talents.get(tier).put(t,points);
    }
    private static void testHeroes()throws IOException{
        check(HeroClass.values().length==7,"seven classes");
        for(HeroClass c:HeroClass.values()){
            check(c.spritesheet()!=null&&c.masteryBadge()!=null,"class assets and badge");
            check(c.subClasses().length==2&&c.armorAbilities().length==3,"subclasses and armor abilities");
            for(HeroSubClass sub:c.subClasses())for(ArmorAbility ability:c.armorAbilities()){
                ArrayList<LinkedHashMap<Talent,Integer>> t=new ArrayList<>();
                Talent.initClassTalents(c,t);Talent.initSubclassTalents(sub,t);Talent.initArmorTalents(ability,t);
                check(t.size()==4&&t.get(0).size()==4&&t.get(1).size()==5&&t.get(2).size()==5&&t.get(3).size()==4,"complete tree "+c+"/"+sub);
            }
        }
        for(HeroSubClass sub:HeroClass.ARTIFICER.subClasses())for(ArmorAbility ability:HeroClass.ARTIFICER.armorAbilities()){
            Hero h=new Hero();Dungeon.hero=h;h.heroClass=HeroClass.ARTIFICER;h.subClass=sub;h.armorAbility=ability;
            h.abyssRunId="integration-run";h.abyssKnownTraps=5;h.abyssChestMask=(1<<2)|(1<<6);h.HP=13;h.HT=24;
            Talent.initClassTalents(h);Talent.initSubclassTalents(h);Talent.initArmorTalents(h);
            talent(h,0,Talent.TRAP_POWER,2);talent(h,1,Talent.TRAP_FROST,2);talent(h,2,Talent.TRAP_CAPACITY,3);
            talent(h,2,sub==HeroSubClass.SAPPER?Talent.SAPPER_FORCE:Talent.MECH_CYCLE,3);
            talent(h,3,Talent.FORGE_RANGE,2);
            // Real Hero bundle, including belongings, talents and concrete armor ability.
            Hero restored=copy(h,Hero.class);Dungeon.hero=restored;
            check(restored.heroClass==HeroClass.ARTIFICER&&restored.subClass==sub,"class persists");
            check(restored.armorAbility!=null&&restored.armorAbility.getClass()==ability.getClass(),"ability persists");
            check(restored.HP==13&&restored.HT==24&&restored.abyssKnownTraps==5&&"integration-run".equals(restored.abyssRunId),"hero state persists");
            check(restored.abyssChestMask==h.abyssChestMask,"chest budget persists");
            check(restored.talents.equals(h.talents),"all talent ranks persist");
            check(ArtificerTraits.capacity()==5&&ArtificerTraits.frost()==4,"restored talent effects");
            check(ArtificerTraits.damage(0)==(sub==HeroSubClass.SAPPER?5:3),"specialization damage");
            check(ArtificerTraits.cooldown()==(sub==HeroSubClass.MECHANIST?2:3),"specialization cooldown");
        }
    }
    private static void testTraps()throws IOException{
        Hero h=new Hero();Dungeon.hero=h;h.heroClass=HeroClass.WARRIOR;h.abyssRunId="known-traps";
        Talent.initClassTalents(h);
        Set<Integer> images=new HashSet<>();
        for(int k=0;k<TrapRules.COUNT;k++){
            TrapItem unknown=new TrapItem(k,3);
            check(!unknown.isIdentified(),"unknown at pickup");
            images.add(unknown.image());String label=unknown.name();
            TrapItem restored=copy(unknown,TrapItem.class);
            check(!restored.isIdentified()&&restored.image()==unknown.image()&&restored.name().equals(label),"unknown appearance persists");
            restored.identify(false);
            check(restored.isIdentified()&&restored.image()==ItemSpriteSheet.ABYSS_TRAP_IDENTIFIED+k,"identified sprite");
            check(new TrapItem(k,3).isIdentified(),"same type recognized");
            TrapItem known=copy(restored,TrapItem.class);
            check(known.desc().contains("3/"+TrapRules.hp(k)),"item integrity persists");
            TrapDevice device=new TrapDevice();device.configure(k,3);device.pos=42+k;
            TrapDevice loaded=copy(device,TrapDevice.class);
            check(loaded.HP==3&&loaded.HT==TrapRules.hp(k)&&loaded.pos==42+k&&loaded.name().equals(TrapRules.name(k)),"deployed device persists");
            loaded.repair(99);
            check(loaded.HP==loaded.HT,"repair bounded");
            check(ArtificerTraits.damage(k)==TrapRules.damage(k),"ordinary class base damage");
        }
        check(images.size()==3&&h.abyssKnownTraps==7,"three distinct types known");
    }
    private static void testArena()throws IOException{
        RelayLever lever=new RelayLever();lever.pos=66;lever.configure(34,40,98);lever.configureArena(32,31);
        Bundle data=new Bundle();lever.storeInBundle(data);
        data.put("abyss_entry_hp",20);data.put("abyss_arena_boon",3);data.put("abyss_reward_boon",2);
        RelayLever restored=new RelayLever();restored.restoreFromBundle(bytes(data));
        Bundle checkData=new Bundle();restored.storeInBundle(checkData);
        check(checkData.getInt("abyss_arena_door")==32&&checkData.getInt("abyss_arena_outside")==31,"arena exit persists");
        check(checkData.getInt("abyss_entry_hp")==20&&checkData.getInt("abyss_arena_boon")==3&&checkData.getInt("abyss_reward_boon")==2,"entry and rewards persist");
        WaveState wave=WaveState.arena();check(wave.startWave(),"arena starts");
        check(wave.tick()&&wave.spawn(1),"first spawn");
        Bundle b=new Bundle();b.put("wave",WaveStateCodec.encode(wave));
        WaveState saved=WaveStateCodec.decode(bytes(b).getString("wave"));
        check(saved.activeCount()==1&&saved.pending()==1,"ongoing wave persists");
        check(saved.failArena()&&WaveState.restoredHealth(20,24)==6,"terminal defeat and penalty");
        check(!saved.rewardAvailable()&&!saved.startWave(),"no retry or reward on defeat");
    }
    private static void testChestElite()throws IOException{
        com.shatteredpixel.shatteredpixeldungeon.abyss.events.ChestElite elite=new com.shatteredpixel.shatteredpixeldungeon.abyss.events.ChestElite();
        elite.configure(9,new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger());elite.HP=12;elite.pos=43;
        com.shatteredpixel.shatteredpixeldungeon.abyss.events.ChestElite loaded=copy(elite,com.shatteredpixel.shatteredpixeldungeon.abyss.events.ChestElite.class);
        check(loaded.HT==45&&loaded.HP==12&&loaded.pos==43,"elite actor persists");
        check(loaded.reward() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger,"elite loot persists");
    }
    public static void main(String[] args)throws Exception{
        try{testHeroes();testTraps();testArena();testChestElite();}
        finally{Dungeon.hero=null;Actor.clear();}
        System.out.println("AbyssIntegrationCheck: "+n+" checks passed (engine objects and compressed bundles)");
    }
}
