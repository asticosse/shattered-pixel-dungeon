// Les Abysses 2026-12-16. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.Scanner;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

public final class SewerJointsTest {
    private static int checks;
    private static void check(boolean ok,String message){
        if(!ok)throw new AssertionError(message);
        checks++;
    }
    private static RegionalRenderCache make(int[] map,int w,Region region){
        RegionalRenderCache c=new RegionalRenderCache(region);
        c.ensureFresh(map,w);
        return c;
    }
    private static boolean[] light(int n){
        boolean[] lit=new boolean[n];
        Arrays.fill(lit,true);
        return lit;
    }
    private static void dryRuns(){
        for(int len=1;len<=42;len++)for(int x=0;x<=6;x++){
            int w=len+x+2;
            int[] map=new int[4*w];
            Arrays.fill(map,EMPTY);
            int start=w+x;
            Arrays.fill(map,start,start+len,WALL);
            RegionalRenderCache c=make(map,w,Region.SEWERS);
            int last=-1;
            for(int i=start;i<start+len;){
                int logical=c.ground(i),first=c.floorArt(i);
                int n=logical==9?2:logical==6?3:1;
                check(n==1 ? first==11 : n==2 ? first==9||first==12 : first==6||first==14,"bad bay start");
                check(first!=last,"repeated dry motif in run "+len+" at "+x);
                for(int k=1;k<n;k++){
                    check(c.floorArt(i+k)==(first==14&&k==2?112:first+k),"split arch");
                    check(c.ground(i+k)==logical+k,"topology changed");
                }
                last=first;
                i+=n;
            }
        }
    }
    private static void equal(RegionalRenderCache a,RegionalRenderCache b,boolean[] lit){
        for(int i=0;i<lit.length;i++){
            check(a.ground(i)==b.ground(i)&&a.overlay(i)==b.overlay(i),"stale geometry");
            check(a.floorArt(i)==b.floorArt(i)&&a.wallArt(i,lit)==b.wallArt(i,lit),"stale art");
        }
    }
    private static int[] draw(RegionalRenderCache c,boolean[] lit){
        int[] data=new int[lit.length];
        for(int i=0;i<lit.length;i++)data[i]=c.wallArt(i,lit);
        return data;
    }
    private static int redraw(RegionalRenderCache c,int[] data,boolean[] lit){
        int changes=0;
        for(int k=0;k<c.supportCount();k++){
            int i=c.supportCell(k);
            int next=c.wallArt(i,lit);
            if(data[i]!=next)changes++;
            data[i]=next;
        }
        check(Arrays.equals(data,draw(c,lit)),"partial redraw differs from fresh draw");
        return changes;
    }
    private static void unseenNeighbor(){
        int w=10;
        int[] m=new int[4*w];
        Arrays.fill(m,EMPTY);
        Arrays.fill(m,22,26,WALL);
        RegionalRenderCache intact=make(m.clone(),w,Region.SEWERS);
        m[23]=DOOR;
        RegionalRenderCache hidden=make(m,w,Region.SEWERS);
        boolean[] lit=new boolean[m.length];
        lit[24]=lit[25]=true;
        for(int i=24;i<=25;i++){
            check(intact.ground(i)==hidden.ground(i),"witness changed shape");
            check(intact.floorArt(i)==hidden.floorArt(i),"door behind fog changes visible motif");
            check(intact.wallArt(i,lit)==hidden.wallArt(i,lit),"door behind fog adds support");
        }
    }
    private static void doors(){
        int w=9,d=2*w+4;
        int[] m=new int[w*5];
        Arrays.fill(m,EMPTY);
        Arrays.fill(m,d-3,d+4,WALL);
        boolean[] lit=light(m.length);
        RegionalRenderCache c=make(m,w,Region.SEWERS);
        RegionalRenderCache wall=make(m.clone(),w,Region.SEWERS);
        for(int t:new int[]{SECRET_DOOR,DOOR,OPEN_DOOR,DOOR,LOCKED_DOOR,HERO_LKD_DR,CRYSTAL_DOOR,SECRET_DOOR}){
            m[d]=t;
            c.invalidate();
            c.ensureFresh(m,w);
            equal(c,make(m.clone(),w,Region.SEWERS),lit);
            if(t==SECRET_DOOR){
                equal(c,wall,lit);
                continue;
            }
            check(c.floorArt(d)<0&&c.wallArt(d,lit)<0,"threshold painted");
            check(c.wallArt(d-1,lit)==159&&c.wallArt(d+1,lit)==128,"missing gate returns");
            int revision=c.revision();
            int[] drawn=draw(c,lit);
            check(redraw(c,drawn,lit)==0,"unchanged light");
            lit[d]=false; // Unseen, mapped and remembered cells must all omit the return.
            check(redraw(c,drawn,lit)==2,"stale visible return");
            check(c.wallArt(d-1,lit)<0&&c.wallArt(d+1,lit)<0,"hidden door revealed");
            lit[d]=true;
            check(redraw(c,drawn,lit)==2,"returns did not reappear");
            lit[d-1]=false;
            check(redraw(c,drawn,lit)==1,"one return left in shadow");
            check(c.wallArt(d-1,lit)<0&&c.wallArt(d+1,lit)==128,"unlit wall");
            lit[d-1]=true;
            c.invalidate();
            check(c.ensureFresh(m,w)==0&&c.revision()==revision,"movement rebuilt geometry");
            c.updateExclusions(Collections.singleton(d-1));
            check(c.wallArt(d-1,lit)<0&&c.wallArt(d+1,lit)==128,"excluded wall");
            c.updateExclusions(Collections.singleton(d));
            check(c.wallArt(d+1,lit)<0,"custom doorway");
            c.updateExclusions(Collections.emptySet());
        }
        m[d]=WALL;
        m[d+w]=DOOR;
        c=make(m,w,Region.SEWERS);
        check(c.wallArt(d-1,lit)==159&&c.wallArt(d+1,lit)==128,"missing diagonal return");
        check(c.wallArt(d,lit)<0&&c.wallArt(d+w,lit)<0,"native overhang obstructed");
        lit[d+w]=false;
        check(c.wallArt(d-1,lit)<0,"invisible diagonal door");
        lit[d+w]=true;
        for(int t:new int[]{BOOKSHELF,STATUE,ENTRANCE,EXIT,LOCKED_EXIT,BARRICADE}){
            m[d+w]=t;
            c.refresh(m,w);
            check(c.wallArt(d-1,lit)!=159&&c.wallArt(d+1,lit)!=128,"landmark got jambs");
        }
        for(int i:new int[]{2*w,3*w-1}){
            int[] edge=new int[5*w];
            Arrays.fill(edge,EMPTY);
            edge[i]=WALL;
            edge[i+(i%w==0?-1:1)]=DOOR;
            c=make(edge,w,Region.SEWERS);
            check(c.wallArt(i,lit)<0,"across row boundary");
        }
    }
    private static void waterside(){
        int w=8,i=w+2;
        for(int n:new int[]{2,3}){
            int[] m=new int[w*5];
            Arrays.fill(m,EMPTY);
            Arrays.fill(m,i,i+n,WALL);
            Arrays.fill(m,i+w,i+w+n,WATER);
            boolean[] lit=light(m.length);
            RegionalRenderCache c=make(m,w,Region.SEWERS);
            check(c.wallArt(i+w,lit)==167&&c.wallArt(i+w+n-1,lit)==183,"missing waterline");
            if(n==3)check(c.wallArt(i+w+1,lit)<0,"wheel centre");
            int[] drawn=draw(c,lit);
            lit[i]=false;
            check(redraw(c,drawn,lit)==1,"stale ripple");
            check(c.wallArt(i+w,lit)<0,"unseen wheel");
            lit[i]=true;
            check(redraw(c,drawn,lit)==1,"ripple did not reappear");
            c.updateExclusions(Collections.singleton(i+w));
            check(c.wallArt(i+w,lit)<0,"custom water");
            c.updateExclusions(Collections.emptySet());
            for(Region r:new Region[]{Region.CAVES,Region.CITY,Region.HALLS}){
                RegionalRenderCache other=make(m,w,r);
                for(int k=0;k<m.length;k++)check(other.floorArt(k)==other.ground(k)
                        &&other.wallArt(k,lit)==other.overlay(k),"other region");
            }
            m[i+w]=EMPTY_SP;
            c.refresh(m,w);
            check(c.floorArt(i+w)>=136&&c.floorArt(i+w)<=139&&c.wallArt(i+w,lit)<0,"deck covered");
            m[i+w]=EMPTY;
            c.refresh(m,w);
            m[i+w]=SECRET_TRAP;
            check(!c.refresh(m,w),"hidden trap rebuilt relief");
            equal(c,make(m.clone(),w,Region.SEWERS),lit);
        }
    }
    private static void witness(String path)throws Exception{
        try(Scanner s=new Scanner(new File(path))){
            check(s.nextInt()==1&&s.nextInt()==1,"wrong seed or depth");
            int w=s.nextInt(),h=s.nextInt();
            int[] m=new int[w*h];
            for(int i=0;i<m.length;i++)m[i]=s.nextInt();
            boolean[] lit=light(m.length);
            RegionalRenderCache c=make(m,w,Region.SEWERS);
            int a=18*w+7,b=23*w+21,wet=8*w+20;
            check(c.floorArt(a)!=c.floorArt(a+2)&&c.floorArt(b)!=c.floorArt(b+2),"witness grilles");
            check(c.wallArt(a+3,lit)==159&&c.wallArt(a+4,lit)<0,"door at (11,18)");
            check(c.wallArt(wet,lit)==128&&c.wallArt(wet+w+1,lit)==183,"wet diagonal");
            check(c.wallArt(wet+w,lit)==141&&c.floorArt(wet+w)==52,"near bank was overwritten");
        }
    }
    public static void main(String[] args)throws Exception{
        unseenNeighbor();
        dryRuns();
        doors();
        waterside();
        if(args.length>0){
            witness("docs/abyss/qa/sewer-ce46e32c.txt");
            try(Scanner s=new Scanner(new File(args[0]))){
                check(s.nextInt()==1&&s.nextInt()==1,"current pilot");
                int w=s.nextInt(),h=s.nextInt();
                int[] map=new int[w*h];
                for(int i=0;i<map.length;i++)map[i]=s.nextInt();
                RegionalRenderCache c=make(map,w,Region.SEWERS);
                boolean[] lit=light(map.length);
                for(int i=0;i<map.length;i++){
                    if(PrisonLayout.door(map[i]))check(c.wallArt(i,lit)<0,"door covered");
                    if(!PrisonLayout.floor(map[i]))continue;
                    for(Region region:Region.values())if(region!=Region.NONE){
                        int frame=region.shade(map,w,i,lit);
                        check(frame>=0&&frame<405,"shade atlas");
                        lit[i]=false;
                        check(region.shade(map,w,i,lit)==-1,"fog leak");
                        lit[i]=true;
                    }
                }
            }
        }
        System.out.println("OK "+checks+" sewer joints"+(args.length>0?" with seed 1":""));
    }
}
