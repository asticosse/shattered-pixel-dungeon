// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import java.util.*;
import java.util.function.Consumer;

public final class RegionalReliefResidencyTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static final String[] PATHS={"abyss/v4/sewers-relief.png","abyss/v4/caves-relief.png","abyss/v4/city-relief.png","abyss/v4/halls-relief.png"};
    static final String[] SHARED={"abyss/v4/regions-floor.png","abyss/v4/relief.png","abyss/v4/floor.jpg","abyss/v4/memory.jpg","abyss/v4/sewers-water.png","items.png"};
    static void prune(Region r,Consumer<String> remove){
        try{Class.forName("com.shatteredpixel.shatteredpixeldungeon.tiles.RegionalReliefResidency").getMethod("prune",Region.class,Consumer.class).invoke(null,r,remove);}
        catch(ReflectiveOperationException e){throw new AssertionError("missing relief residency policy",e);}
    }
    public static void main(String[] args){
        for(Region a:Region.values())for(Region b:Region.values())for(Region c:Region.values()){
            Set<String> loaded=new HashSet<>(Arrays.asList(PATHS));loaded.addAll(Arrays.asList(SHARED));
            for(Region region:new Region[]{a,b,c}){
                String keep=switch(region){case SEWERS->PATHS[0];case CAVES->PATHS[1];case CITY->PATHS[2];case HALLS->PATHS[3];default->null;};
                // The old scene is gone; prune before requesting the next atlas.
                prune(region,key->{require(Arrays.asList(PATHS).contains(key),"evicted shared texture");require(!key.equals(keep),"evicted active atlas");loaded.remove(key);});
                for(String path:PATHS)if(!path.equals(keep))require(!loaded.contains(path),"stale atlas retained");
                for(String shared:SHARED)require(loaded.contains(shared),"shared texture lost");
                if(keep!=null)loaded.add(keep);
                Set<String> previous=new HashSet<>(loaded);
                prune(region,loaded::remove);require(loaded.equals(previous),"same-region cache lost");
            }
        }
        System.out.println("OK "+checks+" regional relief residency assertions");
    }
}
