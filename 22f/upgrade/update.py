from pathlib import Path
src=Path('unpack/smali_classes3/at/echo/player')
for f in src.glob('*.smali'):
 s=f.read_text()
 new=s.replace('at.echo.player.guncelle','at.echo.pairer.guncelle').replace('at.echo.player.UPDATE','at.echo.pairer.UPDATE').replace('"surum.json?t="','"22f/surum.json?t="').replace('"tv.apk?v="','"ECHO-22F-TV.apk?v="')
 if s!=new:f.write_text(new)
