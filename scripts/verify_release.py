#!/usr/bin/env python3
"""Check (and optionally publish) one APK release. Never publish a temporary key."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import shutil
import subprocess
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
PACKAGE = "at.dizi.rehber"
# SHA-256 of the certificate of the already-distributed original tv.apk.
ORIGINAL = "30d08dbfe9a90bcde1bd4eaaaa195120b77111056aaa06d8f33edda12195df1f"
ANDROID = "{http://schemas.android.com/apk/res/android}"

def output(*args):
    return subprocess.check_output(args, text=True, stderr=subprocess.STDOUT)

def metadata(apk):
    match = re.search(
        r"^package: name='([^']+)' versionCode='([0-9]+)' versionName='([^']+)'",
        output("aapt", "dump", "badging", str(apk)), re.M,
    )
    if not match:
        raise SystemExit("APK paket/sürüm bilgisi okunamadı.")
    return match[1], int(match[2]), match[3]

def signer(apk):
    result = output("apksigner", "verify", "--print-certs", str(apk))
    certs = re.findall(r"^Signer #[0-9]+ certificate SHA-256 digest:\s*([0-9a-fA-F:]+)\s*$", result, re.M)
    return [c.replace(":", "").lower() for c in certs]

def sha256(apk):
    digest = hashlib.sha256()
    with apk.open("rb") as f:
        for block in iter(lambda: f.read(1024 * 1024), b""):
            digest.update(block)
    return digest.hexdigest()

def validate(old, new, publishing):
    pn, code, name = metadata(new)
    old_pn, old_code, old_name = metadata(old)
    manifest = ET.parse(ROOT / "AndroidManifest.xml").getroot()
    current = json.loads((ROOT / "surum.json").read_text())
    if old_pn != PACKAGE or signer(old) != [ORIGINAL]:
        raise SystemExit("Mevcut tv.apk orijinal paket veya imzayla eşleşmiyor; yayın durduruldu.")
    if current.get("kod") != old_code or current.get("ad") != old_name:
        raise SystemExit("Mevcut tv.apk ile surum.json uyumsuz; yayın durduruldu.")
    if current.get("sha256") and current["sha256"] != sha256(old):
        raise SystemExit("Mevcut tv.apk SHA-256 değeri uyumsuz.")
    if current.get("boyut") and current["boyut"] != old.stat().st_size:
        raise SystemExit("Mevcut tv.apk boyutu uyumsuz.")
    if (pn, code, name) != (PACKAGE, int(manifest.attrib[ANDROID+"versionCode"]), manifest.attrib[ANDROID+"versionName"]):
        raise SystemExit("Derlenen paket/sürüm kaynak manifest ile eşleşmiyor.")
    if code <= old_code:
        raise SystemExit("Yeni sürüm kodu mevcut sürümden büyük olmalıdır.")
    certs = signer(new)
    if not certs:
        raise SystemExit("Yeni APK imza doğrulamasından geçmedi.")
    if publishing and certs != [ORIGINAL]:
        raise SystemExit("Yeni APK'nın imzası orijinalden farklı. tv.apk ve surum.json değiştirilmeyecek.")
    size = new.stat().st_size
    if not 0 < size <= 60000000:
        raise SystemExit("APK boyutu kabul edilen sınırın dışında.")
    return {"kod": code, "ad": name, "sha256": sha256(new), "boyut": size}

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--publish", action="store_true")
    args = parser.parse_args()
    old = ROOT / "tv.apk"
    new = ROOT / "out" / "DiziRehberim.apk"
    data = validate(old, new, args.publish)
    print("APK doğrulandı: " + json.dumps(data, ensure_ascii=False))
    if args.publish:
        shutil.copyfile(new, old)
        (ROOT / "surum.json").write_text(json.dumps(data, ensure_ascii=False) + "\n")
        print("APK ve sürüm bilgisi aynı commit için hazır.")
    else:
        print("TEST: imza sürekliliği yalnızca gerçek yayın sırasında zorunludur. Hiçbir dosya yayınlanmadı.")

if __name__ == "__main__":
    main()
