/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AbyssInvaderSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/** Wave enemy with dedicated HD animated sprites and native combat. */
public class RelayInvader extends Mob {
    {
        spriteClass = AbyssInvaderSprite.Basic.class;
        HP = HT = 6;
        defenseSkill = 2;
        EXP = 0;
        maxLvl = 0;
        state = HUNTING;
    }
    public static class Swift extends RelayInvader {
        { spriteClass=AbyssInvaderSprite.Swift.class; HP=HT=5; baseSpeed=1.5f; }
        @Override public String name(){return "Assaillant rapide";}
        @Override public String description(){return "Plus rapide, mais fragile. Les runes de givre ralentissent sa progression.";}
    }
    public static class Guard extends RelayInvader {
        { spriteClass=AbyssInvaderSprite.Guard.class; HP=HT=10; baseSpeed=0.8f; }
        @Override public int damageRoll(){return RegionDefenseRules.damage(Dungeon.depth,3);}
        @Override public String name(){return "Assaillant lourd";}
        @Override public String description(){return "Plus résistant et plus dangereux au contact, mais lent.";}
    }
    public static class Saboteur extends RelayInvader {
        { spriteClass=AbyssInvaderSprite.Saboteur.class; HP=HT=7; }
        @Override public String name(){return "Saboteur";}
        @Override public String description(){return "Neutralise les tours dans un rayon de 2 cases tant qu'il est vivant.";}
    }
    public static class Charger extends RelayInvader {
        { spriteClass=AbyssInvaderSprite.Charger.class; HP=HT=8; baseSpeed=0.8f; }
        private int prepared=-1;
        @Override public String name(){return "Bélier";}
        @Override public String description(){return "Prépare sa charge pendant un tour avant de frapper sa cible pour "+RegionDefenseRules.damage(Dungeon.depth,5)+" dégâts de base. Éloignez-vous ou éliminez-le.";}
        @Override public int damageRoll(){return RegionDefenseRules.damage(Dungeon.depth,5);}
        @Override public boolean charging(){return prepared>=0;}
        @Override protected boolean doAttack(Char enemy){
            if(prepared!=enemy.id()){
                prepared=enemy.id();
                GLog.w("Le bélier prépare sa charge !");
                if(sprite!=null)sprite.showStatus(0xffaa44,"CHARGE !");
                spend(TICK);return true;
            }
            prepared=-1;
            return super.doAttack(enemy);
        }
        @Override protected Char chooseEnemy(){
            Char e=super.chooseEnemy();
            if(e==null||e.id()!=prepared||!Dungeon.level.adjacent(pos,e.pos))prepared=-1;
            return e;
        }
        @Override public void storeInBundle(com.watabou.utils.Bundle b){super.storeInBundle(b);b.put("abyss_charge",prepared);}
        @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);prepared=b.contains("abyss_charge")?b.getInt("abyss_charge"):-1;}
    }
    public static class Champion extends RelayInvader {
        { spriteClass=AbyssInvaderSprite.Champion.class; HP=HT=18; baseSpeed=0.9f; }
        @Override public int damageRoll(){return RegionDefenseRules.damage(Dungeon.depth,6);}
        @Override public String name(){return "Champion maudit";}
        @Override public String description(){return Dungeon.level!=null&&Dungeon.level.abyssRelay!=null&&Dungeon.level.abyssRelay.isArena()?"Champion de l’épreuve ultime. Sa défaite ouvre le choix de récompense élite.":"Dernier assaillant renforcé du pacte de la horde. Ne donne pas de récompense supplémentaire.";}
    }
    public static class Protector extends RelayInvader {
        { spriteClass=AbyssInvaderSprite.Protector.class; HP=HT=12; baseSpeed=0.8f; }
        @Override public String name(){return "Protecteur";}
        @Override public String description(){return "Réduit de 2 les dégâts des balistes sur les autres assaillants à une case (minimum 1).";}
    }
    @Override public String name() { return "Assaillant du relais"; }
    @Override public String description() { return Dungeon.level!=null&&Dungeon.level.abyssRelay!=null&&Dungeon.level.abyssRelay.isArena()?"Assaillant de l’arène : traque le héros.":"Cherche à détruire le relais et attaque le héros à proximité."; }
    public boolean charging(){return false;}
    public boolean intendsHero(){WaveState wave=Dungeon.level.abyssRelay;return wave!=null&&(wave.isArena()||!wave.intact())||Dungeon.hero!=null&&Dungeon.hero.isAlive()&&Dungeon.hero.invisible<=0&&Dungeon.level.adjacent(pos,Dungeon.hero.pos);}
    public String tacticalIntent(){
        WaveState wave=Dungeon.level.abyssRelay;
        boolean heroTarget=intendsHero();
        String target=heroTarget?"le héros":"le pylône";
        if(charging())return "charge préparée, attaque prévue si la cible reste à portée";
        if(this instanceof Saboteur)return "neutralise les tours à 2 cases et poursuit "+target;
        if(this instanceof Protector)return "protège les alliés proches et poursuit "+target;
        if(this instanceof Charger)return "cherche à charger "+target;
        return "poursuit "+target;
    }
    @Override public String info(){return super.info()+"\n\nIntention : "+tacticalIntent()+".";}
    @Override public int damageRoll() { return RegionDefenseRules.damage(Dungeon.depth,2); }
    @Override public int attackSkill(Char target) { return RegionDefenseRules.accuracy(Dungeon.depth,8); }
    @Override public float spawningWeight() { return 0; }
    @Override public boolean reset() { return true; }
    @Override public void rollToDropLoot() { /* No farming wave loot. */ }

    @Override protected Char chooseEnemy() {
        WaveState wave=Dungeon.level.abyssRelay;
        if(wave!=null&&(wave.isArena()||!wave.intact())&&Dungeon.hero!=null&&Dungeon.hero.isAlive()){
            if(wave.isArena()&&!Dungeon.level.adjacent(pos,Dungeon.hero.pos))for(Mob m:Dungeon.level.mobs)
                if(m instanceof TrapDevice&&m.isAlive()&&Dungeon.level.adjacent(pos,m.pos)){target=m.pos;state=HUNTING;return m;}
            target=Dungeon.hero.pos;state=HUNTING;return Dungeon.hero;
        }
        if (Dungeon.hero != null && Dungeon.hero.isAlive() && Dungeon.hero.invisible <= 0
                && Dungeon.level.adjacent(pos, Dungeon.hero.pos)) return Dungeon.hero;
        for (Mob mob : Dungeon.level.mobs) {
            if (mob instanceof RelayLever && mob.isAlive()) {
                target = mob.pos;
                if (state == WANDERING || state == SLEEPING) state = HUNTING;
                return mob;
            }
        }
        return super.chooseEnemy();
    }
    public void dismiss(){
        if(!Dungeon.level.mobs.contains(this))return;
        destroy();
        if(sprite!=null)sprite.killAndErase();
        next();
    }
    @Override public void destroy() {
        WaveState s = Dungeon.level.abyssRelay;
        boolean victory = false;
        if (s != null && s.removeEnemy(id())) {
            victory = s.phase() == WaveState.Phase.VICTORY;
            if(s.isArena()&&s.phase()==WaveState.Phase.CHOICE)GLog.i("Vague terminée. Revenez à l’autel pour choisir votre récompense ou continuer.");
        }
        // Relay waves are not a source of normal monster kills, badges or Monk energy.
        alignment = Alignment.NEUTRAL;
        super.destroy();
        if (victory) {
            GLog.i("Troisième vague repoussée ! Coffre de défense obtenu.");
            for(Mob mob:Dungeon.level.mobs)if(mob instanceof RelayLever)((RelayLever)mob).ensureReward();
        }
    }
}
