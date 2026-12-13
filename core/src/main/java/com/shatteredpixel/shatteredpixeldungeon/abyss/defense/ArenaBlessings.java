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
        ADRENALINE(1,"Adrénaline"), HASTE(2,"Hâte"), BLESS(3,"Bénédiction");
        public final int id;
        public final String label;
        Reward(int id,String label){this.id=id;this.label=label;}
        public static Reward fromId(int id){for(Reward r:values())if(r.id==id)return r;return ADRENALINE;}
    }
    public static Entry entry(int id){for(Entry e:Entry.values())if(e.id==id)return e;return null;}
    public static Entry[] offer(long seed){
        Entry[] pool=Entry.values();
        Random random=new Random(seed);
        for(int i=pool.length-1;i>1;i--){int j=1+random.nextInt(i);Entry t=pool[i];pool[i]=pool[j];pool[j]=t;}
        return new Entry[]{Entry.PROTECTION,pool[1],pool[2]};
    }
    public static int duration(int wave,boolean major){return major?40:8+2*Math.max(1,Math.min(4,wave));}
}
