/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.util.*;
public final class CreatureMaterialFinishTest {
 static int n;
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
 public static void main(String[] args){
  String[] names={"rat","gnoll","crab","snake","slime","swarm","goo","skeleton","thief","dm100","guard","necromancer","tengu","bat","brute","shaman","spinner","dm200","dm300","ghoul","monk","warlock","golem","elemental","king","succubus","eye","scorpio","ripper","spawner","yog","yog_fists"};
  Set<CreatureMaterialFinish.Kind> kinds=EnumSet.noneOf(CreatureMaterialFinish.Kind.class);
  Set<Integer> hashes=new HashSet<>();
  int[] p=new int[4096];Arrays.fill(p,0xff667078);
  // A hole, pale eye, high-chroma cue, dark contour and translucent cell.
  p[20*64+20]=0;p[21*64+20]=0xfff0ecdd;p[22*64+20]=0xffe95320;p[23*64+20]=0xff171d24;p[24*64+20]=0x80667078;
  int[] original=p.clone();
  for(String name:names){
   var kind=CreatureMaterialFinish.kind(name);boolean first=kinds.add(kind);
   int[] q=CreatureMaterialFinish.finish(name,p,64,64);
   check(Arrays.equals(p,original),"source unchanged");check(Arrays.equals(q,CreatureMaterialFinish.finish(name,p,64,64)),"deterministic");
   if(first)check(hashes.add(Arrays.hashCode(q)),"distinct material "+kind);
   int changed=0;
   for(int i=0;i<q.length;i++){
    check(p[i]>>>24==q[i]>>>24,"alpha");
    int x=i%64,y=i/64;
    if(x==0||x==63||y==0||y==63||CreatureMaterialFinish.protectedPixel(p[i]))check(q[i]==p[i],"protected");
    if(q[i]!=p[i]){
     changed++;
     check(p[i-1]==p[i]&&p[i+1]==p[i]&&p[i-64]==p[i]&&p[i+64]==p[i],"interior only");
     for(int sh:new int[]{16,8,0})check(Math.abs((p[i]>>sh&255)-(q[i]>>sh&255))<=12,"bounded detail");
    }
   }
   check(changed>25&&changed<q.length/2,"quiet visible finish "+name);
  }
  check(kinds.size()==9&&hashes.size()==9,"nine material families");
  System.out.println("CreatureMaterialFinishTest: "+n+" checks; 32 atlas classifications, nine interior materials");
 }
}
