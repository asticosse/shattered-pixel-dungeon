/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.progression;
import java.util.UUID;
public final class PactRules {
    public enum Kind { NONE, BLOOD, WEAKNESS, BURDEN, HORDE }
    public enum Preference { RANDOM, REFUSE, BLOOD, WEAKNESS, BURDEN, HORDE }
    private PactRules() {}
    public static boolean offered(String runId,boolean used){
        if(used||runId==null||runId.isEmpty())return false;
        try{return Math.floorMod(UUID.fromString(runId).getLeastSignificantBits(),100L)<15;}
        catch(IllegalArgumentException ex){return false;}
    }
    public static Kind choose(String runId,Kind used){return choose(runId,used,Preference.RANDOM);}
    public static Kind choose(String runId,Kind used,Preference preference){
        if(!offered(runId,used!=Kind.NONE)||preference==Preference.REFUSE)return Kind.NONE;
        if(preference!=null&&preference!=Preference.RANDOM)return Kind.valueOf(preference.name());
        return Kind.values()[1+(int)Math.floorMod(UUID.fromString(runId).getMostSignificantBits(),4L)];
    }
    public static Preference preference(String value){
        try{return Preference.valueOf(value);}catch(IllegalArgumentException|NullPointerException ex){return Preference.RANDOM;}
    }
    public static boolean champion(Kind kind,int wave,int ordinal){return kind==Kind.HORDE&&wave==3&&ordinal==6;}
    public static Kind restore(String value,boolean legacy){
        try{return Kind.valueOf(value);}catch(IllegalArgumentException|NullPointerException ex){return legacy?Kind.BLOOD:Kind.NONE;}
    }
    public static int reducedHealth(int health){return Math.max(1,(int)((long)health*3/4));}
    public static int health(Kind kind,int hp){return kind==Kind.BLOOD?reducedHealth(hp):hp;}
    public static int damage(Kind kind,int dmg){return kind==Kind.WEAKNESS?(int)((long)Math.max(0,dmg)*3/4):dmg;}
    public static float speed(Kind kind,float speed){return kind==Kind.BURDEN?speed*0.8f:speed;}
    public static String description(Kind kind){
        switch(kind){case BLOOD:return "Pacte du sang : -25 % de PV maximum.";case WEAKNESS:return "Pacte de faiblesse : -25 % de dégâts de base des attaques.";case BURDEN:return "Pacte du fardeau : -20 % de vitesse de déplacement.";case HORDE:return "Pacte de la horde : un champion remplace le dernier assaillant de chaque défense.";default:return "Aucun pacte.";}
    }
}
