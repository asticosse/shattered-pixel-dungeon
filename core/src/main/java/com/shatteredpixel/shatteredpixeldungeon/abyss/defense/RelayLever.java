/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.abyss.progression.BastionTalents;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AbyssPylonSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/** Relay has a dedicated stateful sprite. The existing Actor scheduler owns time. */
public class RelayLever extends NPC {
    private int spawnA = -1, spawnB = -1, rewardAnchor = -1;
    private int anchor(Level l){return rewardAnchor>=0?rewardAnchor:l.exit();}
    private int arenaDoor=-1,arenaOutside=-1,entryHp=0,arenaBoon=0;
    private boolean eliteBoon;
    private int rewardBoon;
    public void configureArena(int door,int outside){arenaDoor=door;arenaOutside=outside;budget=new DefenseBudget(8); /* inert legacy ledger */}
    private boolean arena(){return Dungeon.level!=null&&Dungeon.level.abyssRelay!=null&&Dungeon.level.abyssRelay.isArena();}
    private boolean alternate; // retained for old saves
    public int[] visualCorners(){return corners();}
    public int[] visualTowers(){return budget.cells();}
    public int visualRank(int cell){return budget.rankAt(cell);}
    public DefenseBudget.Kind visualKind(int cell){return budget.kindAt(cell);}
    private int[] corners(){Level l=Dungeon.level;return CornerSpawn.corners(spawnA,spawnB,anchor(l),l.width(),l.height());}
    private boolean spawnCorner(int c){for(int corner:corners())if(corner==c)return true;return false;}
    private CommandState commands=new CommandState();
    private int guardian(){return Dungeon.hero==null?0:Dungeon.hero.abyssGuardian;}
    private int repairAmount(){return com.shatteredpixel.shatteredpixeldungeon.abyss.progression.GuardianTalents.repair(guardian(),ClassDefenseTalents.repair(BastionTalents.repair(talents())));}
    private int talents(){return Dungeon.hero==null?0:Dungeon.hero.abyssBastion;}
    private DefenseBudget budget = new DefenseBudget();
    {
        spriteClass = AbyssPylonSprite.class;
        HP = HT = WaveState.MAX_HP;
        properties.add(Property.IMMOVABLE);
        properties.add(Property.INORGANIC);
    }

    public void configure(int a, int b) { configure(a,b,-1); }
    public void configure(int a,int b,int anchor) { spawnA=a;spawnB=b;rewardAnchor=anchor;budget=new DefenseBudget(5+(Dungeon.hero!=null?Dungeon.hero.abyssCampMaterials:0)); }
    public boolean collectMaterial(int amount) { return budget.collect(amount); }
    @Override public String name() { return arena()?"Autel de l’épreuve":"Pylône des Abysses"; }
    @Override public String description() { return arena()?"Affrontez jusqu’à trois vagues, puis un champion facultatif. Choisissez de partir après chaque vague.":"Rencontre facultative : repoussez trois vagues pour obtenir un coffre. Les escaliers restent accessibles."; }
    @Override public boolean reset() { return true; }
    @Override public float spawningWeight() { return 0; }
    @Override public boolean add(Buff buff) { return false; }
    @Override public int defenseSkill(Char enemy) { return 0; }
    @Override public int drRoll() { return 0; }
    @Override public boolean isInvulnerable(Class effect) { return arena() || effect == null || !RelayInvader.class.isAssignableFrom(effect); }

    @Override public void damage(int amount, Object source) {
        WaveState s = Dungeon.level.abyssRelay;
        if (s == null || !(source instanceof RelayInvader) || amount <= 0) return;
        if (s.damageRelay(com.shatteredpixel.shatteredpixeldungeon.abyss.progression.GuardianTalents.relayDamage(guardian(),ClassDefenseTalents.relayMitigation(ClassDefenseTalents.relayDamage(amount)),Dungeon.hero!=null&&Dungeon.hero.isAlive()&&Dungeon.level.distance(Dungeon.hero.pos,pos)<=2))) {
            HP = Math.max(1, s.relayHp());
            if (!s.intact()) {
                finishDefeat();
                GLog.w("Pylône détruit : défense perdue, assaillants dissipés. Aucun coffre.");
            }
        }
    }

    @Override public boolean interact(Char ch) {
        if (ch != Dungeon.hero || Dungeon.level.abyssRelay == null) return true;
        Game.runOnRenderThread(new com.watabou.utils.Callback() {
            @Override public void call() { openMenu(); }
        });
        return true;
    }

    private boolean available() {
        return Dungeon.level != null && Dungeon.hero != null && Dungeon.hero.isAlive()
                && Dungeon.hero.ready && Dungeon.level.mobs.contains(this)
                && Dungeon.level.adjacent(Dungeon.hero.pos, pos) && Dungeon.level.abyssRelay != null;
    }

