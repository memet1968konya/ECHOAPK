#!/bin/bash
set -euo pipefail
umask 077
expected=e3d466e2b02c16e3d1011f3c138dc23230e5a246d1ddc6a625052270d973003e
mkdir -p out
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
sdk/apksigner sign --ks "${1:?Original keystore path required}" --out "$temp/tv.apk" player-3.0-unsigned.apk
sdk/apksigner verify --verbose --print-certs "$temp/tv.apk" > "$temp/signer"
grep -Fx "Signer #1 certificate SHA-256 digest: $expected" "$temp/signer" || { echo 'İmza 2.9 ile eşleşmedi'; exit 1; }
sdk/aapt dump badging "$temp/tv.apk" > "$temp/badging"
grep -F "package: name='at.echo.player' versionCode='15' versionName='3.0'" "$temp/badging"
sdk/zipalign -c 4 "$temp/tv.apk"
python3 - "$temp" <<'PY'
import hashlib,sys,json,pathlib
d=pathlib.Path(sys.argv[1])
b=(d/'tv.apk').read_bytes()
(d/'surum.json').write_text(json.dumps(dict(kod=15,ad="3.0",boyut=len(b),sha256=hashlib.sha256(b).hexdigest())))
PY
mv "$temp"/{tv.apk,surum.json} out/
