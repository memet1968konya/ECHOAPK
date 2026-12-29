set -eu
echo "d1d61f564c495ce753a18678716da9772aaf1b889433f9cc8bc39d53af326ef2  tv.apk" | sha256sum -c -
java -jar apktool.jar d -r -f tv.apk -o unpack
python3 patch.py
bash build.sh
python3 - <<'PY'
from zipfile import ZipFile,ZIP_DEFLATED
import struct
with ZipFile('tv.apk') as src, ZipFile('unsigned.apk') as mod, ZipFile('raw.apk','w') as dst:
 for i in src.infolist():
  n=i.filename
  if n in ('META-INF/MANIFEST.MF','META-INF/ECHO.SF','META-INF/ECHO.RSA'):continue
  b=(mod if n=='classes3.dex' else src).read(n)
  if n=='AndroidManifest.xml':
   a='2.9'.encode('utf-16le')
   vc=struct.pack('<II',0x10000008,14)
   assert b.count(a)==1 and b.count(vc)==1
   b=b.replace(a,'3.0'.encode('utf-16le')).replace(vc,struct.pack('<II',0x10000008,15))
  dst.writestr(i,b)
 dst.write('dex/classes.dex','classes4.dex',compress_type=ZIP_DEFLATED)
PY
sdk/zipalign -f 4 raw.apk player-3.0-unsigned.apk
sdk/aapt dump badging player-3.0-unsigned.apk|head -1