    private boolean insideArena(int cell){
        Level l=Dungeon.level;
        if(!l.insideMap(cell)||spawnA<0||spawnB<0||rewardAnchor<0)return false;
        int w=l.width(),x=cell%w,y=cell/w;
        return x>=Math.min(spawnA%w,spawnB%w)&&x<=Math.max(spawnA%w,spawnB%w)&&y>=spawnA/w&&y<=rewardAnchor/w+1;
    }
    private void seal(boolean sealed){
        if(!Dungeon.level.insideMap(arenaDoor))return;
        int terrain=sealed?Terrain.WALL:Terrain.DOOR;
        if(Dungeon.level.map[arenaDoor]!=terrain){Level.set(arenaDoor,terrain);GameScene.updateMap(arenaDoor);}
    }
    private static RelayLever arenaLever(){
        if(Dungeon.level==null||Dungeon.level.abyssRelay==null||!Dungeon.level.abyssRelay.isArena())return null;
        for(Mob mob:Dungeon.level.mobs)if(mob instanceof RelayLever)return (RelayLever)mob;
        return null;
    }
    public static boolean reservedArenaCell(int cell){RelayLever l=arenaLever();return l!=null&&(cell==l.arenaDoor||l.spawnCorner(cell));}
    public static void heroEnteredCell(){
        RelayLever lever=arenaLever();if(lever==null||Dungeon.hero==null)return;
        WaveState s=Dungeon.level.abyssRelay;
        if(s.phase()==WaveState.Phase.PREPARATION){
            if(lever.insideArena(Dungeon.hero.pos)){if(lever.entryHp<=0)lever.entryHp=Dungeon.hero.HP;}
            else if(Dungeon.hero.pos!=lever.arenaDoor)lever.entryHp=0;
        }else if((s.phase()==WaveState.Phase.ACTIVE||s.phase()==WaveState.Phase.CHOICE)&&!lever.insideArena(Dungeon.hero.pos)){
            if(s.failArena()){lever.finishDefeat();lever.seal(true);GLog.w("Épreuve abandonnée : l’autel est scellé.");}
        }
    }
    private boolean safeOutside(int cell){
        Level l=Dungeon.level;
        return l.insideMap(cell)&&cell!=arenaDoor&&!insideArena(cell)&&l.passable[cell]&&!l.solid[cell]&&!l.pit[cell]&&!l.avoid[cell]
            &&l.traps.get(cell)==null&&l.plants.get(cell)==null&&Actor.findChar(cell)==null;
    }
    private int escapeCell(){
        Level l=Dungeon.level;
        if(safeOutside(arenaOutside))return arenaOutside;
        int best=-1,dist=Integer.MAX_VALUE;
        for(int c=0;c<l.length();c++)if(safeOutside(c)){
            int d=l.distance(arenaOutside>=0&&arenaOutside<l.length()?arenaOutside:pos,c);
            if(d<dist){best=c;dist=d;}
        }
        return best;
    }
    public static boolean rescueArena(Hero hero){
        RelayLever lever=arenaLever();
        if(lever==null||hero!=Dungeon.hero||!lever.insideArena(hero.pos)||lever.entryHp<=0)return false;
        WaveState s=Dungeon.level.abyssRelay;
        if(s.phase()!=WaveState.Phase.ACTIVE&&s.phase()!=WaveState.Phase.CHOICE)return false;
        int destination=lever.escapeCell();if(destination<0||!s.failArena())return false;
        hero.HP=WaveState.restoredHealth(lever.entryHp,hero.HT);
        hero.interrupt();
        lever.finishDefeat();lever.seal(true);
        Buff.prolong(hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability.class,3f);
        com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(hero,destination);
        Dungeon.observe();GameScene.updateFog();
        GLog.w("L’épreuve vous rejette. Vous conservez seulement un tiers de vos PV d’entrée. La salle est scellée.");
        return true;
    }
    private void openArenaMenu(WaveState s){
        if(s.phase()==WaveState.Phase.VICTORY){ensureReward();GLog.i("Épreuve terminée.");return;}
        if(s.phase()==WaveState.Phase.DEFEAT){GLog.w("Épreuve scellée.");return;}
        if(s.phase()==WaveState.Phase.ACTIVE){GLog.i("Vague %d/4 : %d ennemi(s).",s.wave(),s.pending()+s.activeCount());return;}
        if(s.phase()==WaveState.Phase.PREPARATION){
            long seed=(((long)pos)<<32)^Dungeon.depth;
            if(Dungeon.hero.abyssRunId!=null)seed^=Dungeon.hero.abyssRunId.hashCode();
            final ArenaBlessings.Entry[] offer=ArenaBlessings.offer(seed);
            GameScene.show(new WndOptions("Épreuve des Abysses","Trois vagues de 2, 3 et 4 adversaires (2 simultanés maximum), puis un champion facultatif. En cas de mort : éjection avec un tiers de vos PV d’entrée (minimum 1). Choisissez une faveur.",
                offer[0].label,offer[1].label,offer[2].label,"Annuler"){
                @Override protected void onSelect(int i){if(i<0||i>2||!available()||s.phase()!=WaveState.Phase.PREPARATION||!insideArena(Dungeon.hero.pos))return;
                    if(entryHp<=0)entryHp=Dungeon.hero.HP;
                    arenaBoon=offer[i].id;if(!s.startWave())return;
                    seal(true);
                    applyEntry(offer[i]);
                    GLog.i("Vague 1/4.");Dungeon.hero.spendAndNext(1f);
                }
            });return;
        }
        if(s.wave()==4){
            GameScene.show(new WndOptions("Champion vaincu","Choisissez votre récompense élite.","Équipement amélioré","Bénédiction majeure","Plus tard"){
                @Override protected void onSelect(int i){if(i<0||i>1||!available()||s.phase()!=WaveState.Phase.CHOICE)return;chooseRewardBoon(s,i==1);}
            });
        }else{
            final int wave=s.wave();
            GameScene.show(new WndOptions("Vague "+wave+" réussie","Emportez le coffre actuel ou risquez-le pour une meilleure récompense.",
                "Encaisser et quitter",wave==3?"Défier le champion":"Vague suivante","Plus tard"){
                @Override protected void onSelect(int i){if(!available()||s.phase()!=WaveState.Phase.CHOICE||s.wave()!=wave)return;
                    if(i==0)chooseRewardBoon(s,false);else if(i==1&&s.startWave()){GLog.i("Vague %d/4.",s.wave());Dungeon.hero.spendAndNext(1f);}
                }
            });
        }
    }
    private void applyEntry(ArenaBlessings.Entry entry){
        Hero hero=Dungeon.hero;
        switch(entry){
            case PROTECTION:Buff.affect(hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier.class).incShield(6);break;
            case HASTE:Buff.prolong(hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste.class,8f);break;
            case BLESS:Buff.prolong(hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless.class,12f);break;
            case ARMOR:com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin.conditionallyAppend(hero,3,3);break;
            case ADRENALINE:Buff.prolong(hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline.class,5f);break;
            default:break;
        }
    }
    private void chooseRewardBoon(WaveState s,boolean major){
        final int wave=s.wave(),turns=ArenaBlessings.duration(wave,major);
        long seed=(((long)pos)<<32)^Dungeon.depth;
        if(Dungeon.hero.abyssRunId!=null)seed^=Dungeon.hero.abyssRunId.hashCode();
        final ArenaBlessings.Reward[] options=ArenaBlessings.rewardOffer(seed,wave,major);
        StringBuilder details=new StringBuilder("Choisissez une faveur de "+turns+" tours. Aucun PV restauré.");
        for(ArenaBlessings.Reward r:options)details.append("\n\n").append(r.label).append(" : ").append(r.description);
        GameScene.show(new WndOptions("Faveur de victoire",details.toString(),
            options[0].label,options[1].label,options[2].label,"Retour"){
            @Override protected void onSelect(int i){
                if(i<0||i>=options.length||!available()||s.phase()!=WaveState.Phase.CHOICE||s.wave()!=wave)return;
                eliteBoon=major;rewardBoon=options[i].id;finishArena(s);
            }
        });
    }
    private void applyRewardBoon(int wave){
        float turns=ArenaBlessings.duration(wave,eliteBoon);
        switch(ArenaBlessings.Reward.fromId(rewardBoon)){
            case HASTE:Buff.prolong(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste.class,turns);break;
            case BLESS:Buff.prolong(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless.class,turns);break;
            case STAMINA:Buff.prolong(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina.class,turns);break;
            case INVISIBILITY:Buff.prolong(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility.class,turns);break;
            case LEVITATION:Buff.prolong(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation.class,turns);break;
            case MIND_VISION:Buff.prolong(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision.class,turns);Dungeon.observe();GameScene.updateFog();break;
            case RECHARGING:Buff.prolong(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging.class,turns);break;
            default:Buff.prolong(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline.class,turns);break;
        }
    }
    private void finishArena(WaveState s){
        if(!s.finishArena())return;
        seal(false);ensureReward();
        Dungeon.hero.spendAndNext(1f);
    }

