// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

public final class RegionalTimingTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args) {
        RegionalTiming t=new RegionalTiming();
        long now=0;
        check(t.begin(now)==null,"initial frame has no interval");
        for(int i=1;i<=300;i++){
            now+=(i>285?40_000_000L:i>150?18_000_000L:16_000_000L);
            t.composition(50_000,2,i==1?1:0);
            t.composition(15_000,0,-1);
            String report=t.begin(now);
            if(i<300)check(report==null,"premature allocation");
            else {
                check(report.contains("n=300 p50_us=16000 p95_us=18000 max_us=40000 over33ms=15"),report);
                check(report.contains("checks=300 rebuilds=1 changes=600 composition_us=19500"),report);
            }
        }
        check(t.end()==null,"duplicate flush");
        check(t.begin(now+80_000_000_000L)==null,"pause gap counted");
        t.begin(now+80_017_000_000L);
        check(t.end().contains("n=1 p50_us=17000 p95_us=17000 max_us=17000 over33ms=0"),"pause incorrectly included");
        int[] m={4,4,4,4,1,4,4,4,4};
        RegionalRenderCache c=new RegionalRenderCache(Region.SEWERS);
        for(int i=0;i<1000;i++){
            c.invalidate(); c.invalidate();
            check(c.ensureFresh(m,3)==(i==0?1:0),"cache missed or composed twice");
            check(c.ensureFresh(m,3)==-1,"second layer performed a scan");
        }
        m[4]=Terrain.WATER; c.invalidate();
        check(c.ensureFresh(m,3)==1&&c.revision()==2,"missed edit");
        check(c.ensureFresh(m.clone(),3)==1,"replacement map");
        java.util.Set<Integer> skip=new java.util.HashSet<>();
        check(!c.updateExclusions(skip),"empty mask changed");
        skip.add(11);check(c.updateExclusions(skip),"exclusion not noticed");
        check(!c.updateExclusions(skip),"stable mask changed");
        skip.clear();skip.add(7);check(c.updateExclusions(skip),"replacement with same size");
        skip.clear();check(c.updateExclusions(skip),"cleared mask not noticed");
        check(!c.updateExclusions(skip),"empty mask rebuilt");
        System.out.println("OK timing quantiles, lifecycle and 1000 paired invalidations");
    }
}
