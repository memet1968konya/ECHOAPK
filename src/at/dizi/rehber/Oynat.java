package at.dizi.rehber;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;

/** Shows the channel's own page. With a remote the arrows move a pointer, on a phone it is touched as usual. */
public class Oynat extends Activity {
    WebView w; FrameLayout kok; View tam; WebChromeClient.CustomViewCallback bitti; Isaret ok;
    float x, y; final Handler el = new Handler(); final Runnable gizle = new Runnable() { public void run() { ok.setVisibility(View.GONE); } };

    TextView yazi, baslik, zaman, simge, perde; ProgressBar cubuk; LinearLayout serit; String betik; int deneme, tur; boolean basladi; char durum = 0; boolean tv, sayfa;   // durum: v = video under control, i = foreign frame
    final Runnable sus = new Runnable() { public void run() { yazi.setVisibility(View.GONE); } };
    final Runnable seritSus = new Runnable() { public void run() { serit.setVisibility(View.GONE); } };
    final Runnable perdeAc = new Runnable() { public void run() { perde.setVisibility(View.GONE); } };
    final Runnable bak = new Runnable() { public void run() { if (w == null) return; if (!sayfa && tam == null) komut(0, 0); el.postDelayed(this, durum == 0 || !basladi ? 500 : 1000); } };