    private void openMenu() {
        if (!available()) return;
        WaveState s = Dungeon.level.abyssRelay;
        if(s.isArena()){openArenaMenu(s);return;}
        if (s.phase() == WaveState.Phase.VICTORY) {
            ensureReward();
            GLog.i("Défense réussie : coffre bonus.");
            return;
        }
        if(!s.intact()){GLog.w("Défense terminée : pylône détruit. Aucun coffre.");return;}
        String launch = "Lancer les vagues";
        String status = "Matériaux : " + budget.remaining() + "/" + budget.total() + ". Relais : " + s.relayHp()
                + "/30 PV. Vague : " + s.wave() + "/3. Ennemis : " + (s.pending()+s.activeCount())
                + ". Ordres : "+(commands.remaining()==0?"prêts":commands.remaining()+" tour(s) de recharge")+". Apparitions : 4 angles aléatoires." + " Chaque action de construction consomme un tour.";
        GameScene.show(new WndOptions("Défense du relais", status,
                launch, "Construire", "Gérer les tours", "Réparer le relais", "Commander les tours", "Menaces visibles", "Fermer") {
            @Override protected boolean enabled(int index) {
                if (index == 0) return ExitDefenseRules.canPull(s);
                if (index == 1) return budget.remaining() >= DefenseBudget.Kind.FROST.cost;
                if (index == 2) return budget.cells().length>0;
                if (index == 3) return canRepair();
                if (index == 4) return commandReady()&&budget.cells().length>0;
                return true;
            }
            @Override protected void onSelect(int index) {
                if (!available()) return;
                if (index == 0) launch();
                else if (index == 1) constructionMenu();
                else if (index == 2) selectTower();
                else if (index == 3) repairMenu();
                else if (index == 4) commandMenu();
                else if (index == 5) threatMenu();
            }
        });
    }

