// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
// Optional offline generator, run from the project root using Node 24 and
// @napi-rs/canvas 0.1.100. The game loads the checked-in atlas directly.
// Coordinates match StatusPane's logical rectangles, sampled at 4x.
const {createCanvas, Path2D}=require("@napi-rs/canvas");
let a = createCanvas(512, 512);
let c = a.getContext("2d");
c.scale(4, 4);

function gradient(y, h, ...colors) {
    let g = c.createLinearGradient(0, y, 0, y+h);
    colors.forEach((v, i)=>g.addColorStop(i/(colors.length-1), v));
    return g;
}
let brass = gradient(0, 34, '#5b402c', '#efd398', '#6b4828', '#b4915f', '#3e271c', '#d7ad76', '#765032');

function emboss(p, f) {
    c.fillStyle = f;
    c.fill(p);
    for (let [w, t] of [[1.8, "#090807"], [1.1, brass], [.55, "#412d20"], [.22, "#d1ae79"]]) {
        c.lineWidth = w;
        c.strokeStyle = t;
        c.stroke(p);
    }
}

function diamond(x, y, r) {
    let p = new Path2D();
    p.moveTo(x-r, y);
    p.lineTo(x, y-r*1.6);
    p.lineTo(x+r, y);
    p.lineTo(x, y+r*1.6);
    p.closePath();
    emboss(p, '#72231c');
}

function pane(big) {
    let p = new Path2D();
    p.arc(15, 16, 13.3, 0, Math.PI*2);
    emboss(p, gradient(2, 27, '#301d13', '#09090b', '#1d1b19'));
    for (let i = 0;i<60;i++) {
        let t = i*Math.PI/30;
        c.fillStyle = i%3?'#996332':'#ecc783';
        c.beginPath();
        c.arc(15+12.15*Math.cos(t), 16+12.15*Math.sin(t), .19, 0, 7);
        c.fill();
    }
    for (let x of [2, 28])diamond(x, 16, 1.35);
    for (let y of [2.4, 29])diamond(15, y, 1);
    let q = new Path2D(big?'M29 18 H38 L40 21 V35 L38 38 H29 L26 32 Z':'M26 1 H79 L81.5 4 L79 7 H26 Z');
    emboss(q, '#191415');
    emboss(new Path2D(big?'M1 30 H29 V38 H2 Z':'M1 29 H28 L30 32 L27 35 H1 Z'), '#181413');
    if (!big) {
        let p = new Path2D();
        p.arc(25.5, 31, 4, 0, Math.PI*2);
        emboss(p, '#181413');
    }
}

pane(false);
c.save();
c.translate(0, 64);
pane(true);
c.restore();
emboss(new Path2D('M91 1 H103 V7 H91 Z'), '#161413');
let hp = ['#561114', '#aa3029', '#7e191d', '#580f15', '#a03a29'], sh = ['#517078', '#b6dddb', '#769da2', '#4b7279'], xp = ['#47331e', '#90632c', '#61411c', '#342314'];
for (let [y, w, h, v] of [[40, 50, 4, hp], [44, 50, 4, sh], [48, 17, 4, xp], [103, 128, 9, hp], [112, 128, 9, sh], [121, 128, 7, xp]]) {
    c.fillStyle = gradient(y, h, ...v);
    c.fillRect(0, y, w, h);
}
require("fs").writeFileSync("core/src/main/assets/abyss/v4/hud.png", a.toBuffer("image/png"));
