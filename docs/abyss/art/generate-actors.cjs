/* SPDX-License-Identifier: GPL-3.0-or-later */
function makeActors(){
 const W=384,H=384,pixels=new Uint8Array(W*H),palette=[[0,0,0]],lookup=new Map();
 function color(s){if(lookup.has(s))return lookup.get(s);let n=parseInt(s,16),i=palette.length;if(i>=256)throw Error("palette overflow");palette.push([n>>16&255,n>>8&255,n&255]);lookup.set(s,i);return i;}
 let row=0,pose=0,shift=0,bob=0,fall=0;
 function paint(test,hex){const c=color(hex);for(let y=0;y<48;y++)for(let x=0;x<48;x++){let u=x+.5-shift,v=y+.5-bob;if(fall){let angle=fall===1?-.7:-1.35,dx=u-24,dy=v-42;u=24+dx*Math.cos(angle)+dy*Math.sin(angle);v=42-dx*Math.sin(angle)+dy*Math.cos(angle);}if(test(u,v))pixels[(row*48+y)*W+pose*48+x]=c;}}
 const poly=(ps,col)=>paint((x,y)=>{let hit=false;for(let i=0,j=ps.length-1;i<ps.length;j=i++){const [xi,yi]=ps[i],[xj,yj]=ps[j];if((yi>y)!=(yj>y)&&x<(xj-xi)*(y-yi)/(yj-yi)+xi)hit=!hit;}return hit;},col);
 const ellipse=(x,y,rx,ry,c)=>paint((u,v)=>((u-x)/rx)**2+((v-y)/ry)**2<=1,c);
 const line=(x,y,x2,y2,w,c)=>paint((u,v)=>{let dx=x2-x,dy=y2-y,t=Math.max(0,Math.min(1,((u-x)*dx+(v-y)*dy)/(dx*dx+dy*dy||1)));return (u-x-dx*t)**2+(v-y-dy*t)**2<=w*w/4;},c);
 const ink="10151e",steel="58616c",light="a6acaf",dark="303943",cloth="252b35";
 const themes=[
 ["6d6660","b2a08a","c5a172"],["36554f","71958a","a5d3b6"],["535964","abb3b8","bfa47b"],["493858","8c779f","d4ab69"],["68423e","a46a56","d3a68a"],["3d5558","8caaa8","9bd5c6"],["503e63","a990b8","e0ad84"]];
 for(row=0;row<7;row++)for(pose=0;pose<8;pose++){
  let [main,hi,eye]=themes[row];shift=pose===4? -2:pose===5?4:0;bob=pose===1?-1:pose===2?-2:0;fall=pose===6?1:pose===7?2:0;
  let stride=pose===2?3:pose===3?-3:0,heavy=[2,4,5,6].includes(row),w=heavy?9:7;
  // Boots, articulated legs and cloth. Each animation has actual changed geometry.
  line(20,30,18+stride,42,7,ink);line(28,30,30-stride,42,7,ink);
  line(20,31,18+stride,40,4,main);line(28,31,30-stride,40,4,dark);
  line(16+stride,43,22+stride,43,4,ink);line(28-stride,43,34-stride,43,4,ink);
  line(17+stride,42,21+stride,42,1.5,hi);
  if(row===1||row===3||row===6)poly([[17,15],[31,15],[37,36],[26,33],[16,39],[11,35]],ink);
  if(row===1||row===3||row===6)poly([[17,17],[30,17],[34,33],[25,30],[17,36],[13,33]],main);
  // Torso, shoulder silhouette, breastplate and leather belt.
  poly([[24-w-3,18],[24-w,15],[24+w,15],[24+w+3,19],[32,30],[29,34],[19,34],[15,29]],ink);
  poly([[24-w-1,19],[24-w+1,17],[24+w-1,17],[24+w+1,20],[30,30],[27,32],[20,32],[17,28]],main);
  poly([[20,18],[28,18],[30,22],[27,29],[21,29],[18,23]],dark);
  poly([[20,18],[27,18],[29,21],[25,25],[20,23]],hi);
  line(19,30,29,30,3,ink);line(20,29,28,29,1,hi);ellipse(25,30,2,2,eye);
  // Upper limb and weapon: same movement states, distinct roles.
  let hand=pose===4? [32,13]:pose===5?[40,25]:[34,29];
  line(31,20,hand[0],hand[1],6,ink);line(31,20,hand[0],hand[1],3.7,main);ellipse(hand[0],hand[1],2.7,2.7,hi);
  line(16,21,12,30,5,ink);line(16,21,12,29,3,main);
  if(row===0){line(hand[0],hand[1],hand[0]+5,hand[1]-11,3,ink);line(hand[0],hand[1],hand[0]+5,hand[1]-11,1.6,light);line(hand[0]-2,hand[1]-2,hand[0]+4,hand[1]+1,1.5,hi);}
  if(row===1||row===3){for(let j=0;j<(row===3?2:1);j++){let x=j===0?hand[0]:12,y=j===0?hand[1]:29;poly([[x-2,y-2],[x+5,y-10],[x+4,y],[x,y+3]],ink);poly([[x,y-1],[x+4,y-8],[x+3,y],[x+1,y+1]],light);}}
  if(row===2||row===5){let x=10;poly([[x-6,19],[x,16],[x+7,19],[x+6,30],[x,36],[x-6,30]],ink);poly([[x-4,20],[x,18],[x+5,20],[x+4,29],[x,33],[x-4,29]],main);line(x,20,x,30,2,hi);line(x-3,24,x+4,24,1,eye);line(hand[0],hand[1],hand[0]+3,hand[1]-10,2.5,light);}
  if(row===4){line(hand[0]-2,hand[1]+8,hand[0]+3,hand[1]-12,4,ink);line(hand[0]-2,hand[1]+8,hand[0]+3,hand[1]-12,2,hi);let x=hand[0]+3,y=hand[1]-12;poly([[x-7,y-5],[x+6,y-5],[x+8,y+5],[x-7,y+6]],ink);poly([[x-5,y-3],[x+4,y-3],[x+6,y+3],[x-5,y+4]],steel);line(x-5,y-2,x+4,y-2,1.5,light);}
  if(row===6){let x=hand[0],y=hand[1];line(x-3,y+6,x+6,y-17,5,ink);line(x-3,y+6,x+6,y-17,2.5,hi);line(x+1,y-7,x+5,y-16,1.2,eye);line(x-4,y-1,x+5,y+3,2,light);}
  // Helmet / hood, glowing eyes. Horns and crest distinguish elite.
  if(row===1||row===3){poly([[15,15],[17,7],[24,3],[31,7],[34,16],[29,20],[19,20]],ink);poly([[17,14],[19,8],[24,5],[29,8],[32,15],[28,18],[20,18]],main);poly([[20,9],[28,9],[30,14],[26,17],[21,16]],ink);line(25,13,28,13,1.5,eye);}
  else {ellipse(24,12,9,10,ink);poly([[17,7],[21,4],[28,4],[32,8],[31,16],[27,20],[20,18],[17,14]],main);poly([[18,8],[22,5],[28,5],[31,9],[28,10],[21,10]],hi);poly([[20,12],[31,12],[30,17],[23,18],[20,15]],ink);line(23,13,26,13,1.3,eye);line(28,13,30,13,1.3,eye);line(27,14,27,17,1,steel);}
  if(row===2){poly([[13,17],[17,11],[22,16],[20,22],[14,23]],ink);poly([[15,17],[17,13],[20,17],[19,20],[15,21]],hi);}
  if(row===4){poly([[16,8],[12,3],[12,11],[17,15]],ink);poly([[31,8],[36,2],[36,11],[31,15]],ink);line(13,5,14,10,2,hi);line(35,4,34,10,2,hi);}
  if(row===5){poly([[21,4],[24,0],[27,4],[27,10],[21,10]],ink);line(24,3,24,9,2,eye);}
  if(row===6){poly([[14,8],[10,1],[12,12],[17,15]],ink);poly([[32,8],[39,1],[36,12],[31,15]],ink);line(12,4,14,10,2,hi);line(37,4,34,10,2,hi);line(19,20,29,22,1.5,eye);}
 }
 row=7;shift=bob=fall=0;
 for(pose=0;pose<3;pose++){
  const broken=pose===2,damaged=pose===1,accent=broken?"62565a":damaged?"b98b64":"87c8ca",glow=broken?"938385":damaged?"e5bc86":"d3efea";
  poly([[3,38],[11,32],[37,32],[45,38],[42,44],[34,47],[14,47],[6,44]],ink);
  poly([[6,38],[13,34],[35,34],[42,38],[34,42],[14,42]],steel);
  poly([[10,42],[14,43],[34,43],[38,41],[37,44],[33,45],[15,45],[11,44]],dark);
  if(broken){
   poly([[11,35],[15,22],[22,30],[25,34],[32,25],[38,36],[28,40],[18,39]],ink);
   poly([[14,34],[17,25],[23,33],[20,37]],steel);poly([[28,35],[33,28],[35,36],[29,38]],steel);
   poly([[19,29],[24,22],[27,33],[23,36]],accent);line(22,28,24,33,1.4,glow);
  }else{
   poly([[10,35],[13,14],[18,8],[20,14],[18,32],[24,36],[30,32],[28,14],[30,8],[35,14],[38,35],[33,40],[15,40]],ink);
   poly([[13,34],[15,15],[18,12],[18,16],[16,33],[21,37],[16,38]],steel);
   poly([[35,34],[33,15],[30,12],[30,16],[32,33],[27,37],[32,38]],steel);
   poly([[24,1],[35,19],[30,31],[24,38],[18,31],[13,19]],ink);
   poly([[24,3],[32,19],[24,35],[16,19]],accent);poly([[24,3],[24,35],[16,19]],glow);
   poly([[24,3],[32,19],[24,21]],"4d7888");poly([[24,21],[32,19],[24,35]],accent);
   line(24,6,24,22,1.5,glow);
   if(damaged){line(24,9,21,17,1.4,ink);line(21,17,27,23,1.4,ink);line(27,23,23,30,1.4,ink);line(15,26,18,29,1.6,ink);}
   for(const x of [11,37])ellipse(x,37,2,1.5,accent);
  }
 }
 const be=n=>[(n>>>24)&255,(n>>>16)&255,(n>>>8)&255,n&255];
 const crc=a=>{let n=-1;for(const x of a){n^=x;for(let j=0;j<8;j++)n=(n>>>1)^((n&1)?0xedb88320:0);}return (n^-1)>>>0;};
 const chunk=(s,a)=>{const b=[...s].map(x=>x.charCodeAt(0)).concat(a);return be(a.length).concat(b,be(crc(b)));};
 let raw=[];for(let y=0;y<H;y++){raw.push(0);for(let x=0;x<W;x++)raw.push(pixels[y*W+x]);}
 let z=[0x78,0x01],a=1,b=0;for(let i=0;i<raw.length;i+=65535){const len=Math.min(65535,raw.length-i),inv=(~len)&65535;z=z.concat([i+len===raw.length?1:0,len&255,len>>>8,inv&255,inv>>>8],raw.slice(i,i+len));}
 for(const x of raw){a=(a+x)%65521;b=(b+a)%65521;}z=z.concat(be((b<<16)|a));
 return [137,80,78,71,13,10,26,10].concat(chunk("IHDR",be(W).concat(be(H),[8,3,0,0,0])),chunk("PLTE",palette.flat()),chunk("tRNS",[0]),chunk("IDAT",z),chunk("IEND",[]));
}
require('node:fs').writeFileSync(process.argv[2]||'core/src/main/assets/sprites/abyss_actors.png',Buffer.from(makeActors()));
