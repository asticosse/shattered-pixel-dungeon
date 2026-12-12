/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.defense;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.utils.PointF;
import java.util.ArrayList;
import java.util.Comparator;

/** Compact, pixel-aligned indicators. Never paints a cell outside hero FOV. */
public final class RelayVisuals extends Group {
    private String previous="";
    private static final String[] BALLISTA={"....bbbb....","...bggggb...","..bgwwgggb..","..bbbbbbbb..",".....bb.....","....bggb....","...bggggb...","...bbbbbb..."};
    private static final String[] FROST={".....cc.....","....cwwc....","...cwwwwc...","..cwwwwwwc..","...cwwwwc...","....cwwc....",".....cc.....","..cccccccc.."};
    private static final String[] TESLA={"....cccc....","...cwwwwc...","...cwwwwc...","....cccc....","...gggggg...","....bbbb....","...gggggg...","..bbbbbbbb.."};
    private boolean visibleCell(int cell){return Dungeon.level.insideMap(cell)&&Dungeon.level.heroFOV[cell];}
    @Override public void update(){
        super.update();
        if(Dungeon.level==null||Dungeon.hero==null||!Dungeon.hero.isAlive()||Dungeon.level.abyssRelay==null){if(!previous.isEmpty()){clear();previous="";}return;}
        // Actor is waiting for hero input; do not read changing ledgers during animation.
        if(!Dungeon.hero.ready){visible=false;return;}
        visible=true;
        WaveState s=Dungeon.level.abyssRelay;
        ArrayList<Char> chars=new ArrayList<>(Actor.chars());chars.sort(Comparator.comparingInt(Char::id));
        RelayLever lever=null;
        StringBuilder key=new StringBuilder().append(s.phase()).append(':').append(s.relayHp());
        for(Char ch:chars){
            if(ch instanceof RelayLever)lever=(RelayLever)ch;
            if(ch instanceof RelayInvader&&ch.isAlive()&&ch.invisible<=0&&visibleCell(ch.pos)){
                RelayInvader m=(RelayInvader)ch;
                key.append('|').append(m.id()).append(':').append(m.pos).append(':').append(m.charging()).append(':').append(m.intendsHero());
            }
        }
        if(lever!=null){
            key.append("|p").append(lever.pos).append(':').append(visibleCell(lever.pos));
            for(int c:lever.visualCorners())key.append("|c").append(c).append(':').append(visibleCell(c));
            for(int c:lever.visualTowers())key.append("|t").append(c).append(':').append(lever.visualKind(c)).append(':').append(lever.visualRank(c)).append(':').append(visibleCell(c));
        }
        String k=key.toString();if(k.equals(previous))return;previous=k;clear();
        if(lever==null)return;
        for(int c:lever.visualCorners())if(visibleCell(c)){
            block(c,1,1,3,1,0xffd98b72);block(c,1,1,1,3,0xffd98b72);
            block(c,12,14,3,1,0xffd98b72);block(c,14,12,1,3,0xffd98b72);
        }
        if(visibleCell(lever.pos)){
            int hp=s.relayHp(),color=hp>15?0xff7dd9c2:hp>0?0xffffa961:0xff9a716e;
            block(lever.pos,1,13,14,3,0xff20242c);
            if(hp>0)block(lever.pos,2,14,Math.max(1,12*hp/WaveState.MAX_HP),1,color);
            block(lever.pos,0,0,3,1,color);block(lever.pos,13,0,3,1,color);
        }
        if(s.intact())for(int c:lever.visualTowers())if(visibleCell(c)){
            DefenseBudget.Kind kind=lever.visualKind(c);
            if(kind==null)continue;
            String[] art=kind==DefenseBudget.Kind.BALLISTA?BALLISTA:kind==DefenseBudget.Kind.FROST?FROST:TESLA;
            int accent=kind==DefenseBudget.Kind.BALLISTA?0xffd6a86a:kind==DefenseBudget.Kind.FROST?0xff6ec8e8:0xffb498fa;
            block(c,1,4,14,11,0xff252b35);
            for(int y=0;y<art.length;y++){
                String row=art[y];
                for(int x=0;x<row.length();){
                    char p=row.charAt(x);int end=x+1;while(end<row.length()&&row.charAt(end)==p)end++;
                    if(p!='.')block(c,2+x,5+y,end-x,1,p=='w'?0xfff0f7ff:p=='c'?accent:p=='g'?0xffb99b77:0xff66788d);
                    x=end;
                }
            }
            block(c,2,14,3,1,accent);
            if(lever.visualRank(c)==2)block(c,6,14,3,1,accent);
        }
        if(s.phase()==WaveState.Phase.ACTIVE)for(Char ch:chars)if(ch instanceof RelayInvader&&ch.isAlive()&&ch.invisible<=0&&visibleCell(ch.pos)){
            RelayInvader m=(RelayInvader)ch;int c=m.pos;
            // Pylon target = diamond, hero target = cross; charge = exclamation.
            int color=m.intendsHero()?0xffffb36a:0xff87d9ef;
            block(c,0,0,7,7,0xff25232c);
            if(m.intendsHero()){block(c,3,1,1,5,color);block(c,1,3,5,1,color);}
            else {block(c,3,1,1,1,color);block(c,2,2,3,1,color);block(c,1,3,5,1,color);block(c,2,4,3,1,color);block(c,3,5,1,1,color);}
            if(m.charging()){block(c,12,0,4,7,0xff30211e);block(c,13,1,2,3,0xffff754e);block(c,13,5,2,1,0xffff754e);}
            else if(m instanceof RelayInvader.Saboteur){block(c,12,0,4,6,0xff302c21);block(c,13,0,2,2,0xffffdc7a);block(c,12,2,3,1,0xffffdc7a);block(c,12,3,2,2,0xffffdc7a);}
            else if(m instanceof RelayInvader.Protector){block(c,11,0,5,5,0xff263a32);block(c,12,1,3,2,0xff8fe4a9);block(c,13,3,1,1,0xff8fe4a9);}
        }
    }
    private void block(int cell,int x,int y,int w,int h,int color){
        PointF p=DungeonTilemap.tileToWorld(cell);
        ColorBlock b=new ColorBlock(w,h,color);b.x=p.x+x;b.y=p.y+y;add(b);
    }
}
