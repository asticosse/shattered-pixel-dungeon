/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;

import java.util.Random;

public final class ArenaBlessings {
    private ArenaBlessings() {}
    public enum Entry {
        PROTECTION(1,"Protection : 6 points de bouclier"),
        HASTE(2,"Élan : hâte 8 tours"),
        LOOT(3,"Butin : qualité améliorée"),
        BLESS(4,"Précision : bénédiction 12 tours"),
        ARMOR(5,"Écorce : armure temporaire"),
        ADRENALINE(6,"Furie : adrénaline 5 tours");
        public final int id;
        public final String label;
        Entry(int id,String label){this.id=id;this.label=label;}
    }
    public enum Reward {
        ADRENALINE(1,"Adrénaline","Déplacement ×2, attaque ×1,5."),
        HASTE(2,"Hâte","Déplacement ×3."),
        BLESS(3,"Bénédiction","Précision et esquive +25 %."),
        STAMINA(4,"Endurance","Déplacement +50 %."),
        INVISIBILITY(5,"Invisibilité","Discrétion ; la plupart des attaques et sorts l’annulent."),
        LEVITATION(6,"Lévitation","Survole gouffres et pièges au sol."),
        MIND_VISION(7,"Vision spirituelle","Révèle les créatures de l’étage."),
        RECHARGING(8,"Recharge","Recharge accélérée des baguettes et bâtons.");
        public final int id;
        public final String label,description;
        Reward(int id,String label,String description){this.id=id;this.label=label;this.description=description;}
        public static Reward fromId(int id){for(Reward r:values())if(r.id==id)return r;return ADRENALINE;}
    }
    public static Entry entry(int id){for(Entry e:Entry.values())if(e.id==id)return e;return null;}
    public static Entry[] offer(long seed){
        Entry[] pool=Entry.values();
        Random random=new Random(seed);
        for(int i=pool.length-1;i>1;i--){int j=1+random.nextInt(i);Entry t=pool[i];pool[i]=pool[j];pool[j]=t;}
        return new Entry[]{Entry.PROTECTION,pool[1],pool[2]};
    }
    public static Reward[] rewardOffer(long seed,int wave,boolean major){
        Reward[] pool=Reward.values();
        Random random=new Random(seed ^ (0x9E3779B97F4A7C15L*Math.max(1,Math.min(4,wave))) ^ (major?0xD1B54A32D192ED03L:0L));
        for(int i=pool.length-1;i>0;i--){int j=random.nextInt(i+1);Reward t=pool[i];pool[i]=pool[j];pool[j]=t;}
        return new Reward[]{pool[0],pool[1],pool[2]};
    }
    public static int duration(int wave,boolean major){return major?100:20+10*Math.max(1,Math.min(4,wave));}
}
