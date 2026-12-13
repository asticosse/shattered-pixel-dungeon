"""Original provisional chest guardian atlas. Requires Pillow. GPL-3.0-or-later."""
from PIL import Image, ImageDraw
from pathlib import Path
import sys
S=3
INK='#20212a'; BRONZE='#a4814c'; LIGHT='#d8bd83'; STEEL='#5e7375'; PALE='#a2b3ad'; DARK='#39494b'; CLOTH='#543947'
def frame(f):
    im=Image.new('RGBA',(48*S,48*S)); d=ImageDraw.Draw(im)
    def poly(c,*pts): d.polygon([(round(x*S),round(y*S)) for x,y in pts],fill=c)
    def line(c,w,*pts): d.line([(round(x*S),round(y*S)) for x,y in pts],fill=c,width=round(w*S),joint='curve')
    def ellipse(c,x,y,w,h): d.ellipse((round(x*S),round(y*S),round((x+w)*S),round((y+h)*S)),fill=c)
    if f==7:
        poly(INK,(5,39),(10,32),(20,30),(25,34),(33,29),(42,34),(43,41),(34,44),(12,44))
        poly(DARK,(9,39),(15,33),(24,35),(30,40),(18,43));poly(BRONZE,(26,34),(33,31),(40,35),(38,41),(30,41));line(LIGHT,1,(29,35),(34,33),(39,36));line(STEEL,2,(8,42),(20,40),(27,43));return im.resize((48,48),Image.Resampling.LANCZOS)
    step= -3 if f==2 else 3 if f==3 else 0
    bob=1 if f==1 else 0
    def P(c,*pts):poly(c,*[(x,y+bob) for x,y in pts])
    def L(c,w,*pts):line(c,w,*[(x,y+bob) for x,y in pts])
    # Split cloak and boots, then the articulated plate harness.
    P(INK,(13,20),(26,16),(34,23),(37,39),(30,42),(23,37),(15,42),(9,38))
    P(CLOTH,(15,23),(25,20),(31,25),(34,38),(29,39),(23,34),(16,39),(12,37))
    for x,s in [(18,-step),(29,step)]:
        L(INK,7,(x,32),(x+s,39),(x+s,42));L(DARK,4,(x,32),(x+s,39));P(STEEL,(x+s-3,38),(x+s+3,38),(x+s+5,43),(x+s-4,43));L(PALE,1,(x+s-3,39),(x+s+3,39))
    P(INK,(12,19),(18,14),(29,14),(36,20),(33,32),(24,37),(15,32))
    P(STEEL,(15,20),(20,16),(28,16),(33,21),(30,31),(24,34),(18,31))
    P(DARK,(24,18),(32,21),(30,30),(24,33));P(PALE,(17,21),(21,17),(25,18),(23,24),(18,26));L(BRONZE,1.3,(17,28),(24,31),(31,28))
    P(BRONZE,(20,24),(24,21),(28,24),(24,28));P(INK,(22,24),(24,23),(26,24),(24,26))
    # Coffin-like gilded helmet, two horns and tiny red eyes.
    P(INK,(15,12),(15,6),(20,8),(24,4),(29,8),(33,5),(33,14),(29,20),(19,20))
    P(BRONZE,(17,12),(17,8),(21,11),(24,6),(29,11),(31,8),(31,14),(28,18),(20,18))
    P(LIGHT,(18,11),(24,7),(24,13),(20,15));P('#6f583b',(24,13),(31,11),(29,17),(24,19));L(INK,2,(19,13),(23,14));L(INK,2,(26,14),(30,13));L('#ca7363',.9,(20,13),(22,14));L('#ca7363',.9,(27,14),(29,13));L(LIGHT,1,(24,15),(24,18))
    # Large hinged lock shield; native attack poses change weapon orientation.
    P(INK,(4,22),(10,17),(17,22),(18,33),(11,39),(5,34));P(BRONZE,(6,23),(10,19),(15,23),(16,32),(11,36),(7,33));P(DARK,(8,24),(11,22),(14,24),(14,31),(11,34),(8,31));L(LIGHT,1,(7,24),(10,20),(14,23));ellipse(BRONZE,9,25+bob,4,4);L(BRONZE,1.5,(11,29),(11,32))
    wx,wy={4:(37,8),5:(40,23)}.get(f,(39,16))
    L(INK,7,(31,23),(wx-2,wy+12));L(STEEL,4,(31,23),(wx-2,wy+12))
    # Key-shaped polearm is part of the sprite, not a floating icon.
    L(INK,5,(wx-4,wy+22),(wx,wy));L(BRONZE,2.4,(wx-4,wy+22),(wx,wy));P(INK,(wx-4,wy-3),(wx+2,wy-5),(wx+5,wy),(wx+3,wy+5),(wx-4,wy+4));P(LIGHT,(wx-2,wy-2),(wx+2,wy-3),(wx+3,wy),(wx+1,wy+3),(wx-2,wy+2));P(INK,(wx,wy-1),(wx+2,wy),(wx,wy+1));L(BRONZE,2,(wx-2,wy+12),(wx+3,wy+13))
    if f==6:
        im=im.rotate(-53,Image.Resampling.BICUBIC,center=(24*S,24*S));out=Image.new('RGBA',im.size);out.alpha_composite(im,(0,3*S));im=out
    # Transparent border protects native UVs at filtering time.
    out=im.resize((48,48),Image.Resampling.LANCZOS)
    border=ImageDraw.Draw(out);border.rectangle((0,0,47,47),outline=(0,0,0,0),width=1)
    return out

def main(path):
    out=Image.new('RGBA',(384,48))
    for f in range(8):out.paste(frame(f),(f*48,0))
    path.parent.mkdir(parents=True,exist_ok=True);out.quantize(colors=48,method=Image.Quantize.FASTOCTREE,dither=Image.Dither.NONE).save(path,optimize=True)
if __name__=='__main__':main(Path(sys.argv[1]))
