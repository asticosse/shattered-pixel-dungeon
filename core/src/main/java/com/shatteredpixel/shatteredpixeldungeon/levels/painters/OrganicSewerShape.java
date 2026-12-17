// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.painters;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/** A clipped corner has five wall neighbors and a complete inward 2x2 floor.
 * The three remaining floor cells stay mutually connected without this cell. */
public final class OrganicSewerShape {
    private OrganicSewerShape(){}
    private static boolean plain(int t){return t==Terrain.EMPTY||t==Terrain.EMPTY_DECO;}
    /** Three dry cells against a continuous wall. Retain both flanks and two
     * full rows behind the projection so even diagonal approaches stay linked. */
    public static boolean canProject(int[] map,int w,int i,int inward){
        if(w<5||map.length%w!=0||i<0||i>=map.length)return false;
        if(inward!=1&&inward!=-1&&inward!=w&&inward!=-w)return false;
        int dx=Math.abs(inward)==1?inward:0,dy=inward/w;
        for(int v=-1;v<=2;v++)for(int u=-2;u<=2;u++){
            int x=i%w+v*dx+u*dy,y=i/w+v*dy+u*dx;
            if(x<0||x>=w||y<0||y>=map.length/w)return false;
            int t=map[y*w+x];
            if(v<0?t!=Terrain.WALL:!plain(t))return false;
        }
        return true;
    }

    public static boolean canChamfer(int[] map,int w,int i,int dx,int dy){
        if(w<3||i<0||i>=map.length||Math.abs(dx)!=1||Math.abs(dy)!=1)return false;
        int x=i%w,y=i/w;
        if(x==0||x==w-1||y==0||i+w+1>=map.length||!plain(map[i]))return false;
        int v=dy*w;
        return map[i+dx]==Terrain.WALL&&map[i+v]==Terrain.WALL
            &&map[i+dx+v]==Terrain.WALL&&map[i-dx+v]==Terrain.WALL&&map[i+dx-v]==Terrain.WALL
            &&plain(map[i-dx])&&plain(map[i-v])&&plain(map[i-dx-v]);
    }
    /** A three-cell L can be removed only from a plain 3x3 floor patch
     * bounded by two continuous exterior walls. Six connected cells remain. */
    public static boolean canRound(int[] map,int w,int i,int dx,int dy){
        if(w<4||map.length%w!=0||i<0||i>=map.length||Math.abs(dx)!=1||Math.abs(dy)!=1)return false;
        int x=i%w,y=i/w,h=map.length/w;
        if(x+dx<0||x+dx>=w||x-2*dx<0||x-2*dx>=w
                ||y+dy<0||y+dy>=h||y-2*dy<0||y-2*dy>=h)return false;
        for(int v=-1;v<3;v++)for(int u=-1;u<3;u++){
            int t=map[i-u*dx-v*dy*w];
            if(u==-1||v==-1){if(t!=Terrain.WALL)return false;}
            else if(!plain(t))return false;
        }
        return true;
    }
    /** A concave turn may gain one floor cell only inside a plain isolated L.
     * All three existing floor cells are already connected, so the opening
     * cannot join separate corridors or expose a special terrain neighbour. */
    public static boolean canOpenTurn(int[] map,int w,int i){
        if(w<3||map.length%w!=0||i<w||i>=map.length-w||i%w==0||i%w==w-1||map[i]!=Terrain.WALL)return false;
        int mask=0,bit=1;
        for(int y=-1;y<=1;y++)for(int x=-1;x<=1;x++){
            if(x==0&&y==0)continue;
            int t=map[i+y*w+x];
            if(plain(t))mask|=bit;
            else if(t!=Terrain.WALL)return false;
            bit<<=1;
        }
        return mask==11||mask==22||mask==104||mask==208;
    }
}