    private int commandCooldown(){return CommandState.COOLDOWN-(ArmorDefenseTalents.points(Dungeon.hero,ArmorDefenseTalents.Effect.cooldown)>=2?1:0);}
    private boolean commandReady(){
        if(!available())return false;
        WaveState s=Dungeon.level.abyssRelay;
        return commands.available(s.phase()==WaveState.Phase.ACTIVE,s.intact());
    }
    private int terrainFor(DefenseBudget.Kind kind,int cell){return TowerArt.terrain(kind.ordinal(),Math.max(1,budget.rankAt(cell)));}
    private static int legacyTerrain(DefenseBudget.Kind kind){return kind==DefenseBudget.Kind.TESLA?Terrain.STATUE:kind==DefenseBudget.Kind.BALLISTA?Terrain.STATUE_SP:Terrain.PEDESTAL;}
    private boolean matchesTerrain(DefenseBudget.Kind kind,int cell){
        return kind!=null&&(Dungeon.level.map[cell]==terrainFor(kind,cell)||Dungeon.level.map[cell]==legacyTerrain(kind));
    }
    private void refreshTowerTerrain(){
        for(int cell:budget.cells()){
            if(!Dungeon.level.insideMap(cell))continue;
            DefenseBudget.Kind k=budget.kindAt(cell);
            if(k!=null&&Dungeon.level.map[cell]==legacyTerrain(k)){
                Level.set(cell,terrainFor(k,cell));GameScene.updateMap(cell);
            }
        }
    }
    private static String towerName(DefenseBudget.Kind kind){return kind==DefenseBudget.Kind.TESLA?"Bobine électrique":kind==DefenseBudget.Kind.BALLISTA?"Baliste":"Rune de givre";}
    private boolean operational(int cell,DefenseBudget.Kind kind){
        Level l=Dungeon.level;
        if(!l.insideMap(cell)||budget.kindAt(cell)!=kind||!matchesTerrain(kind,cell))return false;
        for(Mob mob:l.mobs)if(mob instanceof RelayInvader.Saboteur&&mob.isAlive()&&l.distance(cell,mob.pos)<=2)return false;
        return true;
    }
    private int ballistaRange(){return ClassDefenseTalents.ballistaRange(BastionTalents.ballistaRange(talents()));}
    private int ballistaDamage(){return ClassDefenseTalents.ballistaDamage(BastionTalents.ballistaDamage(talents()));}
    private int frostRadius(){return ClassDefenseTalents.frostRadius(BastionTalents.frostRadius(talents()));}
    private int frostDuration(){return ClassDefenseTalents.frostDuration(BastionTalents.frostDuration(talents()));}
    private int towerDamage(int cell){return TowerRules.damage(ballistaDamage(),budget.rankAt(cell));}
    private int towerRange(int cell){return TowerRules.range(ballistaRange(),budget.rankAt(cell));}
    private int towerFrostRadius(int cell){return TowerRules.frostRadius(frostRadius(),budget.rankAt(cell));}
    private int towerFrostDuration(int cell){return TowerRules.frostDuration(frostDuration(),budget.rankAt(cell));}
    private boolean canShoot(int cell,RelayInvader target){
        return operational(cell,DefenseBudget.Kind.BALLISTA)&&target.isAlive()&&
            Dungeon.level.distance(cell,target.pos)<=towerRange(cell)&&
            new Ballistica(cell,target.pos,Ballistica.PROJECTILE).collisionPos==target.pos;
    }
    private int protectedDamage(RelayInvader target,int damage){
        for(Mob mob:Dungeon.level.mobs)if(mob instanceof RelayInvader.Protector&&mob!=target&&mob.isAlive()&&Dungeon.level.distance(target.pos,mob.pos)<=1)return Math.max(1,damage-2);
        return damage;
    }
    private ArrayList<RelayInvader> visibleInvaders(){
        ArrayList<RelayInvader> result=new ArrayList<>();
        Level l=Dungeon.level;
        for(Mob mob:l.mobs)if(mob instanceof RelayInvader&&mob.isAlive()&&l.insideMap(mob.pos)&&l.heroFOV[mob.pos]&&mob.invisible<=0)result.add((RelayInvader)mob);
        return result;
    }
    private int shots(RelayInvader target){
        int count=0;for(int c:budget.cells())if(canShoot(c,target))count++;return count;
    }
    private ArrayList<RelayInvader> surgeTargets(){
        ArrayList<RelayInvader> targets=new ArrayList<>();
        for(RelayInvader mob:visibleInvaders())for(int c:budget.cells())
            if(operational(c,DefenseBudget.Kind.FROST)&&Dungeon.level.distance(c,mob.pos)<=CommandState.surgeRadius(towerFrostRadius(c))){targets.add(mob);break;}
        return targets;
    }
    private void commandMenu(){
        if(!commandReady())return;
        boolean volley=false;for(RelayInvader mob:visibleInvaders())if(shots(mob)>0){volley=true;break;}
        final boolean canVolley=volley,canSurge=!surgeTargets().isEmpty();
        GameScene.show(new WndOptions("Ordres tactiques","1 tour du héros, aucun matériau. Recharge commune : "+commandCooldown()+" tours du relais. Les tours sabotées ne répondent pas.",
            "Tir concentré","Onde de givre","Annuler"){
            @Override protected boolean enabled(int i){return i==0?canVolley:i!=1||canSurge;}
            @Override protected void onSelect(int i){
                if(!commandReady())return;
                if(i==0)selectVolley();
                if(i==1)surge();
            }
        });
    }
    private void selectVolley(){
        if(!commandReady())return;
        GameScene.selectCell(new CellSelector.Listener(){
            private int selected=-1;
            @Override public boolean keepSelecting(){return true;}
            @Override public String prompt(){return "Tir concentré : touchez un ennemi, puis retouchez-le pour confirmer.";}
            @Override public void onSelect(Integer cell){
                GameScene.clearAbyssGrid();
                if(cell==null)return;
                if(!commandReady()){GameScene.ready();return;}
                Char ch=Actor.findChar(cell);
                if(!(ch instanceof RelayInvader)||!visibleInvaders().contains(ch)||shots((RelayInvader)ch)==0){
                    selected=-1;GLog.w("Aucune baliste opérationnelle ne peut atteindre cette cible.");drawVolleyTargets();return;
                }
                RelayInvader mob=(RelayInvader)ch;
                if(selected==cell){GameScene.ready();volley(mob);return;}
                selected=cell;drawVolleyTargets();
                GameScene.abyssGridCell(cell,0xfff7cf71,true);
                int damage=0;for(int c:budget.cells())if(canShoot(c,mob))damage+=protectedDamage(mob,towerDamage(c));
                GLog.i("%s : %d tir(s), %d dégâts estimés au total. Retouchez pour confirmer.",mob.name(),shots(mob),damage);
            }
        });
        drawVolleyTargets();
    }
    private void drawVolleyTargets(){
        for(RelayInvader mob:visibleInvaders())if(shots(mob)>0)GameScene.abyssGridCell(mob.pos,0xff69c8ff,true);
    }
    private void volley(RelayInvader target){
        if(!commandReady()||!visibleInvaders().contains(target))return;
        ArrayList<Integer> cells=new ArrayList<>();
        for(int cell:budget.cells())if(canShoot(cell,target))cells.add(cell);
        if(!commands.use(true,true,cells.size(),commandCooldown()))return;
        for(int cell:cells){
            if(!target.isAlive()||!canShoot(cell,target)||Dungeon.level.abyssRelay.phase()!=WaveState.Phase.ACTIVE)break;
            TowerFx.shot(cell,target.pos,false);
            target.damage(protectedDamage(target,CommandState.focusedDamage(towerDamage(cell))),this);
        }
        GLog.i("Tir concentré ! Recharge des ordres : %d.",commands.remaining());
        Dungeon.hero.spendAndNext(1f);
    }
    private void surge(){
        if(!commandReady())return;
        ArrayList<RelayInvader> targets=surgeTargets();
        if(!commands.use(true,true,targets.size(),commandCooldown()))return;
        for(RelayInvader mob:targets){
            int duration=0;
            for(int c:budget.cells())if(operational(c,DefenseBudget.Kind.FROST)&&Dungeon.level.distance(c,mob.pos)<=CommandState.surgeRadius(towerFrostRadius(c)))
                duration=Math.max(duration,CommandState.surgeDuration(towerFrostDuration(c)));
            if(duration>0)Buff.prolong(mob,RelayFrost.class,duration);
            TowerFx.frost(mob.pos);
        }
        GLog.i("Onde de givre : %d ennemi(s) ralentis. Recharge : %d.",targets.size(),commands.remaining());
        Dungeon.hero.spendAndNext(1f);
    }
    private void threatMenu(){
        if(!available())return;
        StringBuilder text=new StringBuilder("Intentions selon la situation actuelle, susceptibles de changer après votre action.");
        for(RelayInvader mob:visibleInvaders())text.append("\n\n").append(mob.name()).append(" — ").append(mob.HP).append(" PV : ").append(mob.tacticalIntent());
        if(visibleInvaders().isEmpty())text.append("\nAucun assaillant visible.");
        GameScene.show(new WndOptions("Menaces visibles",text.toString(),"Fermer"));
    }

    private void constructionMenu() {
        if(!available()) return;
        GameScene.show(new WndOptions("Construire", "Matériaux disponibles : "+budget.remaining()
                +". Baliste : tir à distance. Rune : ralentissement. Bobine : jusqu'à 3 ennemis proches, sans ligne de tir. Aperçu gratuit.",
                "Baliste — 5", "Rune de givre — 3", "Bobine électrique — 4", "Annuler") {
            @Override protected boolean enabled(int i) {
                return i==0?budget.remaining()>=5:i==1?budget.remaining()>=3:i!=2||budget.remaining()>=4;
            }
            @Override protected void onSelect(int i) {
                if(!available()) return;
                if(i==0) selectBuild(DefenseBudget.Kind.BALLISTA);
                if(i==1) selectBuild(DefenseBudget.Kind.FROST);
                if(i==2) selectBuild(DefenseBudget.Kind.TESLA);
            }
        });
    }

