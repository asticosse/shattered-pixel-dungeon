// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

final class PrisonLayout {
    static final int LIGHT = 0, MEMORY = 1, GRILLE = 2, SIDE = 3;

    static boolean floor(int t) {
        return t == Terrain.EMPTY || t == Terrain.EMPTY_DECO
                || t == Terrain.SECRET_TRAP || t == Terrain.TRAP || t == Terrain.INACTIVE_TRAP
                || t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS;
    }

    static boolean wall(int t) {
        return t == Terrain.WALL || t == Terrain.WALL_DECO || t == Terrain.SECRET_DOOR;
    }

    private static boolean roomEdge(int t) {
        return floor(t) || t == Terrain.WATER || t == Terrain.EXIT || t == Terrain.ENTRANCE;
    }

    private static boolean bank(int t) {
        return floor(t) || t == Terrain.EMPTY_SP;
    }

    // Suppress a square shoreline only where the regional contour paints that edge.
    static int nativeWaterNeighbour(int t) {
        return bank(t) ? Terrain.WATER : t;
    }

    private static boolean front(int[] map, int i, int w, boolean regional) {
        if (!wall(map[i]) || i + w >= map.length) return false;
        int t = map[i + w];
        return roomEdge(t) || (regional && t == Terrain.EMPTY_SP);
    }

    private static boolean edge(int neighbor, boolean water, boolean regional) {
        return water ? floor(neighbor) || (regional && neighbor == Terrain.EMPTY_SP) : wall(neighbor) || (regional && neighbor == Terrain.CHASM);
    }

    // Reserve 32..47 for floor borders. Only isolated diagonal contacts matter.
    private static final int[] COAST = new int[256];
    static {
        int id = 48;
        for (int bits=0; bits<256; bits++) {
            int k = bits & 15;
            for (int d=0; d<4; d++) {
                int pair = (1<<d) | (1<<((d+1)%4));
                if ((bits & pair)==0) k |= bits & (16<<d);
            }
            COAST[bits] = k==0 ? -1 : k<16 ? 16+k : k==bits ? id++ : COAST[k];
        }
    }

    private static int contour(int[] m, int i, int w, int x, int mask, boolean water, boolean regional) {
        if (i>=w) {
            if (x+1<w && edge(m[i-w+1], water, regional)) mask |= 16;
            if (x>0 && edge(m[i-w-1], water, regional)) mask |= 128;
        }
        if (i+w<m.length) {
            if (x+1<w && edge(m[i+w+1], water, regional)) mask |= 32;
            if (x>0 && edge(m[i+w-1], water, regional)) mask |= 64;
        }
        int tile = COAST[mask];
        // Same adjacency rules, independent atlas ranges for dry recesses.
        if (water || tile < 0) return tile;
        return tile < 32 ? tile + 16 : tile + 32;
    }

    private static int threshold(int t) {
        switch (t) {
            case Terrain.EXIT: return 6;
            case Terrain.ENTRANCE: return 7;
            case Terrain.DOOR: return 8;
            case Terrain.OPEN_DOOR: return 9;
            case Terrain.LOCKED_DOOR: return 10;
            default: return -1;
        }
    }

    // One linear pass. A four-cell remainder takes two paired bays.
    static void relief(int[] map, int w, int[] out) {
        compose(map,w,out,false,false);
    }

    // Do not touch the gameplay RNG. One variant per complete bay, including its torches.
    private static int mix(int value) {
        value ^= value >>> 16;
        value *= 0x7feb352d;
        value ^= value >>> 15;
        return value;
    }

    private static int bay(int ordinal) {
        switch (ordinal % 4) {
            case 0: return 11;
            case 1: return 0;
            case 2: return 112;
            default: return 118;
        }
    }

    static void decorate(int[] map, int w, int[] out) {
        compose(map,w,out,true,false);
    }

    // The regional pilot keeps native doors, stairs and landmarks intact.
    static void regionalRelief(int[] map, int w, int[] out) {
        compose(map,w,out,false,true);
    }

    private static boolean bridgeFloor(int t) {
        return t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.SECRET_TRAP
                || t == Terrain.TRAP || t == Terrain.INACTIVE_TRAP;
    }

