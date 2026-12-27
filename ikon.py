# icon and TV banner, drawn from the same logo
from PIL import Image,ImageDraw
def halka(d,x,y,r,k):
    for a,b,c in((42,13,"#ffc94d"),(22,7,"#ab8a3c")):d.ellipse((x-(a+b/2)*k,y-(a+b/2)*k,x+(a+b/2)*k,y+(a+b/2)*k),outline=c,width=round(b*k))
    d.ellipse((x-8*k,y-8*k,x+8*k,y+8*k),fill="#ffc94d")
def cizgi(d,p,k,w="#f1f2f4"):
    d.line(p,fill=w,width=round(17*k),joint="curve");r=8.5*k
    for x,y in p:d.ellipse((x-r,y-r,x+r,y+r),fill=w)
i=Image.new("RGB",(768,768),"#101216");halka(ImageDraw.Draw(i),384,384,0,5.2);i.resize((192,192),Image.LANCZOS).save("res/drawable-nodpi/ikon.png")
k=8;i=Image.new("RGB",(4096,2304),"#101216");d=ImageDraw.Draw(i);X=2048-215*k;Y=1152-55*k;P=lambda *q:[(X+a*k,Y+b*k) for a,b in q]
import math
cizgi(d,P((76,14),(14,14),(14,96),(76,96)),k);cizgi(d,P((14,55),(64,55)),k)
cizgi(d,P(*[(148+42*math.cos(t/40*2*math.pi*.735+.765),55-42*math.sin(t/40*2*math.pi*.735+.765)) for t in range(41)]),k)
cizgi(d,P((214,14),(214,96)),k);cizgi(d,P((284,14),(284,96)),k);cizgi(d,P((214,55),(284,55)),k);halka(d,X+372*k,Y+55*k,0,k)
i.resize((640,360),Image.LANCZOS).save("res/drawable-nodpi/afis.png")
