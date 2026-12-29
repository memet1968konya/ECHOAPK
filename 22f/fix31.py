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
s,n=re.subn(r'(?m)^(\s*versionCode:\s*).+$',r'\g<1>19',s)
assert n==1
s,n=re.subn(r'(?m)^(\s*versionName:\s*).+$',r'\g<1>3.4',s)
assert n==1
p.write_text(s)


# Collapse secondary login controls, preserving their original handlers and state.
p=root/"smali_classes3/at/echo/player/Player.smali"
s=p.read_text()
a=s.index(".method private login()V")
b=s.index(".end method",a)
m=s[a:b]
needle="    .line 235\n"
assert m.count(needle)==1
m=m.replace(needle,"""    iget-object v0, v10, Lat/echo/player/Player;->panel:Landroid/widget/LinearLayout;
    invoke-static {v0, v8}, Lat/echo/player/LoginMenu;->install(Landroid/widget/LinearLayout;Landroid/widget/CheckBox;)V

"""+needle)
a1=m.index("    .line 238\n")
m=m[:a1]+"    return-void\n"
p.write_text(s[:a]+m+s[b:])
p=p.parent/"LoginMenu.smali"
p.write_text(r"""
.class public final Lat/echo/player/LoginMenu;
.super Ljava/lang/Object;
.implements Landroid/view/View$OnClickListener;

.field private final views:Ljava/util/ArrayList;
.field private expanded:Z

.method public constructor <init>(Ljava/util/ArrayList;)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Lat/echo/player/LoginMenu;->views:Ljava/util/ArrayList;
    return-void
.end method

.method public static install(Landroid/widget/LinearLayout;Landroid/widget/CheckBox;)V
    .locals 8
    new-instance v0, Ljava/util/ArrayList;
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
    const/4 v1, 0x2
    const/4 v7, 0x0
    invoke-virtual {p0}, Landroid/widget/LinearLayout;->getChildCount()I
    move-result v2
    :loop
    if-ge v1, v2, :done
    invoke-virtual {p0, v1}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;
    move-result-object v3
    if-eq v3, p1, :next
    instance-of v4, v3, Landroid/widget/Button;
    if-eqz v4, :hide
    move-object v4, v3
    check-cast v4, Landroid/widget/Button;
    invoke-virtual {v4}, Landroid/widget/Button;->getText()Ljava/lang/CharSequence;
    move-result-object v5
    const-string v6, "Panel koduyla giri\u015f"
    invoke-virtual {v6, v5}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z
    move-result v6
    if-nez v6, :panel
    const-string v6, "Ba\u011flan    \u2192"
    invoke-virtual {v6, v5}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z
    move-result v6
    if-nez v6, :next
    const-string v6, "BA\u011eLAN"
    invoke-virtual {v6, v5}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z
    move-result v6
    if-nez v6, :next
    goto :hide
    :panel
    move-object v7, v3
    goto :next
    :hide
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    const/16 v4, 0x8
    invoke-virtual {v3, v4}, Landroid/view/View;->setVisibility(I)V
    :next
    add-int/lit8 v1, v1, 0x1
    goto :loop
    :done
    invoke-virtual {p0}, Landroid/widget/LinearLayout;->getContext()Landroid/content/Context;
    move-result-object v1
    new-instance v2, Landroid/widget/Button;
    invoke-direct {v2, v1}, Landroid/widget/Button;-><init>(Landroid/content/Context;)V
    const-string v3, "Ayarlar"
    invoke-virtual {v2, v3}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V
    const/4 v3, 0x0
    invoke-virtual {v2, v3}, Landroid/widget/Button;->setAllCaps(Z)V
    new-instance v3, Lat/echo/player/LoginMenu;
    invoke-direct {v3, v0}, Lat/echo/player/LoginMenu;-><init>(Ljava/util/ArrayList;)V
    invoke-virtual {v2, v3}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V
    invoke-virtual {p0, p1}, Landroid/widget/LinearLayout;->indexOfChild(Landroid/view/View;)I
    move-result v3
    add-int/lit8 v3, v3, 0x1
    invoke-virtual {p0, v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;I)V
    if-eqz v7, :end
    invoke-virtual {v7}, Landroid/view/View;->requestFocus()Z
    :end
    return-void
.end method

.method public onClick(Landroid/view/View;)V
    .locals 5
    iget-boolean v0, p0, Lat/echo/player/LoginMenu;->expanded:Z
    xor-int/lit8 v0, v0, 0x1
    iput-boolean v0, p0, Lat/echo/player/LoginMenu;->expanded:Z
    const/4 v1, 0x0
    if-nez v0, :visible
    const/16 v1, 0x8
    :visible
    iget-object v2, p0, Lat/echo/player/LoginMenu;->views:Ljava/util/ArrayList;
    invoke-virtual {v2}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;
    move-result-object v2
    :loop
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z
    move-result v3
    if-eqz v3, :done
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Landroid/view/View;
    invoke-virtual {v3, v1}, Landroid/view/View;->setVisibility(I)V
    goto :loop
    :done
    check-cast p1, Landroid/widget/Button;
    if-eqz v0, :closed
    const-string v4, "Ayarlari kapat"
    goto :label
    :closed
    const-string v4, "Ayarlar"
    :label
    invoke-virtual {p1, v4}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V
    return-void
.end method
""")