    // Only the relief layers share this equivalence; native terrain and FOV do not.
    static boolean sameReliefTerrain(int a,int b) {
        return a==b || wall(a)&&wall(b) || bridgeFloor(a)&&bridgeFloor(b)
            || floor(a)&&floor(b)&&!bridgeFloor(a)&&!bridgeFloor(b);
    }

    // A native ChasmBridgeRoom uses EMPTY_SP, also used by ordinary platforms.
    // Paint complete runs only, bounded by two landings and flanked by pits throughout.
    private static void deck(int[] map,int w,int[] out,int start,int step,int across) {
        if(!floor(map[start-step]))return;
        int end=start;
        while(map[end]==Terrain.EMPTY_SP){
            if(end<w || end>=map.length-w || end%w==0 || end%w==w-1
                    || map[end-across]!=Terrain.CHASM || map[end+across]!=Terrain.CHASM)return;
            end+=step;
        }
        if(!floor(map[end]))return;
        for(int i=start;i<end;i+=step)out[i]=(step==1?136:138)+(mix(i+1771)&1);
    }

    // Sewer frames 0..5 and 6..11 have matching widths. Keep a single complete
    // wheel above water and leave thresholds, secret doors and native terrain alone.
    private static void composeSewerFacades(int[] map,int w,int[] out) {
        boolean wheel=false;
        for(int i=0;i<map.length;){
            if(i%w==0)wheel=false;
            if(!front(map,i,w,true)){
                wheel=false;
                i++;
                continue;
            }
            int shape=out[i]%6;
            int width=shape==0?3:shape==3?2:1;
            boolean wet=!wheel && width>1;
            for(int k=0;wet && k<width;k++)wet=map[i+w+k]==Terrain.WATER;
            for(int k=0;k<width;k++)out[i+k]=shape+k+(wet?0:6);
            wheel|=wet;
            i+=width;
        }
    }

    /** Visual-only overlay: a straight existing path between two open chasm banks. */
    static void regionalRelief(int[] map, int w, int[] out, boolean caves) {
        regionalRelief(map,w,out);
        if (!caves) {
            composeSewerFacades(map,w,out);
            for(int i=w;i<map.length-w;i++)if(map[i]==Terrain.EMPTY_SP){
                int x=i%w;
                if(x==0||x==w-1)continue;
                int horizontal=0,vertical=0;
                if(x>0&&map[i-1]==Terrain.EMPTY_SP)horizontal++;
                if(x+1<w&&map[i+1]==Terrain.EMPTY_SP)horizontal++;
                if(i>=w&&map[i-w]==Terrain.EMPTY_SP)vertical++;
                if(i+w<map.length&&map[i+w]==Terrain.EMPTY_SP)vertical++;
                out[i]=(vertical>horizontal?138:136)+(mix(i+931)&1);
            }
            return;
        }
        for (int i=w; i<map.length-w; i++) {
            int x=i%w;
            if(x==0 || x==w-1)continue;
            if(map[i]==Terrain.EMPTY_SP){
                deck(map,w,out,i,1,w);
                deck(map,w,out,i,w,1);
                continue;
            }
            if(!bridgeFloor(map[i]))continue;
            int north=map[i-w],south=map[i+w],west=map[i-1],east=map[i+1];
            int variant=mix(i+1771)&1;
            if(north==Terrain.CHASM && south==Terrain.CHASM && bridgeFloor(west) && bridgeFloor(east))
                out[i]=12+variant;
            else if(west==Terrain.CHASM && east==Terrain.CHASM && bridgeFloor(north) && bridgeFloor(south))
                out[i]=14+variant;
        }
    }

    // A shallow crown occupies the bottom strip of a floor, not the wall cell.
    // The historical layer and our overlay must take the same eligibility decision.
    static int crown(int[] m,int w,int i) {
        if(i+w>=m.length || !wall(m[i+w]) || !(bank(m[i]) || m[i]==Terrain.WATER))return -1;
        int x=i%w;
        return 140+(x>0 && wall(m[i+w-1])?1:0)+(x+1<w && wall(m[i+w+1])?2:0);
    }

