// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

/** Geometry-only changes must not invalidate both render layers. */
public final class RegionalCacheEquivalenceTest {
    private static int checks;
    private static void require(boolean value,String msg){
        if(!value)throw new AssertionError(msg);
        checks++;
    }
    public static void main(String[] args){
        for(Region r:Region.values())if(r!=Region.NONE)for(int n=1;n<=3;n++){
            int[] map=new int[25]; Arrays.fill(map,WALL);
            for(int j=0;j<n;j++)map[11+j]=EMPTY;
            boolean[] lit=new boolean[25];Arrays.fill(lit,true);
            RegionalRenderCache c=new RegionalRenderCache(r);c.refresh(map,5);
            java.util.Set<Integer> skip=new java.util.HashSet<>();
            for(int j=0;j<n;j++){
                int f=(r.splash-1)*12+(n==3?0:n==2?3:5)+j;
                require(c.arcade(6+j,lit,skip)==f && c.arcade(11+j,lit,skip)==f+6,"unaligned arcade");
                lit[6+j]=false;
                require(c.arcade(11+j,lit,skip)<0,"hidden wall");
                lit[6+j]=true;lit[11+j]=false;
                require(c.arcade(6+j,lit,skip)<0,"hidden floor");
                lit[11+j]=true;skip.add(6+j);
                require(c.arcade(11+j,lit,skip)<0,"custom landmark");
                skip.clear();
            }
            for(int t:new int[]{DOOR,EXIT,ENTRANCE,WATER,EMPTY_SP}){
                map[11]=t;c.refresh(map,5);
                require(c.arcade(11,lit,skip)<0 && c.arcade(6,lit,skip)<0,"protected terrain");
            }
        }
        for(Region r:Region.values())if(r!=Region.NONE){
            int[] map=new int[25]; Arrays.fill(map,EMPTY);
            boolean[] lit=new boolean[25];Arrays.fill(lit,true);
            RegionalRenderCache c=new RegionalRenderCache(r);
            java.util.Set<Integer> skip=new java.util.HashSet<>();
            int base=60+26*(r.splash-1);
            int[] terrain={EMPTY,WALL,WATER};
            for(int l=0;l<=2;l++)for(int h=0;h<=2;h++){
                map[11]=terrain[l];map[13]=terrain[h];c.refresh(map,5);
                int pair=l+3*h;
                require(c.architecturalFrame(12,lit,skip)==(pair==0?-1:base+17+pair),"side pair");
                lit[11]=false;skip.add(13);
                require(c.architecturalFrame(12,lit,skip)==-1,"hidden or custom side");
                lit[11]=true;skip.clear();
            }
            map[11]=SECRET_DOOR;map[13]=WALL;map[7]=WALL;c.refresh(map,5);
            require(c.architecturalFrame(12,lit,skip)==base+17,"paired returns");
            map[11]=WALL;c.refresh(map,5);
            require(c.architecturalFrame(12,lit,skip)==base+17,"secret leak");
            map[9]=WATER;map[11]=EMPTY;c.refresh(map,5);
            require(c.architecturalFrame(10,lit,skip)==-1,"row wrap");
            for(int t:new int[]{DOOR,EXIT,ENTRANCE,WATER,EMPTY_SP}){
                map[12]=t;c.refresh(map,5);
                require(c.architecturalFrame(12,lit,skip)==-1,"protected cell");
            }
        }
        for(Region r:Region.values())if(r!=Region.NONE){
            int base=190+10*(r.splash-1);
            RegionalRenderCache c=new RegionalRenderCache(r);
            boolean[] lit=new boolean[25];Arrays.fill(lit,true);
            java.util.Set<Integer> skip=new java.util.HashSet<>();
            for(int dir=0;dir<4;dir++){
                int j=12+new int[]{-5,1,5,-1}[dir];
                int[] m=new int[25];Arrays.fill(m,EMPTY);
                for(int door:new int[]{DOOR,LOCKED_DOOR,OPEN_DOOR,HERO_LKD_DR,CRYSTAL_DOOR}){
                    m[j]=door;c.refresh(m,5);
                    require(c.architecturalFrame(12,lit,skip)==base+dir+(door==OPEN_DOOR?4:0),"threshold direction");
                    require(c.architecturalFrame(j,lit,skip)<0,"covered door");
                    lit[j]=false;require(c.architecturalFrame(12,lit,skip)<0,"hidden door trim");lit[j]=true;
                    skip.add(j);require(c.architecturalFrame(12,lit,skip)<0,"custom doorway");skip.clear();
                }
                m[j]=WALL;c.refresh(m,5);int wall=c.architecturalFrame(12,lit,skip);
                m[j]=SECRET_DOOR;c.refresh(m,5);
                require(c.architecturalFrame(12,lit,skip)==wall,"secret trim");
                if(dir%2==0){
                    m[j]=WATER;c.refresh(m,5);
                    require(c.architecturalFrame(12,lit,skip)==base+8+dir/2,"bank end");
                }
            }
        }
        for(Region r:Region.values())if(r!=Region.NONE)for(int n=4;n<=6;n++){
            int[] m=new int[40];Arrays.fill(m,WALL);
            boolean[] lit=new boolean[40];Arrays.fill(lit,true);
            RegionalRenderCache c=new RegionalRenderCache(r);
            java.util.Set<Integer> skip=new java.util.HashSet<>();
            for(int j=0;j<n;j++)m[21+j]=EMPTY;
            c.refresh(m,10);
            int start=240+30*(r.splash-1)+(n==4?0:n==5?8:18);
            for(int j=0;j<n;j++){
                require(c.architecturalFrame(11+j,lit,skip)==start+j,"gallery facing "+r+" "+n+" "+Arrays.toString(c.frames()));
                require(c.architecturalFrame(21+j,lit,skip)==start+n+j,"gallery floor");
                lit[11+j]=false;
                require(c.architecturalFrame(21,lit,skip)<240,"hidden gallery");
                boolean[] seen=new boolean[m.length];seen[11+j]=true;
                require(c.architecturalFrame(21,lit,seen,skip)==start+n,"known gallery flicker");
                require(c.architecturalFrame(11+j,lit,seen,skip)==-1,"hidden cell rendered");
                require(c.architecturalFrame(21,lit,new boolean[m.length],skip)<240,"unexplored gallery");
                lit[11+j]=true;skip.add(21+j);
                require(c.architecturalFrame(11,lit,skip)<240,"custom gallery");
                skip.clear();
            }
            m[12]=SECRET_DOOR;c.refresh(m,10);
            require(c.architecturalFrame(12,lit,skip)==start+1,"secret changes gallery");
            for(int terrain:new int[]{EXIT,ENTRANCE,WATER,DOOR,EMPTY_SP}){
                m[23]=terrain;c.refresh(m,10);
                require(c.architecturalFrame(23,lit,skip)<240,"covered special terrain");
            }
        }
        for(Region r:Region.values())if(r!=Region.NONE){
            int[] m=new int[225];Arrays.fill(m,EMPTY);
            boolean[] lit=new boolean[225];Arrays.fill(lit,true);
            RegionalRenderCache c=new RegionalRenderCache(r);c.refresh(m,15);
            int count=0;
            for(int i=0;i<m.length;i++){
                int frame=c.architecturalFrame(i,lit,java.util.Collections.emptySet());
                if(frame>=390){count++;require((frame-390)/9==r.splash-1,"wrong inlay");}
            }
            require(count>0 && count%9==0,"partial inlays");
            lit[111]=false;
            int base=r.bounce(m,15,112,lit);m[111]=WATER;
            require(r.bounce(m,15,112,lit)==base,"hidden light leak");
            lit[111]=true;require(r.bounce(m,15,112,lit)!=base,"missing reflection");
            m[111]=WALL;int w=r.bounce(m,15,112,lit);m[111]=SECRET_DOOR;
            require(r.bounce(m,15,112,lit)==w,"secret light");
        }
        int[][] groups={{EMPTY,EMPTY_DECO,SECRET_TRAP,TRAP,INACTIVE_TRAP},
                        {WALL,WALL_DECO,SECRET_DOOR},{GRASS,HIGH_GRASS,FURROWED_GRASS}};
        int[] context={EMPTY,WALL,CHASM,WATER,EMPTY_SP,SECRET_DOOR,DOOR,BOOKSHELF};
        for(Region r:new Region[]{Region.SEWERS,Region.PRISON,Region.CAVES,Region.CITY,Region.HALLS})
            for(int[] group:groups)for(int a:group)for(int b:group)for(int mask=0;mask<64;mask++){
                int w=7;int[] map=new int[w*w];
                for(int i=0;i<map.length;i++)map[i]=context[(i*13+mask*(i+3))&7];
                int cell=24;map[cell]=a;
                RegionalRenderCache cache=new RegionalRenderCache(r);
                require(cache.ensureFresh(map,w)==1,"first build missing");
                int revision=cache.revision();map[cell]=b;cache.invalidate();
                require(cache.ensureFresh(map,w)==0,"equivalent tile rebuilt geometry: "+r+" "+a+"->"+b);
                require(cache.revision()==revision,"equivalent tile advanced revision");
                RegionalRenderCache fresh=new RegionalRenderCache(r);fresh.refresh(map,w);
                require(Arrays.equals(cache.frames(),fresh.frames()),"stale geometry after equivalent tile");
                if(r!=Region.PRISON)for(int i=0;i<map.length;i++)
                    require(cache.overlay(i)==fresh.overlay(i),"stale overlay after equivalent tile");
                map[cell]=DOOR;cache.invalidate();
                require(cache.ensureFresh(map,w)==1,"non-equivalent tile failed to rebuild");
                fresh.refresh(map,w);require(Arrays.equals(cache.frames(),fresh.frames()),"changed door left stale geometry");
            }
        System.out.println("OK "+checks+" visual cache equivalence assertions");
    }
}
