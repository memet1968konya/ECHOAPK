from pathlib import Path
import re
d=Path('unpack/smali_classes3/at/echo/player')
for name in ['Server','Player','UpdateJob','Guncelle']:
 f=d/(name+'.smali')
 s=f.read_text()
 if name=='Server':
  s=s.replace('.locals 4','.locals 5',1).replace('filled-new-array {v2, v3, v0, v1}', 'const-string v4, "163.172.82.63"\n\n    filled-new-array {v2, v3, v0, v1, v4}').replace('[1-4]','[1-5]')
  s=s.replace('    .line 15','''    const-string v0, "05"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :plain
    const-string v0, "https://163.172.82.63:8443"
    return-object v0
    :plain
    .line 15''',1)
 if name=='Player':
  s=s.replace('[1-4]','(?:[1-5]|05)').replace(r'1 \u2013 4',r'1 \u2013 5').replace(r'1\u20134',r'1\u20135')
  anchor='    move-result-object v1\n\n    .line 231\n    new-instance v2, Lat/echo/player/Player$$ExternalSyntheticLambda4;'
  assert s.count(anchor)==1
  s=s.replace(anchor,anchor.replace('    .line 231','    invoke-static {v10, v12, v4, v15, v1}, Lat/echo/player/Pair;->attach(Landroid/app/Activity;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/Button;)V\n\n    .line 231'))
 if name in ['Guncelle','UpdateJob']:
  sig='bak(Landroid/app/Activity;Z)V' if name=='Guncelle' else 'schedule(Landroid/content/Context;)V'
  start=s.index('\n',s.index('.method static '+sig))
  s=s[:start]+'\n    .locals 0\n    return-void\n'+s[s.index('.end method',start):]
 f.write_text(s)