    private static boolean opening(int t){return roomEdge(t)||t==Terrain.EMPTY_SP;}

    static boolean door(int t) {
        return t==Terrain.DOOR || t==Terrain.OPEN_DOOR || t==Terrain.LOCKED_DOOR
                || t==Terrain.HERO_LKD_DR || t==Terrain.CRYSTAL_DOOR;
    }

    private static boolean reserved(int t) {
        return door(t) || t==Terrain.BOOKSHELF
                || t==Terrain.LOCKED_EXIT || t==Terrain.UNLOCKED_EXIT
                || t==Terrain.STATUE || t==Terrain.STATUE_SP || t==Terrain.REGION_DECO
                || t==Terrain.REGION_DECO_ALT || t==Terrain.MINE_CRYSTAL || t==Terrain.MINE_BOULDER
                || t==Terrain.ALCHEMY || t==Terrain.BARRICADE;
    }

    static int overlay(int[] m,int w,int i,int base) {
        if(base>=129 && base<=135)return base;
        if(!wall(m[i]))return crown(m,w,i);
        if(base>=0 || i+w<m.length && reserved(m[i+w]))return -1;
        // A diagonal-only contact closes the gap between a side and a rear wall.
        int x=i%w,mask=0;
        if(i>=w){
            if(x>0 && opening(m[i-w-1]))mask|=1;
            if(x+1<w && opening(m[i-w+1]))mask|=2;
        }
        if(i+w<m.length){
            if(x+1<w && opening(m[i+w+1]))mask|=4;
            if(x>0 && opening(m[i+w-1]))mask|=8;
        }
        return mask==0?-1:143+mask;
    }

    // Side profiles belong to the wall overlay, after the historical overhang layer.
    // Keep native sideways door artwork and bookshelf caps visible.
    static int sideWallFrame(int[] map,int w,int i) {
        if(!wall(map[i])||front(map,i,w,true))return -1;
        if(i+w<map.length && reserved(map[i+w]))return -1;
        int x=i%w,sides=0;
        if(i>=w && opening(map[i-w]))sides|=1;
        if(x+1<w && opening(map[i+1]))sides|=2;
        if(x>0 && opening(map[i-1]))sides|=4;
        return sides==0?-1:128+sides;
    }

    // Upper wall cells only: never extend onto a walkable cell, opening or existing side relief.
    private static boolean vaultCandidate(int[] map,int w,int[] base,int i){
        return i>=0 && i+w<map.length && wall(map[i]) && base[i]<0
                && base[i+w]>=0 && base[i+w]<12 && overlay(map,w,i,base[i])<0;
    }

    static int vaultTop(int[] map,int w,int[] base,int i){
        if(!vaultCandidate(map,w,base,i))return -1;
        int x=i%w;
        int mask=(x>0 && vaultCandidate(map,w,base,i-1)?1:0)
                +(x+1<w && vaultCandidate(map,w,base,i+1)?2:0);
        switch(mask){
            case 1:return 32;
            case 2:return 79;
            case 3:return 111;
            default:return 16;
        }
    }

    // Compose full two/three-cell upper arches instead of repeating a crest every cell.
    static void composeVaults(int[] map,int w,int[] base,int[] top){
        for(int i=0;i<map.length;){
            if(!vaultCandidate(map,w,base,i)){i++;continue;}
            int end=i+1,rowEnd=i-i%w+w;
            while(end<rowEnd&&vaultCandidate(map,w,base,end))end++;
            int n=end-i;
            if(n<=3){while(i<end){top[i]=vaultTop(map,w,base,i);i++;}continue;}
            top[i++]=79;
            int last=end-1;
            while(i<last){
                int remain=last-i,h=mix(i+w*397+1091);
                boolean triple=remain==3||remain>=5&&(h&1)==0;
                int first=triple?164:160+2*((h>>>1)&1);
                int len=triple?3:2;
                for(int j=0;j<len;j++)top[i++]=first+j;
            }
            top[i++]=32;
        }
    }

