// SPDX-License-Identifier: GPL-3.0-or-later
// node render.cjs path/to/offline.html [video]  (@napi-rs/canvas)
const vm=require('vm'),fs=require('fs'),{Image,createCanvas}=require('@napi-rs/canvas'),assert=require('node:assert/strict');
const canvas=createCanvas(852,1846),html=fs.readFileSync(process.argv[2],'utf8');
let time=0,frames=[],tap,video=process.argv[3],fps=24;
canvas.addEventListener=(_,f)=>tap=f;
canvas.getBoundingClientRect=()=>({left:0,top:0,width:852,height:1846});
const ctx=vm.createContext({Image,document:{querySelector:()=>canvas},window:{},performance:{now:()=>time},requestAnimationFrame:f=>frames.push(f),setTimeout:(fn,delay)=>{const end=time+delay;function wait(){time>=end?fn():frames.push(wait)} frames.push(wait)}});
const run=s=>vm.runInContext(s,ctx);
run(html.split('<script>')[1].split('</script>')[0]);
const tick=async()=>{
 time+=1000/fps;
 frames.splice(0).forEach(f=>f(time));
 await new Promise(resolve=>setImmediate(resolve));
 if(video)fs.writeSync(1,canvas.toBuffer('image/jpeg',94))
};
const pause=async n=>{for(let i=0;i<(video?n:1);i++)await tick()};
async function press(clientX,clientY){
 const done=tap({clientX,clientY});
 for(let i=0;run('busy');i++){assert(i<180);await tick()}
 await done;
}
(async()=>{
 for(let i=0;i<200&&!ctx.window.ready;i++)await new Promise(r=>setTimeout(r,10));
 assert(ctx.window.ready);
 fs.writeFileSync('Prison_M8.png',canvas.toBuffer('image/png'));
 await pause(40);
 await press(110,1740);assert(run("modal==='bag'"));fs.writeFileSync('Sac_M8.png',canvas.toBuffer('image/png'));await pause(32);
 await press(400,1400);await pause(12);
 await press(426,1740);assert(run('traps===0'));await pause(24);
 await press(262,1740);assert(run('potions===0 && hero.hp===42'));await pause(20);
 await press(585,1740);await pause(20);
 await press(745,1740);await pause(16);
 for(let i=0;i<5&&run('foe.hp>0');i++){
  await press(...run('[foe.x,foe.y-60]'));await pause(14)
 }
 assert(run('foe.hp<=0 && hero.hp>0'));
 await press(...run('[foe.x,foe.y-35]'));assert(run('key'));await pause(24);
 await press(266,810);assert(run('opened'));await pause(24);
 await press(426,1510);assert(run("modal==='won'"));await pause(36);
 await press(425,1110);assert(run('!key && !opened && foe.hp>0'));
 for(let i=0;i<10&&!run('modal');i++)await press(585,1740);
 assert(run("modal==='lost'"));
 console.error("OK · prison, inventory, 5 actions, combat, key, loot, win, reset, defeat")
})().catch(err=>{console.error(err);process.exitCode=1});
