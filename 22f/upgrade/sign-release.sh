#!/bin/bash
set -euo pipefail
umask 077
python3 package.py
sdk/zipalign -f 4 raw.apk aligned.apk
out=ECHO-22F-TV.apk
sdk/apksigner sign --ks "${1:?encrypted keystore}" --ks-pass "file:${2:?password file}" --ks-key-alias player --out "$out" aligned.apk
sdk/apksigner verify --verbose --print-certs "$out" >check.txt
grep -Fx 'Signer #1 certificate SHA-256 digest: 4e081826395a486eaee2ea482ddda8fc26290a5c61e095bd8efe17931f0c5a28' check.txt
sdk/aapt dump badging "$out" >badging.txt
grep -F "package: name='at.echo.pairer' versionCode='15' versionName='3.0'" badging.txt
sdk/zipalign -c 4 "$out"
python3 - <<'PY'
from zipfile import ZipFile
from pathlib import Path
import hashlib,json
apk=Path('ECHO-22F-TV.apk')
with ZipFile(apk) as z:
 assert not z.testzip()
 d=z.read('classes3.dex')
 for s in [b'22f/surum.json?t=',b'ECHO-22F-TV.apk?v=',b'content://at.echo.pairer.guncelle/yeni.apk',b'163.172.82.63',b'at.echo.pairer.UPDATE']:
  assert s in d,s
 assert b'://at.echo.player.guncelle' not in d
 assert b'8443/echo-pair' in z.read('classes4.dex')
Path('surum.json').write_text(json.dumps(dict(kod=15,ad="3.0",boyut=apk.stat().st_size,sha256=hashlib.sha256(apk.read_bytes()).hexdigest()))+'\n')
PY
