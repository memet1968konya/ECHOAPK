from pathlib import Path
import re
root=Path("unpack")
p=root/"smali_classes3/at/echo/player/Player.smali"
s=p.read_text()
assert ".method public dispatchKeyEvent(" not in s
s += """
.method public dispatchKeyEvent(Landroid/view/KeyEvent;)Z
    .locals 8
    iget-object v0, p0, Lat/echo/player/Player;->current:Landroid/view/View;
    iget-object v1, p0, Lat/echo/player/Player;->split:Landroid/view/View;
    if-ne v0, v1, :fallback
    iget-object v0, p0, Lat/echo/player/Player;->watch:Lat/echo/player/Watch;
    if-eqz v0, :fallback
    iget-object v1, p0, Lat/echo/player/Player;->liveList:Landroid/widget/ListView;
    if-eqz v1, :fallback
    invoke-virtual {p0}, Landroid/app/Activity;->getCurrentFocus()Landroid/view/View;
    move-result-object v2
    iget-boolean v3, p0, Lat/echo/player/Player;->full:Z
    if-nez v3, :keys
    if-eq v2, v1, :keys
    if-ne v2, v0, :fallback
    :keys
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I
    move-result v2
    const/16 v3, 0x17
    if-eq v2, v3, :ok
    const/16 v3, 0x42
    if-eq v2, v3, :ok
    const/16 v3, 0x13
    if-eq v2, v3, :up
    const/16 v3, 0xa6
    if-eq v2, v3, :up
    const/16 v3, 0x14
    if-eq v2, v3, :down
    const/16 v3, 0xa7
    if-ne v2, v3, :fallback
    :down
    const/4 v4, 0x1
    goto :change
    :up
    const/4 v4, -0x1
    :change
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I
    move-result v2
    if-nez v2, :handled
    invoke-virtual {v1}, Landroid/widget/ListView;->getCount()I
    move-result v3
    if-lez v3, :handled
    iget v2, p0, Lat/echo/player/Player;->active:I
    add-int/2addr v2, v4
    if-gez v2, :upper
    add-int/lit8 v2, v3, -0x1
    :upper
    if-lt v2, v3, :select
    const/4 v2, 0x0
    :select
    invoke-virtual {v1, v2}, Landroid/widget/ListView;->setSelection(I)V
    invoke-virtual {v1, v2}, Landroid/widget/ListView;->getItemIdAtPosition(I)J
    move-result-wide v5
    const/4 v4, 0x0
    invoke-virtual {v1, v4, v2, v5, v6}, Landroid/widget/ListView;->performItemClick(Landroid/view/View;IJ)Z
    iget-boolean v2, p0, Lat/echo/player/Player;->full:Z
    if-eqz v2, :handled
    iget-object v0, p0, Lat/echo/player/Player;->watch:Lat/echo/player/Watch;
    if-eqz v0, :handled
    invoke-virtual {v0}, Landroid/view/View;->requestFocus()Z
    goto :handled
    :ok
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I
    move-result v2
    if-nez v2, :handled
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getRepeatCount()I
    move-result v2
    if-nez v2, :handled
    invoke-virtual {p0}, Lat/echo/player/Player;->toggle()V
    :handled
    const/4 v0, 0x1
    return v0
    :fallback
    invoke-super {p0, p1}, Landroid/app/Activity;->dispatchKeyEvent(Landroid/view/KeyEvent;)Z
    move-result v0
    return v0
.end method
"""
p.write_text(s)
# Preserve TLS validation; expose exception type rather than a misleading generic error.
p=root/"smali_classes4/at/echo/player/Pair.smali"
s=p.read_text()
old=r'    move-exception v0'+'\n\n    const/4 v0, 0x0\n\n    const-string v1, "Panelin g'+r'\u00fcvenli ba\u011flant\u0131s\u0131 kurulamad\u0131. HTTPS ve 8443 portunu kontrol edin."'
assert s.count(old)==1
s=s.replace(old,'''    move-exception v0

    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v1
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;
    move-result-object v1
    const/4 v0, 0x0''')
p.write_text(s)
# apktool decodes manifest package to the original namespace; restore installed application ID.
p=root/"AndroidManifest.xml"
s=p.read_text()
assert 'package="at.echo.player"' in s
p.write_text(s.replace('package="at.echo.player"','package="at.echo.pairer"',1))
p=root/"apktool.yml"
s=p.read_text()
s,n=re.subn(r'(?m)^(\s*versionCode:\s*).+$',r'\g<1>16',s)
assert n==1
s,n=re.subn(r'(?m)^(\s*versionName:\s*).+$',r'\g<1>3.1',s)
assert n==1
p.write_text(s)
