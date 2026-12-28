from pathlib import Path
import struct,hashlib,json
aar=Path("libvlc.aar").read_bytes()
if hashlib.sha256(aar).hexdigest()!="ee3392ee90b8dc36bee683191aed1c77a250e8329b8688630d05f8f9486ed726":raise ValueError("unexpected LibVLC")
parts=Path("signed.parts").read_bytes()
out=bytearray()
for _ in range(6):
 n,pos,length=struct.unpack_from('<III',parts)
 out.extend(parts[12:12+n])
 out.extend(aar[pos:pos+length])
 parts=parts[12+n:]
out.extend(parts)
meta=json.loads(Path("surum.json").read_text())
if len(out)!=meta["boyut"] or hashlib.sha256(out).hexdigest()!=meta["sha256"]:raise ValueError("APK mismatch")
Path("tv.apk").write_bytes(out)