    private boolean canRepair() {
        if(!available()) return false;
        WaveState s=Dungeon.level.abyssRelay;
        return s.intact() && budget.remaining()>=1 && s.phase()==WaveState.Phase.ACTIVE && s.relayHp()<WaveState.MAX_HP;
    }
    private void repairMenu() {
        if(!canRepair()) return;
        int gain=Math.min(repairAmount(),WaveState.MAX_HP-Dungeon.level.abyssRelay.relayHp());
        GameScene.show(new WndOptions("Réparer le relais","Restaurer "+gain+" PV pour 1 matériau et 1 tour.",
                "Réparer","Annuler") {
            @Override protected void onSelect(int i) {
                if(i==0 && canRepair() && budget.spend(1)) {
                    WaveState s=Dungeon.level.abyssRelay;
                    s.repairRelay(repairAmount()); HP=s.relayHp();
                    GLog.i("Relais réparé : %d/30 PV.", HP);
                    Dungeon.hero.spendAndNext(1f);
                }
            }
        });
    }
    private boolean managementReady(){
        if(!available())return false;
        WaveState s=Dungeon.level.abyssRelay;
        return s.intact()&&s.phase()!=WaveState.Phase.VICTORY;
    }
    private boolean existingTower(int cell){
        if(!managementReady()||!Dungeon.level.insideMap(cell)||!Dungeon.level.heroFOV[cell])return false;
        DefenseBudget.Kind k=budget.kindAt(cell);
        return k!=null&&matchesTerrain(k,cell);
    }
    private void selectTower(){
        if(!managementReady())return;
        GameScene.selectCell(new CellSelector.Listener(){
            @Override public String prompt(){return "Choisissez une construction à inspecter.";}
            @Override public void onSelect(Integer cell){
                GameScene.clearAbyssGrid();
                if(cell==null)return;
                if(existingTower(cell))towerMenu(cell);else GLog.w("Aucune construction visible ici.");
            }
        });
        for(int c:budget.cells())if(existingTower(c))GameScene.abyssGridCell(c,0xff69c8ff,true);
    }
    private String stats(int cell){
        if(budget.kindAt(cell)==DefenseBudget.Kind.TESLA)return "Dégâts : "+TowerRules.teslaDamage(budget.rankAt(cell))+" | Rayon : "+TowerRules.teslaRadius(budget.rankAt(cell))+" cases | 3 cibles maximum.";
        if(budget.kindAt(cell)==DefenseBudget.Kind.BALLISTA)return "Dégâts : "+towerDamage(cell)+" | Portée : "+towerRange(cell)+" cases.";
        return "Rayon : "+towerFrostRadius(cell)+" | Durée : "+towerFrostDuration(cell)+" tours.";
    }
    private void towerMenu(int cell){
        if(!existingTower(cell))return;
        DefenseBudget.Kind k=budget.kindAt(cell);
        String name=towerName(k);
        boolean active=operational(cell,k);
        GameScene.show(new WndOptions(name+" — niv. "+budget.rankAt(cell),stats(cell)+"\n"+(active?"Opérationnelle.":"Neutralisée par un saboteur.")+
            "\nMatériaux : "+budget.remaining()+". Amélioration : 2 matériaux, 1 tour. Déplacement : jusqu'à 2 cases, 2 tours, gratuit. Amélioration non remboursée.",
            "Améliorer","Déplacer","Démonter","Fermer"){
            @Override protected boolean enabled(int i){
                if(i==0)return active&&budget.canUpgrade(cell);
                if(i==1)return movableTower(cell);
                if(i==2)return canDismantle(cell);
                return true;
            }
            @Override protected void onSelect(int i){
                if(i==0&&existingTower(cell)&&operational(cell,k)&&budget.upgrade(cell)){
                    Level.set(cell,terrainFor(k,cell));GameScene.updateMap(cell);
                    GLog.i("Construction améliorée au niveau 2. "+stats(cell));
                    Dungeon.hero.spendAndNext(1f);
                }else if(i==1&&movableTower(cell)){
                    selectMove(cell);
                }else if(i==2&&canDismantle(cell))confirmDismantle(cell);
            }
        });
    }
    private boolean movableTower(int cell){
        return existingTower(cell)&&Actor.findChar(cell)==null&&Dungeon.level.heaps.get(cell)==null&&Dungeon.level.traps.get(cell)==null&&Dungeon.level.plants.get(cell)==null;
    }
    private boolean validMove(int from,int to){
        return movableTower(from)&&from!=to&&Dungeon.level.insideMap(to)&&Dungeon.level.distance(from,to)<=TowerRules.MOVE_RADIUS
            &&validPlacement(to,budget.kindAt(from),from);
    }
    private void selectMove(int from){
        if(!movableTower(from))return;
        GameScene.selectCell(new CellSelector.Listener(){
            private int selected=-1;
            @Override public boolean keepSelecting(){return true;}
            @Override public String prompt(){return "Déplacement : destination à 2 cases maximum, puis retouchez-la. Retour = annuler.";}
            @Override public void onSelect(Integer cell){
                if(cell==null){GameScene.clearAbyssGrid();return;}
                if(!movableTower(from)){GameScene.ready();return;}
                if(!validMove(from,cell)){selected=-1;drawMove(from,-1);GLog.w("Destination impossible.");return;}
                if(selected==cell){
                    GameScene.ready();
                    if(validMove(from,cell)){
                        DefenseBudget.Kind k=budget.kindAt(from);
                        if(budget.move(from,cell)){
                            Level.set(from,Terrain.EMPTY_SP);Level.set(cell,terrainFor(k,cell));
                            GameScene.updateMap(from);GameScene.updateMap(cell);
                            Dungeon.observe();GameScene.updateFog();
                            GLog.i("Construction déplacée. Niveau et améliorations conservés.");
                            Dungeon.hero.spendAndNext(TowerRules.MOVE_TURNS);
                        }
                    }
                    return;
                }
                selected=cell;drawMove(from,cell);
                GLog.i("Destination sélectionnée : 2 tours, aucun matériau. Retouchez pour confirmer.");
            }
        });
        drawMove(from,-1);
    }
    private void drawMove(int from,int selected){
        GameScene.clearAbyssGrid();
        Level l=Dungeon.level;DefenseBudget.Kind kind=budget.kindAt(from);
        if(kind==null)return;
        int range=kind==DefenseBudget.Kind.TESLA?TowerRules.teslaRadius(budget.rankAt(from)):kind==DefenseBudget.Kind.BALLISTA?towerRange(from):towerFrostRadius(from);
        int w=l.width();
        int left=Math.min(spawnA%w,spawnB%w),right=Math.max(spawnA%w,spawnB%w);
        for(int y=spawnA/w;y<=anchor(l)/w+1;y++)for(int x=left;x<=right;x++){
            int c=y*w+x;
            if(!l.insideMap(c)||!l.heroFOV[c])continue;
            boolean valid=validMove(from,c);
            // Range envelope only: the original obstacle has not yet been removed.
            boolean covered=selected>=0&&(l.passable[c]||c==from)&&l.distance(selected,c)<=range;
            GameScene.abyssGridCell(c,c==selected?0xfff7cf71:c==from?0xffe6ad67:covered?0xff69c8ff:valid?0xff8ad5a1:0xff777777,c==selected||c==from||covered);
        }
    }
    private void confirmDismantle(int cell){
        if(!canDismantle(cell))return;
        GameScene.show(new WndOptions("Démonter","Récupérer "+budget.refundAt(cell)+" matériau(x). Amélioration non remboursée. 1 tour.","Démonter","Annuler"){
            @Override protected void onSelect(int i){
                if(i==0&&canDismantle(cell)&&budget.dismantle(cell)){
                    Level.set(cell,Terrain.EMPTY_SP);GameScene.updateMap(cell);
                    GLog.i("Démontage terminé. Matériaux : %d.",budget.remaining());
                    Dungeon.hero.spendAndNext(1f);
                }
            }
        });
    }
    private boolean canDismantle(int cell) {
        if(!available() || !Dungeon.level.insideMap(cell) || !Dungeon.level.heroFOV[cell]) return false;
        WaveState.Phase phase=Dungeon.level.abyssRelay.phase();
        DefenseBudget.Kind k=budget.kindAt(cell);
        return k!=null && Dungeon.level.abyssRelay.intact() && phase==WaveState.Phase.PREPARATION
            && Actor.findChar(cell)==null && Dungeon.level.heaps.get(cell)==null
            && Dungeon.level.traps.get(cell)==null && Dungeon.level.plants.get(cell)==null
            && matchesTerrain(k,cell);
    }
    private void launch() {
        if (!available()) return;
        WaveState s = Dungeon.level.abyssRelay;
        if (!ExitDefenseRules.canPull(s)) return;
        if (s.startWave()) {
            GLog.i("Défense lancée : vague 1/3.");
            Dungeon.hero.spendAndNext(1f);
        }
    }

