/* SPDX-License-Identifier: GPL-3.0-or-later */
function makeAtlas(){
 const W=336,H=48,p=new Uint8Array(W*H*4);
 const c=s=>{let n=parseInt(s.replace("#",""),16);return [(n>>16)&255,(n>>8)&255,n&255]};
 function paint(frame,inside,top,bottom=top,opacity=1){
  const a=c(top),b=c(bottom);
  for(let y=0;y<48;y++)for(let x=0;x<48;x++){
   let hits=0;for(let sy=0;sy<2;sy++)for(let sx=0;sx<2;sx++)if(inside(x+(sx+.5)/2,y+(sy+.5)/2))hits++;
   if(!hits)continue;
   const i=(y*W+frame*48+x)*4,al=hits*.25*opacity,old=p[i+3]/255,out=al+old*(1-al),t=y/47;
   for(let j=0;j<3;j++)p[i+j]=Math.round(((a[j]*(1-t)+b[j]*t)*al+p[i+j]*old*(1-al))/out);
   p[i+3]=Math.round(out*255);
  }
 }
 const poly=(f,pts,a,b,o)=>paint(f,(x,y)=>{let hit=false;for(let i=0,j=pts.length-1;i<pts.length;j=i++){const [xi,yi]=pts[i],[xj,yj]=pts[j];if((yi>y)!=(yj>y)&&x<(xj-xi)*(y-yi)/(yj-yi)+xi)hit=!hit;}return hit;},a,b,o);
 const ell=(f,x,y,rx,ry,a,b,o)=>paint(f,(u,v)=>((u-x)/rx)**2+((v-y)/ry)**2<=1,a,b,o);
 const line=(f,x,y,x2,y2,w,a,b,o)=>paint(f,(u,v)=>{const dx=x2-x,dy=y2-y,t=Math.max(0,Math.min(1,((u-x)*dx+(v-y)*dy)/(dx*dx+dy*dy||1)));return (u-x-dx*t)**2+(v-y-dy*t)**2<=w*w/4;},a,b,o);
 const base=(f,rank)=>{ell(f,24,40,22,6,"080a0f","080a0f",.52);poly(f,[[6,35],[12,30],[36,30],[42,35],[41,42],[34,46],[14,46],[7,42]],"222733","0c1018");poly(f,[[7,35],[14,31],[34,31],[41,35],[34,40],[14,40]],"9299a1","404754");poly(f,[[10,38],[15,41],[33,41],[38,38],[37,42],[33,44],[15,44],[11,42]],"59616e","303440");for(const x of [14,34])ell(f,x,36,1.7,1.3,rank===2?"e0c596":"a89878");};
 for(let f=0;f<6;f++){
  const k=Math.floor(f/2),rank=f%2+1;
  if(k===1){
   ell(f,24,31,22,13,"070b14","090e1b",.45);
   ell(f,24,29,21,13,"242f3c","141b27");
   ell(f,24,27,19,11,"75828e","343f50");
   ell(f,24,27,16,8.5,"152735","101c2b");
   paint(f,(x,y)=>{let d=((x-24)/17)**2+((y-27)/9.6)**2;return d>=.81&&d<=1.05;},"9dd0d5","3e829a",.9);
   for(let i=0;i<8;i++){let a=Math.PI*i/4,x=24+14*Math.cos(a),y=27+7*Math.sin(a);line(f,x,y,x+2*Math.cos(a),y+2*Math.sin(a),1.2,"b8e4e6");}
   poly(f,[[24,9],[33,23],[29,34],[24,38],[19,34],[15,23]],"172934","122430");
   poly(f,[[24,11],[31,23],[24,34],[17,23]],rank===2?"d1f6f0":"9cdae0","3e829b");
   poly(f,[[24,11],[24,34],[17,23]],"e2f5f2","538b9f");
   poly(f,[[24,11],[31,23],[24,25]],"779fae","325c76");
   if(rank===2){for(const x of [9,39]){poly(f,[[x,15],[x+4,23],[x,30],[x-4,23]],"a6d9db","397b91");}}
  }else if(k===0){
   base(f,rank);
   poly(f,[[17,38],[19,19],[29,19],[31,38],[26,41],[21,41]],"151b25","131820");
   poly(f,[[19,36],[21,21],[27,21],[29,36],[24,39]],"8d7359","3c3330");
   line(f,24,34,24,6,6,"14191f");line(f,24,32,24,6,3.8,"c3a17b","74533b");
   poly(f,[[4,13],[10,7],[20,12],[24,15],[28,12],[38,7],[44,13],[42,18],[36,12],[28,20],[20,20],[12,12],[6,18]],"161b24","171b24");
   poly(f,[[6,13],[10,9],[20,14],[24,17],[28,14],[38,9],[42,13],[41,16],[36,11],[28,18],[20,18],[12,11],[7,16]],"c7b9a2","655342");
   line(f,7,16,24,23,1,"b0aa9a");line(f,24,23,41,16,1,"b0aa9a");
   line(f,24,25,24,5,1.6,"e4d7b6");poly(f,[[21,9],[24,2],[27,9],[24,8]],"dad5c6","9f9e96");
   for(const x of [18,30])ell(f,x,30,2,2,rank===2?"dec092":"7d6a53");
   if(rank===2){line(f,9,10,20,16,1.3,"e8c99a");line(f,28,16,39,10,1.3,"e8c99a");poly(f,[[20,29],[24,25],[28,29],[24,33]],"f1d0a0","9a7253");}
  }else{
   base(f,rank);
   poly(f,[[15,38],[17,11],[31,11],[33,38],[27,42],[21,42]],"161b24","10151e");
   poly(f,[[18,36],[20,13],[28,13],[30,36],[24,40]],"8a8190","3b414e");
   for(const y of [16,22,28,34]){
    poly(f,[[14,y],[18,y-2],[30,y-2],[34,y],[32,y+4],[16,y+4]],"28232c","161a21");
    line(f,16,y,32,y,2.4,"c6a37a","795845");line(f,18,y+2,30,y+2,1,"75615b");
   }
   ell(f,24,10,12,10,"211c32","0d1426");
   ell(f,24,10,10,8,rank===2?"a995e4":"9587b4","3d365d");
   ell(f,24,8,6,4,"d9d4f5","9984d5");
   line(f,16,10,20,12,1.1,"e5d7ff");line(f,20,12,23,8,1.1,"e5d7ff");line(f,23,8,29,11,1.1,"e5d7ff");
   if(rank===2){for(const x of [12,36]){poly(f,[[x,17],[x+3,19],[x+3,29],[x,31],[x-3,29],[x-3,19]],"24283a","151927");line(f,x,19,x,27,1.5,"c7b6ff");}}
  }
 }
 paint(6,(x,y)=>{let d=Math.hypot(x-24,y-24);return d>=18&&d<=22;},"d2f6f7","5fbbdf",.7);
 paint(6,(x,y)=>{let d=Math.hypot(x-24,y-24);return d>=19.5&&d<=20.7;},"f0ffff","c9f3ff");
 const raw=[];for(let y=0;y<H;y++){raw.push(0);for(let x=0;x<W*4;x++)raw.push(p[y*W*4+x]);}
 const be=n=>[(n>>>24)&255,(n>>>16)&255,(n>>>8)&255,n&255];
 const crc=a=>{let n=-1;for(const x of a){n^=x;for(let j=0;j<8;j++)n=(n>>>1)^((n&1)?0xedb88320:0);}return (n^-1)>>>0;};
 const chunk=(s,a)=>{const b=[...s].map(x=>x.charCodeAt(0)).concat(a);return be(a.length).concat(b,be(crc(b)));};
 let z=[0x78,0x01],a=1,b=0;
 for(let i=0;i<raw.length;i+=65535){const len=Math.min(65535,raw.length-i),inv=(~len)&65535;z=z.concat([i+len===raw.length?1:0,len&255,len>>>8,inv&255,inv>>>8],raw.slice(i,i+len));}
 for(const x of raw){a=(a+x)%65521;b=(b+a)%65521;}z=z.concat(be((b<<16)|a));
 return [137,80,78,71,13,10,26,10].concat(chunk("IHDR",be(W).concat(be(H),[8,6,0,0,0])),chunk("IDAT",z),chunk("IEND",[]));
}
require('node:fs').writeFileSync(process.argv[2]||'core/src/main/assets/sprites/abyss_towers.png',Buffer.from(makeAtlas()));
