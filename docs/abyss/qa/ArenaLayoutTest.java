import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ArenaLayout;
import java.util.*;
public class ArenaLayoutTest {
 static int checks;
 static void check(boolean ok,String msg){checks++;if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
  Class<?> c;try{c=Class.forName("com.shatteredpixel.shatteredpixeldungeon.abyss.defense.ArenaLayout");}catch(ClassNotFoundException e){throw new AssertionError("arena layout generator missing");}
  Set<String> designs=new HashSet<>();Set<Integer> profiles=new HashSet<>();Set<ArenaLayout.Tile> types=EnumSet.noneOf(ArenaLayout.Tile.class);
  for(int w=7;w<=11;w++)for(int h=7;h<=11;h++)for(int side=0;side<4;side++)for(int seed=0;seed<64;seed++){
   int ex=side==0?0:side==1?w-1:seed%w,ey=side==2?0:side==3?h-1:seed%h;
   ArenaLayout a=ArenaLayout.generate(w,h,ex,ey,seed*0x9E3779B97F4A7C15L),b=ArenaLayout.generate(w,h,ex,ey,seed*0x9E3779B97F4A7C15L);
   check(a.altarX==b.altarX&&a.altarY==b.altarY&&a.profile==b.profile&&Arrays.equals(a.tiles(),b.tiles()),"determinism");
   check(a.altarX==0||a.altarX==w-1||a.altarY==0||a.altarY==h-1,"side altar");
   check(a.tile(ex,ey)==ArenaLayout.Tile.FLOOR,"entry clear");
   for(int x:new int[]{0,w-1})for(int y:new int[]{0,h-1})check(a.tile(x,y)==ArenaLayout.Tile.FLOOR,"corner clear");
   check(a.tile((w-1)/2,h-2)==ArenaLayout.Tile.FLOOR,"reward anchor clear");
   check(a.tile(a.altarX,a.altarY)==ArenaLayout.Tile.ALTAR,"altar marker");
   boolean[] visited=new boolean[w*h];int[] queue=new int[w*h];int start=ey*w+ex,head=0,tail=0;queue[tail++]=start;visited[start]=true;
   while(head<tail){int q=queue[head++],x=q%w,y=q/w;for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int nx=x+d[0],ny=y+d[1];if(nx>=0&&nx<w&&ny>=0&&ny<h&&!visited[ny*w+nx]&&a.tile(nx,ny).walkable){visited[ny*w+nx]=true;queue[tail++]=ny*w+nx;}}}
   boolean altarReach=false;int count=0;
   for(int y=0;y<h;y++)for(int x=0;x<w;x++){var t=a.tile(x,y);types.add(t);if(t.walkable){check(visited[y*w+x],"disconnected floor");count++;if(Math.abs(x-a.altarX)+Math.abs(y-a.altarY)==1)altarReach=true;}}
   check(altarReach,"altar accessible");check(count>=w*h*0.70,"enough combat space");profiles.add(a.profile);designs.add(w+":"+h+":"+Arrays.toString(a.tiles()));
  }
  check(profiles.size()==4,"four layout profiles");check(types.containsAll(EnumSet.allOf(ArenaLayout.Tile.class)),"all decor types");check(designs.size()>1000,"diversity");
  System.out.println("ArenaLayoutTest: "+checks+" checks, 6400 generated arenas, "+designs.size()+" distinct layouts");
 }
}