# Do not automatically load the first bouquet or start its first stream.
p=root/"smali_classes3/at/echo/player/Player.smali"
s=p.read_text()
a=s.index(".method categories(")
b=s.index(".end method",a)
m=s[a:b]
i=m.index("    .line 484")
m=m[:i]+"""    iget-object p1, p0, Lat/echo/player/Player;->groups:Landroid/widget/ListView;
    invoke-virtual {p1}, Landroid/widget/ListView;->requestFocus()Z
    const/4 p2, 0x0
    invoke-virtual {p1, p2}, Landroid/widget/ListView;->setSelection(I)V
    return-void
"""
s=s[:a]+m+s[b:]
a=s.index(".method openLive(")
b=s.index(".end method",a)
m=s[a:b]
i=m.index("    .line 558")
m=m[:i]+"    return-void\n"
s=s[:a]+m+s[b:]
# Keep normal list navigation until a stream is playing.
p.write_text(s)

# Preserve encrypted credentials unless the user explicitly unchecks remember.
p=root/"smali_classes3/at/echo/player/Player.smali"
s=p.read_text()
a=s.index(".method private login()V")
b=s.index(".end method",a)
m=s[a:b]
m=m.replace('invoke-interface {v9, v0, v14}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z\n\n    move-result v0','const/4 v0, 0x1',1)
old='    invoke-interface {v9}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;\n\n    move-result-object v0\n\n    invoke-interface {v0, v3}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;\n\n    move-result-object v0\n\n    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V'
assert old in m
m=m.replace(old,'    nop',1)
s=s[:a]+m+s[b:]
a=s.index(".method synthetic lambda$7$")
b=s.index(".end method",a)
m=s[a:b]
old='    const-string p5, "vault"\n\n    invoke-interface {p3, p5, p4}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;\n\n    move-result-object p3'
assert old in m
m=m.replace(old,'    if-eqz p4, :keep_vault\n\n'+old+'\n\n    :keep_vault')
s=s[:a]+m+s[b:]
p.write_text(s)

# Narrow bouquet and channel columns, widen preview.
p=root/"smali_classes3/at/echo/player/Player.smali"
s=p.read_text()
a=s.index(".method liveShell()V")
b=s.index(".end method",a)
m=s[a:b]
for old,new in [("0x3f1d70a4    # 0.615f","0x3ecccccd    # 0.4f"),("0x3ec51eb8    # 0.385f","0x3f19999a    # 0.6f"),("const/high16 v7, 0x3f000000    # 0.5f","const v7, 0x3ec00000    # 0.375f")]:
    assert m.count(old)==1
    m=m.replace(old,new)
old="    .line 451\n"
assert m.count(old)==1
m=m.replace(old,old+"    const/high16 v7, 0x3f200000    # 0.625f\n")
p.write_text(s[:a]+m+s[b:])
# Remove opening text only; retain playback error messages.
p=p.parent/"Watch.smali"
s=p.read_text()
a=s.index('    const-string v5, "Media3"')
b=s.index('    .line 45',a)
m=s[a:b]
old="    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"
assert m.count(old)==1
m=m.replace(old,'    const-string v4, ""\n\n'+old)
p.write_text(s[:a]+m+s[b:])
