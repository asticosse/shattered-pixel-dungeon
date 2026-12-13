from PIL import Image, ImageDraw
import math, random, pathlib
import sys
OUT=pathlib.Path(sys.argv[1]) if len(sys.argv)>1 else pathlib.Path(__file__).parent
OUT.mkdir(parents=True,exist_ok=True)
W,H=48,60
P={
'huntress':dict(out='#151922',dark='#202b30',mid='#37474a',light='#60716a',edge='#8b9781',metal='#617681',bright='#bac6bc',cloth='#322b36',accent='#6e414b',skin='#a18d76',shade='#604e48',wood='#775e43'),
'duelist':dict(out='#181820',dark='#262632',mid='#41404c',light='#696b76',edge='#9b9ba0',metal='#777e88',bright='#c5d0ce',cloth='#39252c',accent='#77434a',skin='#aa927a',shade='#664c46',wood='#6b5142'),
'cleric':dict(out='#181b24',dark='#282c36',mid='#494a52',light='#77736b',edge='#9d967e',metal='#796c4e',bright='#c6b68b',cloth='#302d3b',accent='#6d4a50',skin='#a58c77',shade='#60504c',wood='#615044')}
def draw(kind,pose):
 c=P[kind]; im=Image.new('RGBA',(W,H)); d=ImageDraw.Draw(im)
 # Each pose shifts hips/feet and weapon arm independently; no sprite transformation for walking/attack.
 bob=[0,-1,0,-1,0,-1,1,1,0,0,0,0][pose]
 dx=1 if pose in (5,6,7) else 0
 def poly(points,fill,edge=True):
  pts=[(x+dx,y+bob) for x,y in points];d.polygon(pts,fill=c.get(fill,fill));
  if edge:d.line(pts+[pts[0]],fill=c['out'],width=1)
 def line(points,col,width=1):d.line([(x+dx,y+bob) for x,y in points],fill=c.get(col,col),width=width)
 def dot(x,y,col):d.point((x+dx,y+bob),fill=c.get(col,col))
 if pose==11:
  # hand drawn fallen horizontal silhouette, with a separate weapon.
  poly([(5,51),(9,45),(15,45),(19,49),(28,48),(36,52),(43,53),(44,57),(6,57)],'dark')
  poly([(7,51),(10,46),(17,47),(21,52),(18,55),(9,55)],'mid')
  poly([(19,49),(26,48),(33,51),(34,55),(24,55),(19,53)],'light')
  poly([(33,52),(40,53),(43,56),(34,56)],'metal')
  line([(8,50),(12,48),(16,49)],'edge');line([(22,51),(27,50),(32,52)],'edge')
  if kind=='huntress':line([(4,48),(8,44),(15,43),(22,46)],'wood',2);line([(4,48),(22,46)],'bright')
  elif kind=='duelist':line([(16,45),(42,49)],'bright');line([(16,43),(15,48)],'metal')
  else:line([(10,46),(42,49)],'wood',2);line([(38,46),(43,49),(39,52)],'bright')
  return im
 if pose==10:
  # Kneel: compressed legs, a slumped head and independently drawn arm.
  bob=8
 # cape, class-specific cut
 if kind=='huntress':
  poly([(15,13),(22,13),(21,25),(17,36),(9,47),(4,50),(6,38),(10,29),(11,19)],'cloth')
  poly([(13,17),(17,16),(15,28),(10,38),(8,43),(8,34)],'dark',False)
  line([(12,26),(10,35),(5,47)],'accent');line([(15,21),(14,30),(10,40)],'mid')
 elif kind=='duelist':
  poly([(13,14),(21,13),(20,28),(16,43),(10,51),(5,54),(8,41),(7,32),(9,21)],'cloth')
  poly([(13,18),(15,17),(14,30),(12,41),(8,49),(10,32)],'accent',False)
  line([(10,23),(11,33),(7,45)],'dark');line([(16,28),(14,39),(10,49)],'light')
 else:
  poly([(13,13),(26,14),(29,27),(26,38),(31,54),(27,56),(7,56),(10,42),(10,28),(8,23)],'cloth')
  poly([(13,18),(20,16),(19,38),(15,54),(9,54),(13,38)],'mid',False)
  line([(13,30),(11,48),(9,54)],'metal');line([(22,26),(23,40),(27,54)],'metal')
 # limbs and feet, separate front/back
 if pose==10:
  poly([(17,33),(24,34),(28,39),(23,44),(13,46),(10,44),(17,40)],'dark')
  poly([(25,33),(29,34),(32,40),(36,42),(36,46),(23,46),(22,43)],'mid')
 else:
  backstep=[-2,-2,-5,2,-3,1,-1,1,-2,-2,0,0][pose]
  forestep=[3,3,5,-4,4,-3,5,4,3,3,0,0][pose]
  for x,step,front in [(18,backstep,False),(24,forestep,True)]:
   knee=x+step//2;foot=x+step
   poly([(x-4,33),(x+3,33),(knee+3,44),(foot+2,53),(foot+5,55),(foot+5,57),(foot-4,57),(foot-4,52),(knee-4,45)],'mid' if front else 'dark')
   poly([(x-3,35),(x+1,36),(knee+1,43),(knee-2,44)],'light' if front else 'mid',False)
   poly([(knee-3,45),(knee+2,45),(foot+1,52),(foot-3,53)],'metal' if front else 'dark')
   line([(foot-3,55),(foot+3,55)],'edge' if front else 'mid')
   line([(knee-2,46),(foot-1,51)],'edge' if front else 'light')
 # torso undercoat, shaped waist
 poly([(16,13),(24,13),(29,17),(31,23),(27,30),(28,35),(24,39),(16,39),(12,34),(14,27),(12,22)],'dark')
 if kind=='huntress':
  poly([(14,15),(19,12),(24,13),(28,17),(26,22),(22,20),(17,23),(13,20)],'mid')
  # fur irregular tufts, leather diagonal strap and quiver
  for x,y in [(15,15),(17,14),(20,14),(22,15),(24,16),(14,18),(17,20),(21,19)]:line([(x,y),(x-1,y+2)],'edge')
  poly([(16,22),(23,22),(27,26),(24,32),(17,31),(15,27)],'mid')
  line([(16,22),(25,31)],'wood',2);line([(17,22),(25,30)],'edge')
  poly([(9,17),(12,15),(16,30),(12,33)],'wood');line([(11,17),(8,7)],'wood',2);line([(13,16),(11,6)],'accent',2);line([(15,17),(14,8)],'accent',2)
  for x,y in [(8,7),(11,6),(14,8)]:line([(x-1,y),(x+1,y+2)],'edge')
 elif kind=='duelist':
  poly([(12,17),(18,13),(25,14),(30,18),(28,22),(22,20),(16,24),(12,21)],'metal')
  line([(14,17),(18,15),(22,15),(26,17)],'bright')
  poly([(17,22),(25,21),(28,25),(24,33),(16,31),(14,27)],'mid')
  poly([(18,23),(24,23),(26,26),(22,30),(17,28)],'metal')
  line([(16,22),(15,27),(17,30)],'edge');line([(25,24),(23,28),(20,30)],'bright')
  line([(14,32),(26,33)],'accent',3)
 else:
  poly([(12,17),(18,13),(25,14),(29,17),(28,23),(22,21),(15,23)],'mid')
  line([(13,17),(18,15),(23,15),(27,17)],'bright')
  poly([(17,22),(25,22),(26,30),(23,35),(16,33),(14,27)],'dark')
  poly([(19,21),(23,22),(24,33),(21,37),(18,33)],'metal')
  line([(21,23),(21,32)],'bright');line([(18,26),(24,26)],'bright')
 # belt and worn skirt
 poly([(13,31),(27,32),(28,35),(14,35)],'wood');line([(14,32),(27,33)],'edge');poly([(20,32),(24,32),(24,35),(20,35)],'metal');dot(22,33,'bright')
 # rear arm, gauntlet
 poly([(14,19),(10,22),(9,29),(13,32),(16,28),(14,24)],'mid');line([(11,23),(11,28)],'edge');poly([(10,28),(14,29),(16,32),(13,34),(10,32)],'metal')
 # head and hood, with human proportions and strong shadow
 if kind=='duelist':
  poly([(16,6),(19,2),(24,2),(29,5),(30,11),(27,15),(21,16),(16,12)],'dark')
  poly([(20,4),(25,4),(29,7),(28,11),(25,14),(21,13),(19,9)],'skin')
  poly([(17,7),(18,3),(22,1),(27,3),(29,5),(26,5),(23,4),(21,7),(19,11)],'mid')
  line([(18,5),(22,3),(26,4)],'edge');line([(23,9),(26,9)],'out');dot(27,9,'bright');line([(23,12),(26,12)],'shade');line([(20,13),(24,15),(27,13)],'dark')
 else:
  poly([(14,10),(15,5),(19,2),(24,2),(29,6),(30,10),(27,15),(21,16),(15,13)],'dark')
  poly([(18,6),(22,4),(26,6),(28,9),(26,13),(21,14),(18,11)],'out')
  poly([(23,7),(27,8),(27,11),(25,14),(22,12),(21,9)],'shade')
  line([(24,8),(27,9)],'skin');dot(25,9,'bright');line([(24,11),(26,12)],'out')
  line([(15,9),(17,5),(21,3),(25,4),(28,7)],'edge');line([(15,12),(18,14),(20,15)],'mid')
  if kind=='huntress':poly([(19,12),(26,12),(28,14),(25,16),(19,15)],'cloth');line([(20,13),(26,13)],'accent')
 # weapon arm, action poses are genuinely articulated
 end={0:(33,29),1:(33,28),2:(32,30),3:(34,28),4:(33,29),5:(32,12),6:(38,22),7:(36,33),8:(34,27),9:(31,20),10:(30,26)}[pose]
 hx,hy=end;ex=(28+hx)//2+2;ey=(21+hy)//2
 poly([(27,18),(30,19),(ex+2,ey-1),(hx+2,hy-1),(hx+2,hy+3),(hx-2,hy+3),(ex-2,ey+2),(26,23)],'mid')
 line([(28,19),(ex,ey),(hx,hy)],'edge');poly([(hx-2,hy-1),(hx+2,hy-1),(hx+2,hy+3),(hx-2,hy+3)],'metal');dot(hx,hy,'bright')
 if pose==9:
  poly([(29,17),(36,17),(39,20),(36,24),(29,23)],'wood');line([(30,18),(34,20),(37,19)],'bright');line([(34,20),(34,23)],'edge')
 elif kind=='huntress':
  if pose in (5,6):
   pts=[(37,8),(41,13),(43,22),(41,31),(37,36)]
   line(pts,'wood',2);line([(37,8),(37,36)],'edge');line([(25,22),(44,22)],'bright');poly([(43,20),(46,22),(43,24)],'metal')
  else:
   x=hx+3; y=hy
   pts=[(x-1,y-14),(x+3,y-9),(x+4,y),(x+2,y+9),(x-2,y+14)]
   line(pts,'wood',2);line([(x-1,y-14),(x-2,y+14)],'edge');line(pts[1:4],'edge')
 elif kind=='duelist':
  if pose==5: tip=(39,3)
  elif pose==6: tip=(46,17)
  elif pose==7: tip=(44,43)
  else:tip=(42,11)
  line([(hx,hy),tip],'out',3);line([(hx,hy),tip],'bright',1)
  line([(hx-3,hy-2),(hx+3,hy+2)],'metal',2);dot(hx,hy,'bright')
 else:
  if pose==5:top=(35,2)
  elif pose==6:top=(43,12)
  else:top=(38,7)
  bottom=(max(28,hx-2),min(56,hy+16));line([top,bottom],'out',3);line([top,bottom],'wood',2);line([top,(top[0]-1,top[1]+13)],'edge')
  x,y=top;poly([(x,y-3),(x+2,y-1),(x+1,y+2),(x+5,y+2),(x+5,y+4),(x+1,y+4),(x+1,y+8),(x-1,y+8),(x-1,y+4),(x-5,y+4),(x-5,y+2),(x-1,y+2),(x-2,y-1)],'metal');line([(x,y),(x,y+6)],'bright');line([(x-4,y+3),(x+4,y+3)],'bright')
 # Etched materials: work within the drawn silhouettes; directional highlights, roughness and tiny scratches.
 pix=im.load(); colors={tuple(bytes.fromhex(c[k][1:])):(k) for k in ('mid','light','metal','cloth')}
 original=im.copy().load()
 for y in range(1,H-1):
  for x in range(1,W-1):
   r,g,b,a=original[x,y];mat=colors.get((r,g,b))
   if not a or mat is None:continue
   # Per-pixel material clusters: no blur, no smooth gradients.
   left=original[x-1,y];top=original[x,y-1];right=original[x+1,y];bottom=original[x,y+1]
   interior=all(q[3] for q in (left,top,right,bottom))
   h=((x*29+y*17+(x*y)*13)%23)-11
   v=100+h
   if mat=='metal':
    v+=8 if (x+y)%5<=1 else -9
    if top[:3] != (r,g,b) and top[3]:v+=18
    if bottom[:3] != (r,g,b) and bottom[3]:v-=13
   elif mat=='cloth':v+=8 if (x+2*y)%5==0 else -5
   else:v+=7 if (x+2*y)%7<2 else -3
   if interior and (x+2*y)%7==0:v-=14
   v=max(65,min(132,v));pix[x,y]=(min(255,r*v//100),min(255,g*v//100),min(255,b*v//100),a)
 # soften corner subpixels without extending any silhouette, and constrain per-frame gutter
 for y in range(H):pix[0,y]=(0,0,0,0);pix[47,y]=(0,0,0,0)
 for y in range(1,H-1):
  for x in range(1,W-1):
   r,g,b,a=pix[x,y]
   if a==255 and sum(pix[x+u,y+v][3]==0 for u,v in [(1,0),(-1,0),(0,1),(0,-1)])>=2:pix[x,y]=(r,g,b,191)
 return im
for kind in P:
 sheet=Image.new('RGBA',(W*12,H))
 for i in range(12):sheet.paste(draw(kind,i),(i*W,0))
 sheet.save(OUT/(kind+'_poses.png'))
 bg=Image.new('RGBA',sheet.size,'#343c46');bg.alpha_composite(sheet);bg.resize((W*12*2,H*2),Image.Resampling.NEAREST).convert('RGB').save(OUT/(kind+'_preview.png'))
