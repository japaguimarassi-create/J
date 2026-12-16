from PIL import Image, ImageDraw
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/chronicle/textures/entity/characters'
OUT.mkdir(parents=True, exist_ok=True)
CHARACTERS = {
'goku_classic': {'skin':(225,166,125),'hair':(25,22,24),'cloth':(224,91,22),'dark':(24,53,105),'accent':(247,172,54),'boot':(28,55,113),'belt':(22,35,69),'eye':(30,31,27),'mark':(247,220,166)},
'vegeta_saiyan': {'skin':(221,158,119),'hair':(20,19,22),'cloth':(27,44,77),'dark':(14,23,43),'accent':(218,221,224),'boot':(230,231,224),'belt':(186,143,58),'eye':(25,27,30),'mark':(255,235,181)},
'piccolo_guardian': {'skin':(83,164,72),'hair':(55,108,49),'cloth':(104,43,130),'dark':(51,25,77),'accent':(230,226,211),'boot':(117,77,48),'belt':(18,58,126),'eye':(225,217,167),'mark':(211,81,91)},
'frieza_final': {'skin':(228,224,232),'hair':(237,234,242),'cloth':(235,232,240),'dark':(113,51,163),'accent':(169,92,220),'boot':(231,228,237),'belt':(116,44,153),'eye':(178,40,74),'mark':(255,255,255)}}
def paint(name,p):
 im=Image.new('RGBA',(64,64),(0,0,0,0));d=ImageDraw.Draw(im);s=p['skin'];h=p['hair'];c=p['cloth'];dk=p['dark'];a=p['accent'];b=p['boot'];belt=p['belt'];eye=p['eye'];mark=p['mark']
 def r(box,col):d.rectangle(box,fill=col)
 def l(points,col,w=1):d.line(points,fill=col,width=w)
 r((8,8,15,15),s);r((0,8,7,15),tuple(max(0,x-18) for x in s));r((16,8,23,15),tuple(min(255,x+12) for x in s));r((24,8,31,15),s);r((8,0,15,7),h);r((16,0,23,7),tuple(min(255,x+18) for x in h))
 l([(9,10),(11,10)],eye);l([(13,10),(14,10)],eye);l([(10,9),(11,9)],h);l([(13,9),(14,9)],h);d.point((12,12),fill=tuple(max(0,x-35) for x in s));l([(10,14),(13,14)],tuple(max(0,x-55) for x in s));l([(8,3),(10,1),(12,3),(14,1),(15,2)],h)
 r((20,20,27,31),c);r((32,20,39,31),c);r((16,20,19,31),dk);r((28,20,31,31),dk);r((20,16,27,19),dk);r((28,16,35,19),dk);r((20,20,27,21),s);l([(20,22),(23,24),(27,22)],a);l([(21,25),(23,27),(22,30)],tuple(max(0,x-45) for x in c));l([(26,25),(24,28),(26,31)],tuple(min(255,x+25) for x in c));l([(32,23),(35,25),(37,30)],tuple(max(0,x-35) for x in c));r((22,28,25,29),a)
 for x0,y0 in ((40,20),(32,52)):
  r((x0,y0,x0+3,y0+11),s);r((x0+4,y0,x0+7,y0+11),s);l([(x0,y0+3),(x0+2,y0+4),(x0+3,y0+7)],tuple(max(0,z-28) for z in s));l([(x0+4,y0+2),(x0+6,y0+5),(x0+7,y0+8)],tuple(min(255,z+22) for z in s));r((x0,y0+8,x0+3,y0+10),dk if name=='goku_classic' else a);r((x0+4,y0+8,x0+7,y0+10),dk if name=='goku_classic' else a)
 r((4,20,7,31),c);r((8,20,11,31),c);r((0,20,3,31),dk);r((12,20,15,31),dk);r((4,16,7,19),dk);r((8,16,11,19),dk);l([(4,24),(6,26),(5,30)],tuple(max(0,x-38) for x in c));l([(9,24),(10,27),(9,30)],tuple(min(255,x+28) for x in c));r((4,29,7,31),b);r((8,29,11,31),b);l([(4,30),(7,30)],a);l([(8,30),(11,30)],a);r((20,27,27,28),belt);l([(20,27),(23,28),(27,27)],a)
 if name=='vegeta_saiyan':r((21,22,26,26),(225,228,232));r((22,23,25,25),(236,238,241));r((22,26,25,27),(194,145,58));l([(21,22),(20,24),(21,26)],a);l([(26,22),(27,24),(26,26)],a)
 elif name=='piccolo_guardian':r((20,22,27,24),dk);r((21,22,26,23),c);r((16,22,19,29),(224,220,207));r((28,22,31,29),(224,220,207))
 elif name=='frieza_final':r((21,22,26,25),tuple(min(255,x+8) for x in s));r((22,23,25,24),a);r((20,26,27,28),dk);l([(20,23),(21,22),(22,23)],a);l([(25,23),(26,22),(27,23)],a)
 else:r((20,22,27,23),dk);r((23,25,24,26),mark)
 l([(20,20),(27,20)],tuple(min(255,x+34) for x in c));l([(4,20),(7,20)],tuple(min(255,x+34) for x in c))
 return im.resize((128,128),Image.Resampling.NEAREST)
for name,p in CHARACTERS.items():paint(name,p).save(OUT/f'{name}.png',optimize=True)
