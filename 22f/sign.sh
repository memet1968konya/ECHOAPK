set -eu
umask 077
if ! test -f pair.p12; then
openssl rand -hex 28 > pair.pass
keytool -genkeypair -keystore pair.p12 -storepass:file pair.pass -alias player -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=ECHO 22F"
fi
python3 - <<'PY'
from zipfile import ZipFile,ZIP_DEFLATED
with ZipFile('tv.apk') as src, ZipFile('unsigned.apk') as mod, ZipFile('raw.apk','w') as dst:
 for i in src.infolist():
  n=i.filename
  if n in ('META-INF/MANIFEST.MF','META-INF/ECHO.SF','META-INF/ECHO.RSA'):continue
  b=(mod if n=='classes3.dex' else src).read(n)
  if n=='AndroidManifest.xml':
   for a,c in [('at.echo.player\0','at.echo.pairer\0'),('at.echo.player.guncelle','at.echo.pairer.guncelle'),('ECHO PLAYER','ECHO 22F TV')]:
    a,c=[x.encode('utf-16le') for x in (a,c)]
    assert len(a)==len(c) and b.count(a)==1
    b=b.replace(a,c)
  dst.writestr(i,b)
 dst.write('dex/classes.dex','classes4.dex',compress_type=ZIP_DEFLATED)
PY
sdk/zipalign -f 4 raw.apk aligned.apk
out=ECHO-22F-TV.apk
sdk/apksigner sign --ks pair.p12 --ks-pass file:pair.pass --out "$out" aligned.apk
sdk/apksigner verify --verbose "$out" |head -7
sdk/aapt dump badging "$out"|grep -E 'package:|application-label:|launchable-activity'
sdk/zipalign -c 4 "$out"
sha256sum "$out"