    private void selectBuild(final DefenseBudget.Kind kind) {
        if(!available()) return;
        GameScene.selectCell(new CellSelector.Listener() {
            private int selected=-1;
            @Override public boolean keepSelecting(){return true;}
            @Override public String prompt(){return "Choisissez une case, puis touchez-la de nouveau pour construire. Retour = annuler.";}
            @Override public void onSelect(Integer cell){
                if(cell==null){GameScene.clearAbyssGrid();return;}
                if(!available()||!validBuild(cell,kind)){selected=-1;drawGrid(kind,-1);GLog.w("Placement refusé.");return;}
                if(selected==cell){
                    GameScene.ready();
                    build(cell,kind);
                    return;
                }
                selected=cell;
                drawGrid(kind,selected);
                GLog.i(towerName(kind)+" : "+kind.cost+" matériaux, 1 tour. Retouchez la case pour confirmer.");
            }
        });
        drawGrid(kind,-1);
    }
    private void drawGrid(DefenseBudget.Kind kind,int selected){
        GameScene.clearAbyssGrid();
        Level l=Dungeon.level;
        int w=l.width();
        int left=Math.min(spawnA%w,spawnB%w),right=Math.max(spawnA%w,spawnB%w);
        int top=spawnA/w,bottom=anchor(l)/w+1;
        int range=kind==DefenseBudget.Kind.TESLA?TowerRules.teslaRadius(1):kind==DefenseBudget.Kind.BALLISTA?ballistaRange():frostRadius();
        for(int y=top;y<=bottom;y++)for(int x=left;x<=right;x++){
            int c=y*w+x;
            if(!l.insideMap(c)||!l.heroFOV[c])continue;
            boolean valid=validBuild(c,kind);
            boolean covered=selected>=0&&l.passable[c]&&l.distance(selected,c)<=range&&
                (kind!=DefenseBudget.Kind.BALLISTA||new Ballistica(selected,c,Ballistica.PROJECTILE).collisionPos==c);
            GameScene.abyssGridCell(c,c==selected?0xfff7cf71:covered?0xff69c8ff:valid?0xff8ad5a1:0xff777777,c==selected||covered);
        }
    }
    private boolean validBuild(int cell, DefenseBudget.Kind kind) {
        return budget.canBuild(cell,kind)&&validPlacement(cell,kind,-1);
    }
    private boolean validPlacement(int cell,DefenseBudget.Kind kind,int movedFrom){
        if(!managementReady()||kind==null||budget.kindAt(cell)!=null)return false;
        Level l = Dungeon.level;
        if (!l.insideMap(cell) || !l.heroFOV[cell] || Actor.findChar(cell) != null
                || l.heaps.get(cell) != null || l.traps.get(cell) != null || l.plants.get(cell) != null) return false;
        int terrain = l.map[cell];
        if (terrain != Terrain.EMPTY_SP && terrain != Terrain.EMPTY && terrain != Terrain.EMPTY_DECO) return false;
        int w = l.width(), h = l.height(), exit = anchor(l);
        if (!l.insideMap(spawnA) || !l.insideMap(spawnB) || !l.insideMap(exit)) return false;
        int left = Math.min(spawnA % w, spawnB % w), right = Math.max(spawnA % w, spawnB % w);
        int top = spawnA / w, bottom = exit / w + 1;
        int x = cell % w, y = cell / w;
        if (x <= left || x >= right || y <= top || y >= bottom || cell == exit || cell == pos) return false;
        boolean[] floor = new boolean[l.length()], occupied = new boolean[l.length()], blocking = new boolean[l.length()];
        ArrayList<Integer> required = new ArrayList<>();
        for (int yy=top; yy<=bottom; yy++) for (int xx=left; xx<=right; xx++) {
            int c = yy*w+xx;
            if (!l.insideMap(c)) return false;
            floor[c] = l.passable[c] && !l.pit[c] && !l.solid[c];
            DefenseBudget.Kind built = budget.kindAt(c);
            if(c==movedFrom){floor[c]=true;}
            else if (built != null) {
                occupied[c] = true;
                blocking[c] = built.blocks;
                floor[c] = true;
            }
            if (floor[c] && !blocking[c] && (xx==left || xx==right || yy==top || yy==bottom)) required.add(c);
        }
        for(int corner:corners())required.add(corner); required.add(exit);
        for (Char ch : Actor.chars()) {
            if (ch.pos >= 0 && ch.pos < floor.length && floor[ch.pos] && ch.pos != pos) required.add(ch.pos);
        }
        int[] targets = new int[required.size()];
        for (int i=0;i<targets.length;i++) targets[i]=required.get(i);
        return PlacementRules.canPlace(w,h,floor,occupied,blocking,targets,pos,cell,kind.blocks);
    }

    private void build(int cell, DefenseBudget.Kind kind) {
        if (!validBuild(cell, kind) || !budget.build(cell, kind)) {
            GLog.w("Construction impossible : les conditions ont changé.");
            return;
        }
        Level.set(cell, terrainFor(kind,cell));
        GameScene.updateMap(cell);
        GLog.i("Construction terminée. Matériaux restants : %d.", budget.remaining());
        Dungeon.hero.spendAndNext(1f);
    }

