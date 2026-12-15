// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.Arrays;

/** Render thread only. Intervals between scene draws, not GPU timings or a video FPS estimate. */
public final class RegionalTiming {
    private final long[] intervals=new long[300];
    private long previous,compositionNanos;
    private boolean started;
    private int count,slow,checks,rebuilds,changes;

    public String begin(long now){
        if(started){
            long elapsed=now-previous;
            if(elapsed>0){
                intervals[count++]=elapsed;
                if(elapsed>33_000_000L)slow++;
            }
        }
        started=true;
        previous=now;
        return count==intervals.length?flush():null;
    }

    void composition(long nanos,int cells,int status){
        compositionNanos+=nanos;
        changes+=cells;
        if(status>=0)checks++;
        if(status>0)rebuilds++;
    }

    public String end(){
        started=false;
        return flush();
    }

    private String flush(){
        String report=null;
        if(count>0){
            Arrays.sort(intervals,0,count);
            report="n="+count+" p50_us="+intervals[(count-1)/2]/1000
                +" p95_us="+intervals[(count*95-1)/100]/1000+" max_us="+intervals[count-1]/1000
                +" over33ms="+slow+" checks="+checks+" rebuilds="+rebuilds
                +" changes="+changes+" composition_us="+compositionNanos/1000;
        }
        count=slow=checks=rebuilds=changes=0;
        compositionNanos=0;
        return report;
    }
}