    void komut(final int ne, int sn) {
        w.evaluateJavascript(betik + "(" + ne + "," + sn + ")", new ValueCallback<String>() { public void onReceiveValue(String c) {
            if (w == null || sayfa || c == null) return;
            c = c.replace("\"", ""); char d = c.isEmpty() || c.equals("null") ? 0 : c.charAt(0);
            if (d == 'c') { if (perde.getVisibility() == View.VISIBLE) { perdeAc.run(); if (tv) goster(); soyle("Kanal çerez izni soruyor. Yanıtlayınca bölüm açılır.", 6000); } return; }
            if (d != 0 && durum == 0) {
                ekran(true); if (!tv) setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            }
            if (d == 'b') {   // the page waits for its own play button
                String[] a = c.split("\\|"); if (++basTur % 6 == 2 && basTur < 40) { x = Float.parseFloat(a[1]) * w.getWidth(); y = Float.parseFloat(a[2]) * w.getHeight(); tikla(); }
                return;
            }
            durum = d;
            if (d == 0) return;
            if (d == 'i') {
                if (ne == 1) orta(); else if (!basladi && ++tur % 5 == 3 && deneme < 1) { deneme++; orta(); }
                if (!basladi && tur > 6) { basladi = true; perdeAc.run(); }
                return;
            }
            String[] a = c.split("\\|"); if (a.length < 5) return;
            boolean durdu = a[1].equals("1"), reklam = a[2].equals("0"); int an = Integer.parseInt(a[3]), son = Integer.parseInt(a[4]);
            if (!basladi) {   // press the channel's own play button first, so that everything runs as on its page
                if (!durdu && (an > 0 || son > 0)) { basladi = true; perdeAc.run(); if (tv) seritGoster(5000); }
                else { tur++; if (tur == 3 || tur == 9) orta(); else if (tur == 15) komut(3, 0); else if (tur > 24) { basladi = true; perdeAc.run(); if (tv) soyle("Başlatmak için OK tuşuna basın", 5000); } }
            }
            simge.setText(durdu ? "❚❚" : "►"); cubuk.setMax(Math.max(1, son)); cubuk.setProgress(an);
            zaman.setText(reklam && son > 0 ? "Reklam  " + sure("" + Math.max(0, son - an)) : sure(a[3]) + (son == 0 ? "" : "  /  " + sure(a[4])));
            if (ne == 1) seritGoster(durdu ? 3600000 : 4000);
            if (ne == 2) { seritGoster(4000); if (reklam) soyle("Reklam sırasında sarılamaz", 2000); }
        } });
    }
    int basTur; boolean bulunamadi;
    final Runnable yok = new Runnable() { public void run() {
        if (basladi || perde.getVisibility() != View.VISIBLE) return;
        if (durum != 0) { perdeAc.run(); return; }
        bulunamadi = true; perde.setText(getIntent().getStringExtra("ad") + "\n\nBu bölümün videosu açılmadı.\nKanal videoyu sitesinden kaldırmış veya bulunduğunuz ülkeye kapatmış olabilir.\n\nOK: kanalın sayfasını göster     Geri: listeye dön");
    } };
    void sayfayaDon() { bulunamadi = false; sayfa = true; durum = 0; perdeAc.run(); seritSus.run(); ekran(false); w.getSettings().setLoadsImagesAutomatically(true); w.reload(); }
    void yeniden() {
        boolean once = getIntent().getBooleanExtra("tekrar", false); finish();
        if (once) Toast.makeText(getApplicationContext(), "Bu sayfa cihazın belleğine sığmadı.", Toast.LENGTH_LONG).show();
        else startActivity(new android.content.Intent(getIntent()).putExtra("tekrar", true));
    }
    static String sure(String s) { int t = Integer.parseInt(s); return t >= 3600 ? String.format(java.util.Locale.ROOT, "%d:%02d:%02d", t / 3600, t / 60 % 60, t % 60) : String.format(java.util.Locale.ROOT, "%d:%02d", t / 60, t % 60); }
    void soyle(String s, int ms) { yazi.setText(s); yazi.setVisibility(View.VISIBLE); yazi.bringToFront(); el.removeCallbacks(sus); el.postDelayed(sus, ms); }
    void seritGoster(int ms) { serit.setVisibility(View.VISIBLE); serit.bringToFront(); el.removeCallbacks(seritSus); el.postDelayed(seritSus, ms); }
    TextView metin(float b, int renk) { TextView t = new TextView(this); t.setTextSize(b); t.setTextColor(renk); t.setSingleLine(true); t.setEllipsize(android.text.TextUtils.TruncateAt.END); return t; }
    void seritKur(String ad, int e) {
        baslik = metin(22, 0xffffffff); baslik.setText(ad); zaman = metin(16, 0xffd5d8dc); simge = metin(18, 0xffffc94d); simge.setPadding(0, 0, e / 2, 0);
        cubuk = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); cubuk.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffffc94d)); cubuk.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffffffff));
        LinearLayout alt = new LinearLayout(this); alt.setGravity(Gravity.CENTER_VERTICAL); alt.addView(simge); alt.addView(cubuk, new LinearLayout.LayoutParams(0, -2, 1)); zaman.setPadding(e / 2, 0, 0, 0); alt.addView(zaman);
        serit = new LinearLayout(this); serit.setOrientation(LinearLayout.VERTICAL); serit.setPadding(e * 3 / 2, e * 2, e * 3 / 2, e);
        serit.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xf0101216, 0xb0101216, 0x00101216}));
        serit.addView(baslik); serit.addView(alt, -1, -2); serit.setVisibility(View.GONE); kok.addView(serit, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        perde = metin(24, 0xffffffff); perde.setSingleLine(false); perde.setGravity(Gravity.CENTER); perde.setBackgroundColor(0xff101216); perde.setText(ad + "\n\nAçılıyor..."); kok.addView(perde, -1, -1);
    }
    void orta() { x = kok.getWidth() / 2f; y = kok.getHeight() / 2f; tikla(); }
    void tikla() {
        final long t = SystemClock.uptimeMillis(); dokun(MotionEvent.ACTION_DOWN, t);
        el.postDelayed(new Runnable() { public void run() { if (w != null) dokun(MotionEvent.ACTION_UP, t); } }, 60);
    }

    static class Isaret extends View {
        final Paint d = new Paint(Paint.ANTI_ALIAS_FLAG), c = new Paint(Paint.ANTI_ALIAS_FLAG); final Path p = new Path();
        Isaret(Context k) {
            super(k); float f = getResources().getDisplayMetrics().density;
            p.moveTo(f, f); p.lineTo(f, 25 * f); p.lineTo(7 * f, 19 * f); p.lineTo(11.5f * f, 28 * f); p.lineTo(16 * f, 26 * f); p.lineTo(11.5f * f, 17 * f); p.lineTo(20 * f, 17 * f); p.close();
            d.setColor(0xffffc94d); c.setStyle(Paint.Style.STROKE); c.setStrokeWidth(2 * f); c.setColor(0xff000000);
        }
        @Override protected void onDraw(Canvas k) { k.drawPath(p, d); k.drawPath(p, c); }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        String u = getIntent().getStringExtra("u"); if (!Site.uygun(u)) { finish(); return; }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        kok = new FrameLayout(this); kok.setBackgroundColor(0xff000000); w = new WebView(this); kok.addView(w, -1, -1);
        int e = Math.round(30 * getResources().getDisplayMetrics().density); ok = new Isaret(this); ok.setVisibility(View.GONE); kok.addView(ok, e, e); setContentView(kok);
        tv = getPackageManager().hasSystemFeature("android.software.leanback"); betik = Site.oku(this, "buyut.js");
        yazi = new TextView(this); yazi.setTextColor(0xffffffff); yazi.setTextSize(20); yazi.setBackgroundColor(0xcc101216); yazi.setPadding(e, e / 3, e, e / 3); yazi.setVisibility(View.GONE);
        FrameLayout.LayoutParams yer = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL); yer.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; yer.topMargin = e;
        sayfa = getIntent().getBooleanExtra("sayfa", false); String ad = getIntent().getStringExtra("ad"); seritKur(ad == null ? "" : ad, e); kok.addView(yazi, yer); if (sayfa) perdeAc.run(); else { w.getSettings().setLoadsImagesAutomatically(false); el.postDelayed(yok, 30000); }
        perde.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { if (bulunamadi) sayfayaDon(); } });
        WebSettings s = w.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setUseWideViewPort(true); s.setLoadWithOverviewMode(true);
        s.setMediaPlaybackRequiresUserGesture(false); s.setAllowFileAccess(false); s.setAllowContentAccess(false);
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);
        w.setWebViewClient(new WebViewClient() {
            public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail x) { yeniden(); return true; }   // out of memory: start again instead of closing the app
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return sayfa ? null : Site.gereksiz(r.getUrl()); }
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return r.isForMainFrame() && !Site.uygun(r.getUrl().toString()); }
            @Override public void onPageStarted(WebView v, String a, Bitmap b) { durum = 0; }
            @Override public void onPageFinished(WebView v, String a) { el.removeCallbacks(bak); el.post(bak); }
            @Override public boolean shouldOverrideUrlLoading(WebView v, String a) { return !Site.uygun(a); }
        });
        w.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View v, CustomViewCallback c) {
                if (tam != null) { c.onCustomViewHidden(); return; }
                tam = v; bitti = c; kok.addView(v, new FrameLayout.LayoutParams(-1, -1)); w.setVisibility(View.INVISIBLE); ok.bringToFront();
                if (!getPackageManager().hasSystemFeature("android.software.leanback")) setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
                ekran(true);
            }
            @Override public void onHideCustomView() { kucult(); }
            @Override public void onPermissionRequest(PermissionRequest r) {
                for (String t : r.getResources()) if (t.equals(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID)) { r.grant(new String[]{t}); return; }
                r.deny();
            }
        });
        w.loadUrl(u); w.requestFocus(); el.postDelayed(bak, 1500);
    }
    void ekran(boolean a) {
        getWindow().getDecorView().setSystemUiVisibility(a ? View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION : 0);
    }
    void kucult() {
        if (tam == null) return;
        kok.removeView(tam); tam = null; w.setVisibility(View.VISIBLE); if (durum == 0) setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED); ekran(durum != 0);
        WebChromeClient.CustomViewCallback c = bitti; bitti = null; if (c != null) c.onCustomViewHidden();
    }
    void goster() {
        if (x == 0 && y == 0) { x = kok.getWidth() / 2f; y = kok.getHeight() / 2f; }
        ok.setTranslationX(x); ok.setTranslationY(y); ok.setVisibility(View.VISIBLE); ok.bringToFront(); el.removeCallbacks(gizle); el.postDelayed(gizle, 4000);
    }
    void dokun(int tur, long bas) {
        View v = tam != null ? tam : w; MotionEvent m = MotionEvent.obtain(bas, SystemClock.uptimeMillis(), tur, x, y, 0);
        m.setSource(InputDevice.SOURCE_TOUCHSCREEN); v.dispatchTouchEvent(m); m.recycle();
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (kok == null) return super.dispatchKeyEvent(e);
        int k = e.getKeyCode(), dx = 0, dy = 0; boolean bas = e.getAction() == KeyEvent.ACTION_DOWN, isaret = ok.getVisibility() == View.VISIBLE;
        if (bulunamadi && (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_BUTTON_A)) { if (!bas) sayfayaDon(); return true; }
        if (k == KeyEvent.KEYCODE_MENU) {   // back to the plain page and again to the large picture
            if (bas && e.getRepeatCount() == 0) { sayfa = !sayfa; durum = 0; perdeAc.run(); seritSus.run(); w.getSettings().setLoadsImagesAutomatically(sayfa); if (sayfa) { ekran(false); w.reload(); } }
            return true;
        }
        if (durum != 0 && tam == null && !sayfa) {
            boolean ortaTus = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_BUTTON_A;
            if (k == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || k == KeyEvent.KEYCODE_MEDIA_PLAY || k == KeyEvent.KEYCODE_MEDIA_PAUSE || (ortaTus && !isaret)) { if (bas && e.getRepeatCount() == 0) komut(1, 0); return true; }
            int sar = k == KeyEvent.KEYCODE_MEDIA_REWIND || (k == KeyEvent.KEYCODE_DPAD_LEFT && !isaret) ? -1 : k == KeyEvent.KEYCODE_MEDIA_FAST_FORWARD || (k == KeyEvent.KEYCODE_DPAD_RIGHT && !isaret) ? 1 : 0;
            if (sar != 0 && durum == 'v') { if (bas && e.getRepeatCount() % 3 == 0) komut(2, sar * (e.getRepeatCount() > 8 ? 60 : 10)); return true; }
        }
        if (k == KeyEvent.KEYCODE_DPAD_LEFT) dx = -1; else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) dx = 1; else if (k == KeyEvent.KEYCODE_DPAD_UP) dy = -1; else if (k == KeyEvent.KEYCODE_DPAD_DOWN) dy = 1;
        else if (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_BUTTON_A) {
            if (bas && e.getRepeatCount() == 0) {
                goster(); tikla();
            }
            return true;
        } else return super.dispatchKeyEvent(e);
        if (bas) {
            float a = kok.getWidth() / 90f * (1 + Math.min(e.getRepeatCount(), 12) / 4f), en = kok.getWidth() - 2, boy = kok.getHeight() - 2;
            goster(); y += dy * a; x = Math.max(1, Math.min(en, x + dx * a));
            if (tam == null && ((y < 1 && w.canScrollVertically(-1)) || (y > boy && w.canScrollVertically(1)))) w.scrollBy(0, Math.round(dy * a * 3));
            y = Math.max(1, Math.min(boy, y)); goster();
        }
        return true;
    }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f && (durum != 0 || tam != null)) ekran(true); }
    @Override public void onBackPressed() { if (tam != null) kucult(); else super.onBackPressed(); }
    @Override protected void onPause() { if (w != null) w.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (w != null) w.onResume(); }
    @Override protected void onDestroy() { el.removeCallbacksAndMessages(null); if (w != null) { kucult(); kok.removeAllViews(); w.destroy(); w = null; } super.onDestroy(); }
}