    private void disableDefenses(){
        Level l=Dungeon.level;
        for(int cell:budget.cells()){
            if(!l.insideMap(cell))continue;
            DefenseBudget.Kind k=budget.kindAt(cell);
            if(matchesTerrain(k,cell)){
                Level.set(cell,Terrain.EMPTY_DECO);
                GameScene.updateMap(cell);
            }
        }
        for(Mob mob:l.mobs)if(mob instanceof RelayInvader)Buff.detach(mob,RelayFrost.class);
    }

    private void finishDefeat(){
        disableDefenses();
        // Copy because destroy removes the actor from the level. No death/loot/kill credit.
        for(Mob mob:new ArrayList<Mob>(Dungeon.level.mobs))
            if(mob instanceof RelayInvader)((RelayInvader)mob).dismiss();
    }

    private com.shatteredpixel.shatteredpixeldungeon.items.Item reward(){
        long seed=(((long)pos)<<32)^Dungeon.depth;
        if(Dungeon.hero!=null&&Dungeon.hero.abyssRunId!=null)seed^=Dungeon.hero.abyssRunId.hashCode();
        if(arena()){
            WaveState s=Dungeon.level.abyssRelay;
            int roll=new java.util.Random(seed).nextInt(6);
            int wave=s.wave(),tier=wave==4&&eliteBoon?3:wave;
            boolean gear=tier==4||tier==3&&roll>=2||tier==2&&roll>=4;
            if(gear){
                com.shatteredpixel.shatteredpixeldungeon.items.Item item;
                switch(new java.util.Random(seed^0x9E3779B97F4A7C15L).nextInt(3)){
                    case 0:item=com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomWeapon(true);break;
                    case 1:item=com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomArmor();break;
                    default:item=com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomUsingDefaults(com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.RING);
                }
                if(tier==4)item.upgrade(1);
                if(arenaBoon==3)item.upgrade(1);
                return item;
            }
            int amount=(50+25*Dungeon.depth)*(tier+1)/4;
            if(arenaBoon==3)amount=amount*5/4;
            return new com.shatteredpixel.shatteredpixeldungeon.items.Gold(amount);
        }
        switch(new java.util.Random(seed).nextInt(6)){
            case 3:return com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomWeapon(true);
            case 4:return com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomArmor();
            case 5:return com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomUsingDefaults(com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.RING);
            default:return new com.shatteredpixel.shatteredpixeldungeon.items.Gold(50+25*Dungeon.depth);
        }
    }

    public void ensureReward(){
        WaveState s=Dungeon.level.abyssRelay;
        if(s==null||!s.rewardAvailable())return;
        Level l=Dungeon.level;
        int w=l.width(),left=Math.min(spawnA%w,spawnB%w),right=Math.max(spawnA%w,spawnB%w);
        for(int radius=1;radius<=Math.max(w,l.height());radius++)for(int y=spawnA/w;y<=anchor(l)/w+1;y++)for(int x=left;x<=right;x++){
            int c=y*w+x;
            if(l.distance(pos,c)!=radius)continue;
            if(!l.insideMap(c)||!l.passable[c]||l.pit[c]||l.solid[c]||c==anchor(l)||spawnCorner(c)||c==pos||
                l.heaps.get(c)!=null||l.traps.get(c)!=null||l.plants.get(c)!=null||Actor.findChar(c)!=null)continue;
            com.shatteredpixel.shatteredpixeldungeon.items.Heap heap=l.drop(reward(),c);
            if(l.heaps.get(c)!=heap)continue;
            heap.type=com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.CHEST;
            if(heap.sprite!=null)heap.sprite.link();
            s.claimReward();
            if(s.isArena()){
                applyRewardBoon(s.wave());
                GLog.i("Épreuve réussie : coffre et bénédiction !");
            }else GLog.i("Pylône intact : un coffre bonus apparaît !");
            return;
        }
    }

    public static boolean technicalAccess(){
        if(Dungeon.hero==null||Dungeon.level==null||!Dungeon.hero.isAlive()||!Dungeon.hero.ready||Dungeon.daily||Dungeon.dailyReplay||Dungeon.branch!=0||Dungeon.level.abyssRelay==null)return false;
        if(Dungeon.level.abyssRelay.wave()!=0)return false;
        Level l=Dungeon.level;
        for(Mob mob:l.mobs)if(mob instanceof RelayLever){
            for(int c=0;c<l.length();c++)if(l.insideMap(c)&&l.adjacent(c,mob.pos)&&l.passable[c]&&!l.pit[c]&&!l.solid[c]&&!l.avoid[c]&&l.traps.get(c)==null&&l.plants.get(c)==null&&Actor.findChar(c)==null){
                Dungeon.hero.interrupt();
                com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(Dungeon.hero,c);
                Dungeon.observe();GameScene.updateFog();
                GLog.i("Accès technique : salle de défense.");
                return true;
            }
        }
        return false;
    }

    @Override protected boolean act() {
        WaveState s = Dungeon.level.abyssRelay;
        if (s != null) {
            HP = Math.max(1, s.relayHp());
            if(s.phase()==WaveState.Phase.DEFEAT){finishDefeat();if(s.isArena())seal(true);spend(TICK);return true;}
            if(s.phase()==WaveState.Phase.VICTORY)ensureReward();
            {
                // A transformed/removed actor must not leave the exit permanently locked.
                if (s.phase() == WaveState.Phase.ACTIVE) {
                    for (int id : s.snapshot().activeIds()) {
                        Actor actor = Actor.findById(id);
                        if (!(actor instanceof RelayInvader) || !Dungeon.level.mobs.contains(actor) || !((RelayInvader)actor).isAlive()) s.removeEnemy(id);
                    }
                }
                if (ExitDefenseRules.autoNext(s)) {
                    s.startWave();
                    GLog.i("Vague %d/3.", s.wave());
                }
                if (s.phase() == WaveState.Phase.ACTIVE) {
                    commands.tick();
                    if (s.tick()) spawn(s);
                    if(!s.isArena()&&s.intact()){refreshTowerTerrain();fireDefenses();}
                }
            }
        }
        spend(TICK);
        return true;
    }

