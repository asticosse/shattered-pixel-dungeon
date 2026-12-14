import com.shatteredpixel.shatteredpixeldungeon.abyss.events.MerchantStock;
import java.util.*;
public class MerchantStockTest {
 public static void main(String[] args){int checks=0;
  for(int d=1;d<=24;d++)for(int seed=0;seed<128;seed++){
   MerchantStock s=new MerchantStock(d,seed), t=new MerchantStock(d,seed);
   int[] a=s.offers(); if(a.length!=3||Arrays.stream(a).distinct().count()!=3||!Arrays.equals(a,t.offers()))throw new AssertionError("stable distinct stock");checks++;
   int price=s.price(0);if(price<=0||s.buy(-1,9999,true)!=-1||s.buy(0,price-1,true)!=-1||s.buy(0,price,false)!=-1||s.closed())throw new AssertionError("invalid purchases must not consume stock");checks++;
   if(s.buy(0,price,true)!=price||!s.closed()||s.buy(1,9999,true)!=-1)throw new AssertionError("single payment");checks++;
   for(int i=0;i<29;i++)t.tick(); if(t.closed()||t.remaining()!=1)throw new AssertionError("duration");checks++;
   MerchantStock r=new MerchantStock(d,seed);r.restore(t.remaining(),t.closed());r.tick();if(!r.closed()||r.buy(0,9999,true)!=-1)throw new AssertionError("restored expiration");checks++;
   r.restore(30,true);if(!r.closed()||r.buy(0,9999,true)!=-1)throw new AssertionError("closed state persists");checks++;
  }
  boolean[] open=new boolean[49];Arrays.fill(open,true);boolean[] candidate=open.clone();
  int c=MerchantStock.spawnCell(7,7,24,open,candidate);if(c<0||c==24)throw new AssertionError("valid position");checks++;
  Arrays.fill(open,false);for(int x=1;x<6;x++)open[21+x]=true;if(MerchantStock.spawnCell(7,7,24,open,candidate)!=-1)throw new AssertionError("corridor blocked");checks++;
  Arrays.fill(open,true);Arrays.fill(candidate,false);if(MerchantStock.spawnCell(7,7,24,open,candidate)!=-1)throw new AssertionError("no candidate");checks++;
  System.out.println("MerchantStockTest: "+checks+" checks passed");
 }
}
