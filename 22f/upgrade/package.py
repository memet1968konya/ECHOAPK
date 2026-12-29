from zipfile import ZipFile,ZIP_DEFLATED
import struct
from pathlib import Path
with ZipFile('tv.apk') as src, ZipFile('unsigned.apk') as mod, ZipFile('raw.apk','w') as dst:
 for i in src.infolist():
  n=i.filename
  if n in ('META-INF/MANIFEST.MF','META-INF/ECHO.SF','META-INF/ECHO.RSA'):continue
  b=(mod if n=='classes3.dex' else src).read(n)
  if n=='AndroidManifest.xml':
   for a,c in [('at.echo.player\0','at.echo.pairer\0'),('at.echo.player.guncelle','at.echo.pairer.guncelle'),('ECHO PLAYER','ECHO 22F TV'),('2.9','3.0')]:
    a,c=[x.encode('utf-16le') for x in (a,c)]
    assert len(a)==len(c) and b.count(a)==1
    b=b.replace(a,c)
   vc=struct.pack('<II',0x10000008,14)
   assert b.count(vc)==1
   b=b.replace(vc,struct.pack('<II',0x10000008,15))
  dst.writestr(i,b)
 dst.write('dex/classes.dex','classes4.dex',compress_type=ZIP_DEFLATED)