    private boolean free(int cell) {
        return Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell] && !Dungeon.level.pit[cell] && Actor.findChar(cell) == null;
    }

    private void spawn(WaveState s) {
        int[] points=corners();
        if(points.length!=4)return;
        boolean[] available=new boolean[4];
        for(int i=0;i<4;i++)available[i]=free(points[i]);
        long seed=(((long)pos)<<32)^Dungeon.depth;
        if(Dungeon.hero!=null&&Dungeon.hero.abyssRunId!=null)seed^=Dungeon.hero.abyssRunId.hashCode();
        int cell=CornerSpawn.choose(points,available,seed,s.wave(),s.nextSpawnOrdinal());
        if (cell < 0) return;
        WaveRoster.Kind kind=s.isArena()?WaveRoster.arenaKind(Dungeon.depth,s.wave(),s.nextSpawnOrdinal()):WaveRoster.kind(Dungeon.depth,s.wave(),s.nextSpawnOrdinal());
        RelayInvader mob;
        switch(kind){
            case SWIFT:mob=new RelayInvader.Swift();break;
            case GUARD:mob=new RelayInvader.Guard();break;
            case SABOTEUR:mob=new RelayInvader.Saboteur();break;
            case CHARGER:mob=new RelayInvader.Charger();break;
            case PROTECTOR:mob=new RelayInvader.Protector();break;
            default:mob=new RelayInvader();
        }
        if(s.isArena()?s.wave()==4:Dungeon.hero!=null&&com.shatteredpixel.shatteredpixeldungeon.abyss.progression.PactRules.champion(Dungeon.hero.abyssPactKind(),s.wave(),s.nextSpawnOrdinal()))mob=new RelayInvader.Champion();
        mob.HP=mob.HT=RegionDefenseRules.health(Dungeon.depth,mob.HT);
        mob.pos = cell;
        GameScene.add(mob, 1f);
        if (s.spawn(mob.id())) {
            // Corner selection is derived from the run, wave and spawn ordinal.
            Dungeon.level.occupyCell(mob);
        } else {
            mob.alignment = Alignment.NEUTRAL;
            mob.die(this);
        }
    }

    private void fireDefenses() {
        for (int cell : budget.cells()) {
            if (Dungeon.level.abyssRelay.phase() != WaveState.Phase.ACTIVE) break;
            if (!Dungeon.level.insideMap(cell)) continue;
            boolean jammed=false;
            for(Mob mob:Dungeon.level.mobs)if(mob instanceof RelayInvader.Saboteur&&mob.isAlive()&&Dungeon.level.distance(cell,mob.pos)<=2){jammed=true;break;}
            if(jammed)continue;
            DefenseBudget.Kind kind = budget.kindAt(cell);
            if (kind == DefenseBudget.Kind.BALLISTA && matchesTerrain(kind,cell)) {
                RelayInvader target = null;
                int best = towerRange(cell)+1;
                for (Mob mob : Dungeon.level.mobs) {
                    if (!(mob instanceof RelayInvader) || !mob.isAlive()) continue;
                    int distance = Dungeon.level.distance(cell, mob.pos);
                    if (distance > towerRange(cell) || distance > best) continue;
                    if (new Ballistica(cell, mob.pos, Ballistica.PROJECTILE).collisionPos != mob.pos) continue;
                    if (target == null || distance < best || mob.id() < target.id()) {
                        best = distance;
                        target = (RelayInvader) mob;
                    }
                }
                if (target != null){TowerFx.shot(cell,target.pos,false);target.damage(protectedDamage(target,towerDamage(cell)),this);}
            } else if(kind==DefenseBudget.Kind.TESLA&&matchesTerrain(kind,cell)){
                ArrayList<RelayInvader> targets=new ArrayList<>();
                for(Mob mob:Dungeon.level.mobs)if(mob instanceof RelayInvader&&mob.isAlive()&&Dungeon.level.distance(cell,mob.pos)<=TowerRules.teslaRadius(budget.rankAt(cell)))targets.add((RelayInvader)mob);
                targets.sort(java.util.Comparator.comparingInt((RelayInvader m)->Dungeon.level.distance(cell,m.pos)).thenComparingInt(m->m.id()));
                for(int i=0;i<Math.min(TowerRules.TESLA_TARGETS,targets.size());i++){
                    RelayInvader mob=targets.get(i);
                    if(!mob.isAlive()||Dungeon.level.abyssRelay.phase()!=WaveState.Phase.ACTIVE)break;
                    TowerFx.shot(cell,mob.pos,true);
                    mob.damage(TowerRules.teslaDamage(budget.rankAt(cell)),this);
                }
            } else if (kind == DefenseBudget.Kind.FROST && matchesTerrain(kind,cell)) {
                for (Mob mob : Dungeon.level.mobs) {
                    if (mob instanceof RelayInvader && mob.isAlive() && Dungeon.level.distance(cell, mob.pos) <= towerFrostRadius(cell)){
                        if(mob.buff(RelayFrost.class)==null)TowerFx.frost(mob.pos);
                        Buff.prolong(mob, RelayFrost.class, towerFrostDuration(cell));
                    }
                }
            }
        }
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("abyss_spawn_a", spawnA);
        bundle.put("abyss_spawn_b", spawnB);
        bundle.put("abyss_reward_anchor",rewardAnchor);
        bundle.put("abyss_arena_door",arenaDoor);bundle.put("abyss_arena_outside",arenaOutside);bundle.put("abyss_entry_hp",entryHp);bundle.put("abyss_arena_boon",arenaBoon);bundle.put("abyss_elite_boon",eliteBoon);bundle.put("abyss_reward_boon",rewardBoon);
        bundle.put("abyss_alternate", alternate);
        bundle.put("abyss_commands",commands.remaining());
        bundle.put("abyss_builds", budget.encode());
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        spawnA = bundle.contains("abyss_spawn_a") ? bundle.getInt("abyss_spawn_a") : -1;
        spawnB = bundle.contains("abyss_spawn_b") ? bundle.getInt("abyss_spawn_b") : -1;
        rewardAnchor=bundle.contains("abyss_reward_anchor")?bundle.getInt("abyss_reward_anchor"):-1;
        arenaDoor=bundle.contains("abyss_arena_door")?bundle.getInt("abyss_arena_door"):-1;arenaOutside=bundle.contains("abyss_arena_outside")?bundle.getInt("abyss_arena_outside"):-1;entryHp=bundle.getInt("abyss_entry_hp");arenaBoon=bundle.getInt("abyss_arena_boon");eliteBoon=bundle.getBoolean("abyss_elite_boon");rewardBoon=bundle.getInt("abyss_reward_boon");
        alternate = bundle.getBoolean("abyss_alternate");
        commands=CommandState.restore(bundle.getInt("abyss_commands"));
        budget = bundle.contains("abyss_builds") ? DefenseBudget.decode(bundle.getString("abyss_builds")) : new DefenseBudget();
    }
}
