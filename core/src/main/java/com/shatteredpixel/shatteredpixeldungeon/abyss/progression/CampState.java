/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.progression;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
public final class CampState {
    public static final int COST=3;
    public enum Building {
        WORKSHOP(3,5), SANCTUARY(2,4), QUARTERMASTER(3,5);
        private final int first,second;
        Building(int first,int second){this.first=first;this.second=second;}
        int cost(int level){return level==0?first:level==1?second:0;}
    }
    private final Set<String> claims=new LinkedHashSet<>();
    private final int[] levels=new int[Building.values().length];
    private int bastion,scout,guardian,testGrants,revisionOffset;
    public int guardian(){return guardian;}
    public boolean buyGuardian(GuardianTalents.Node node){if(!GuardianTalents.canBuy(guardian,node,balance()))return false;guardian|=node.bit;return true;}
    public int revisionOffset(){return revisionOffset;}
    public boolean resetWouldRefund(){return balance()<20*testGrants;}
    public boolean resetTestFragments(){
        if(testGrants==0)return false;
        int before=revision();
        if(resetWouldRefund()){java.util.Arrays.fill(levels,0);bastion=0;scout=0;guardian=0;}
        testGrants=0;
        revisionOffset+=before+1-revision();
        return true;
    }
    public int testGrants(){return testGrants;}
    public boolean grantTestFragments(){if(testGrants>=5000)return false;testGrants++;return true;}
    public int scout(){return scout;}
    public boolean buyScout(ScoutTalents.Node node){if(!ScoutTalents.canBuy(scout,node,balance()))return false;scout|=node.bit;return true;}
    public int bastion(){return bastion;}
    public boolean buyTalent(BastionTalents.Node node){if(!BastionTalents.canBuy(bastion,node,balance()))return false;bastion|=node.bit;return true;}
    public int level(Building b){return levels[b.ordinal()];}
    public int nextCost(Building b){return b.cost(level(b));}
    public boolean reserve(){return reserveBonus()>0;}
    public int startingTraps(){return level(Building.WORKSHOP);}
    public int reserveBonus(){return level(Building.WORKSHOP);} // legacy profile API
    public int healthBonus(){return 2*level(Building.SANCTUARY);}
    public int startingGold(){return 40*level(Building.QUARTERMASTER);}
    public int balance(){
        int spent=0;
        for(Building b:Building.values()) for(int i=0;i<level(b);i++)spent+=b.cost(i);
        return claims.size()+20*testGrants-spent-BastionTalents.cost(bastion)-ScoutTalents.cost(scout)-GuardianTalents.cost(guardian);
    }
    public int revision(){int n=claims.size();for(int l:levels)n+=l;return n+Integer.bitCount(bastion)+Integer.bitCount(scout)+Integer.bitCount(guardian)+testGrants+revisionOffset;}
    public boolean claim(String run,int depth){
        if(depth<2||depth>26||run==null||claims.size()>=100000)return false;
        try{return claims.add(UUID.fromString(run).toString()+":"+depth);}
        catch(IllegalArgumentException ex){return false;}
    }
    public boolean buy(Building b){int cost=nextCost(b);if(cost==0||balance()<cost)return false;levels[b.ordinal()]++;return true;}
    public boolean buyReserve(){return !reserve()&&buy(Building.WORKSHOP);}
    public String[] claims(){return claims.toArray(new String[0]);}
    public int[] levels(){return levels.clone();}
    public static CampState restore(String[] ids,boolean reserve){return restore(ids,new int[]{reserve?1:0,0,0});}
    public static CampState restore(String[] ids,int[] levels){return restore(ids,levels,0);}
    public static CampState restore(String[] ids,int[] levels,int mask){return restore(ids,levels,mask,0);}
    public static CampState restore(String[] ids,int[] levels,int mask,int scoutMask){return restore(ids,levels,mask,scoutMask,0);}
    public static CampState restore(String[] ids,int[] levels,int mask,int scoutMask,int grants){return restore(ids,levels,mask,scoutMask,grants,0);}
    public static CampState restore(String[] ids,int[] levels,int mask,int scoutMask,int grants,int offset){return restore(ids,levels,mask,scoutMask,grants,offset,0);}
    public static CampState restore(String[] ids,int[] levels,int mask,int scoutMask,int grants,int offset,int guardianMask){
        if(ids==null||ids.length>100000||levels==null||levels.length!=Building.values().length)throw new IllegalArgumentException("invalid camp");
        CampState s=new CampState();
        if(grants<0||grants>5000)throw new IllegalArgumentException("invalid test grants");
        s.testGrants=grants;
        if(offset<0||offset>1000000000)throw new IllegalArgumentException("invalid revision offset");
        s.revisionOffset=offset;
        for(String id:ids){if(id==null)throw new IllegalArgumentException("invalid claim");String[] parts=id.split(":",-1);if(parts.length!=2||!s.claim(parts[0],Integer.parseInt(parts[1])))throw new IllegalArgumentException("invalid claim");}
        for(Building b:Building.values()){
            int level=levels[b.ordinal()];if(level<0||level>2)throw new IllegalArgumentException("invalid level");
            for(int i=0;i<level;i++)if(!s.buy(b))throw new IllegalArgumentException("invalid purchase");
        }
        if(!BastionTalents.valid(mask))throw new IllegalArgumentException("invalid talents");
        for(BastionTalents.Node n:BastionTalents.Node.values())if(BastionTalents.has(mask,n)&&!s.buyTalent(n))throw new IllegalArgumentException("invalid talent purchase");
        if(!ScoutTalents.valid(scoutMask))throw new IllegalArgumentException("invalid scout talents");
        for(ScoutTalents.Node n:ScoutTalents.Node.values())if(ScoutTalents.has(scoutMask,n)&&!s.buyScout(n))throw new IllegalArgumentException("invalid scout purchase");
        if(!GuardianTalents.valid(guardianMask))throw new IllegalArgumentException("invalid guardian talents");
        for(GuardianTalents.Node n:GuardianTalents.Node.values())if(GuardianTalents.has(guardianMask,n)&&!s.buyGuardian(n))throw new IllegalArgumentException("invalid guardian purchase");
        return s;
    }
}
