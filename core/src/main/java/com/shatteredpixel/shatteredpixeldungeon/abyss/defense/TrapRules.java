/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import java.util.Random;
public final class TrapRules {
    private TrapRules(){}
    public static final int COUNT=3,MAX_PLACED=4;
    private static void validate(int kind){if(kind<0||kind>=COUNT)throw new IllegalArgumentException("trap kind");}
    public static int hp(int kind){validate(kind);return new int[]{8,6,7}[kind];}
    public static int damage(int kind){validate(kind);return kind==0?2:1;}
    public static int range(int kind){validate(kind);return kind==0?3:2;}
    public static int targets(int kind){validate(kind);return kind==2?2:1;}
    public static int cooldown(){return 3;}
    public static String name(int kind){validate(kind);return new String[]{"Piège perforant","Piège de givre","Piège électrique"}[kind];}
    public static int durability(int kind,int current){return Math.max(0,Math.min(hp(kind),current));}
    public static String unknown(int kind,String run){
        validate(kind);String[] labels={"Mécanisme de cuivre","Mécanisme de fer","Mécanisme d’os"};
        Random r=new Random(run==null?0:run.hashCode());
        for(int i=labels.length-1;i>0;i--){int j=r.nextInt(i+1);String t=labels[i];labels[i]=labels[j];labels[j]=t;}
        return labels[kind];
    }
}