    // Continuous side profiles along straight wall faces. The old corners and
    // intersections delimit each run; no art is painted onto walkable cells.
    static void composeSideRuns(int[] top,int w,boolean compact){
        for(int dir=0;dir<3;dir++){
            int legacy=(dir==0?129:dir==1?130:132)-(compact?117:0), step=dir==0?1:w;
            for(int i=0;i<top.length;i++){
                if(top[i]!=legacy)continue;
                int end=i+step;
                while(end<top.length&&(dir!=0||end/w==i/w)&&top[end]==legacy)end+=step;
                int n=(end-i)/step;
                if(n<2)continue;
                // A pair and a triple form one five-cell span. Choose the
                // starting width so the tail never leaves a stranded cell.
                int rest=n%5;
                boolean triple=rest==1 || rest==3 || (rest==0 && (mix(i+w*479+dir*73)&1)==0);
                for(int at=i;at<end;){
                    int remaining=(end-at)/step;
                    int len=remaining<5?(remaining==3?3:2):(triple?3:2);
                    triple=!triple;
                    int first=(compact?88:168)+5*dir+(len==3?2:0);
                    for(int k=0;k<len;k++,at+=step)top[at]=first+k;
                }
            }
        }
    }

    private static void compose(int[] map, int w, int[] out, boolean decorated, boolean regional) {
        for (int i = 0; i < map.length;) {
            int x = i % w;
            if (front(map, i, w, regional)) {
                int end = i + 1;
                while (end < i - x + w && front(map, end, w, regional)) end++;
                int ordinal = (mix(i+913) & 0x7fff) % 3;
                int previousFamily = -1, familyRun = 0;
                while (i < end) {
                    int n = end - i;
                    int first;
                    boolean pair = n == 2 || n == 4;
                    if (regional) {
                        // Stable art-only irregular rhythm: complete two/three-cell modules,
                        // no stranded single cell, and at most two identical families in a row.
                        int h = mix(i + w*271 + 913);
                        int family = h & 1;
                        if (family == previousFamily && familyRun == 2) family ^= 1;
                        familyRun = family == previousFamily ? familyRun + 1 : 1;
                        previousFamily = family;
                        first = family*6;
                        if (n >= 5) pair = (h & 2) != 0;
                    } else first = decorated ? bay(ordinal++) : 0;
                    if (n == 1) out[i++] = first + 5;
                    else if (pair) {
                        out[i++] = first + 3;
                        out[i++] = first + 4;
                    } else {
                        out[i++] = first + 0;
                        out[i++] = first + 1;
                        out[i++] = first + 2;
                    }
                }
                continue;
            }
            if (regional && wall(map[i])) {
                out[i]=sideWallFrame(map,w,i);
                i++;
                continue;
            }
            if (regional && map[i] == Terrain.CHASM) {
                int banks=0;
                if(i>=w && bank(map[i-w])) banks|=1;
                if(x+1<w && bank(map[i+1])) banks|=2;
                if(i+w<map.length && bank(map[i+w])) banks|=4;
                if(x>0 && bank(map[i-1])) banks|=8;
                out[i++]=banks==0?-1:112+banks;
                continue;
            }
            boolean water = map[i] == Terrain.WATER;
            int mask = 0;
            if (water || floor(map[i])) {
                if (i >= w && edge(map[i-w], water, regional)) mask |= 1;
                if (x + 1 < w && edge(map[i+1], water, regional)) mask |= 2;
                if (i + w < map.length && edge(map[i+w], water, regional)) mask |= 4;
                if (x > 0 && edge(map[i-1], water, regional)) mask |= 8;
            }
            out[i] = water || floor(map[i]) ? contour(map,i,w,x,mask,water,regional) : regional ? -1 : threshold(map[i]);
            if(decorated && out[i]<0 && floor(map[i])) {
                int hash=mix(i+2357);
                if((hash&31)<3) out[i]=124+((hash>>>8)&3);
            }
            i++;
        }
    }

    static int frame(int layer, int[] map, int w, int i, boolean visible, boolean visited) {
        int x = i % w, y = i / w;
        if (layer == GRILLE || layer == SIDE) throw new IllegalArgumentException("Use relief for the complete map");
        if (!floor(map[i])) return -1;
        if ((layer == MEMORY) != (visited && !visible)) return -1;
        return x % 11 + 11 * (y % 11);
    }
}
