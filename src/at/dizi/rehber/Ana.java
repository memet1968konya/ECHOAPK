package at.dizi.rehber;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Ana extends Activity {
    WebView w, okur; String ua, betik; final java.util.ArrayDeque<Object[]> sira = new java.util.ArrayDeque<Object[]>(); Object[] simdi; String okunan; long bitis; final android.os.Handler el = new android.os.Handler(); final ExecutorService is = Executors.newFixedThreadPool(4);
    final ConcurrentHashMap<Integer, String> gelen = new ConcurrentHashMap<Integer, String>();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        w = new WebView(this); w.setBackgroundColor(0xff101216); android.widget.FrameLayout kok = new android.widget.FrameLayout(this); okurKur(); kok.addView(okur, -1, -1); kok.addView(w, -1, -1); setContentView(kok);
        WebSettings s = w.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setTextZoom(100);
        ua = s.getUserAgentString();
        w.setWebViewClient(new WebViewClient() {
            public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail x) { recreate(); return true; }   // out of memory: start again instead of closing the app
            @Override public boolean shouldOverrideUrlLoading(WebView v, String u) { return true; }   // this page never leaves the app
        });
        w.setWebChromeClient(new WebChromeClient());
        w.addJavascriptInterface(new Kopru(), "Kopru");
        w.loadUrl("file:///android_asset/index.html"); w.requestFocus(); Guncelle.bak(this);
    }

    /** Lies behind the app and only reads lists that a channel's page loads bit by bit. */
    void okurKur() {
        okur = new WebView(this); okur.setFocusable(false); okur.setFocusableInTouchMode(false); okur.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        WebSettings s = okur.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setLoadsImagesAutomatically(false); s.setAllowFileAccess(false); s.setAllowContentAccess(false);
        okur.setWebViewClient(new WebViewClient() {
            public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail x) { recreate(); return true; }   // out of memory: start again instead of closing the app
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return Site.gereksiz(r.getUrl()); }
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return r.isForMainFrame() && !Site.uygun(r.getUrl().toString()); }
            @Override public boolean shouldOverrideUrlLoading(WebView v, String a) { return !Site.uygun(a); }
        });
        try { InputStream in = getAssets().open("topla.js"); ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] t = new byte[4096]; int n; while ((n = in.read(t)) > 0) o.write(t, 0, n); in.close(); betik = o.toString("UTF-8").trim(); } catch (IOException e) { betik = "(function(){return ''})"; }
    }
    void sonraki() {
        if (simdi != null || okur == null) return;
        simdi = sira.poll();
        if (simdi == null) { el.postDelayed(bosalt, 60000); return; }
        el.removeCallbacks(bosalt); bitis = SystemClock.uptimeMillis() + 60000;
        if (!simdi[1].equals(okunan)) { okunan = (String) simdi[1]; okur.loadUrl(okunan); el.postDelayed(adim, 2000); } else el.postDelayed(adim, 100);
    }
    final Runnable bosalt = new Runnable() { public void run() { if (simdi == null && okur != null) { okunan = null; okur.loadUrl("about:blank"); } } };
    final Runnable adim = new Runnable() { public void run() {
        if (simdi == null || okur == null) return;
        final Object[] is = simdi;
        if (SystemClock.uptimeMillis() > bitis) { okunan = null; tamam(is, null); return; }
        okur.evaluateJavascript(betik + "(" + is[0] + "," + is[2] + ")", new ValueCallback<String>() { public void onReceiveValue(String v) {
            if (simdi != is) return;
            if (v == null || v.equals("null")) { el.postDelayed(adim, 600); return; }
            String m = null; try { m = new org.json.JSONArray("[" + v + "]").getString(0); } catch (org.json.JSONException e) { }
            tamam(is, m);
        } });
    } };
    void tamam(Object[] is, String m) {
        simdi = null; if (m != null) gelen.put((Integer) is[0], m); js("geldi(" + is[0] + "," + (m != null) + ")"); sonraki();
    }

    void js(final String k) { runOnUiThread(new Runnable() { public void run() { if (w != null) w.evaluateJavascript(k, null); } }); }

    class Kopru {
        @JavascriptInterface public void getir(final int no, final String adres) {
            try { is.execute(new Runnable() { public void run() {
                String m = null; try { m = indir(adres); } catch (Exception e) { }
                if (m != null) gelen.put(no, m);
                js("geldi(" + no + "," + (m != null) + ")");
            } }); } catch (RejectedExecutionException e) { }
        }
        @JavascriptInterface public void topla(final int no, final String adres, final int sezon, final boolean once) {
            runOnUiThread(new Runnable() { public void run() {
                if (!Site.uygun(adres)) { js("geldi(" + no + ",false)"); return; }
                Object[] i = {no, adres, sezon}; if (once) sira.addFirst(i); else sira.add(i); sonraki();
            } });
        }
        @JavascriptInterface public String al(int no) { return gelen.remove(no); }
        @JavascriptInterface public void ac(final String adres, final String ad, final boolean sayfa) {
            if (Site.uygun(adres)) runOnUiThread(new Runnable() { public void run() { startActivity(new Intent(Ana.this, Oynat.class).putExtra("u", adres).putExtra("ad", ad).putExtra("sayfa", sayfa)); } });
        }
        @JavascriptInterface public void videolar(final int no, String bos) {
            runOnUiThread(new Runnable() { public void run() {
                if (android.os.Build.VERSION.SDK_INT < 23 || checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED) tara(no);
                else { izinNo = no; requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 1); }
            } });
        }
        @JavascriptInterface public void kucuk(final int no, final String yol) {
            try { is.execute(new Runnable() { public void run() { ver(no, Dosyalar.kucuk(yol)); } }); } catch (RejectedExecutionException e) { }
        }
        @JavascriptInterface public void oynat(final String yol) {
            if (Dosyalar.bilinen.contains(yol)) runOnUiThread(new Runnable() { public void run() { startActivity(new Intent(Ana.this, Video.class).putExtra("p", yol)); } });
        }
        @JavascriptInterface public void klavye() {
            runOnUiThread(new Runnable() { public void run() { w.requestFocus(); ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(w, 0); } });
        }
        @JavascriptInterface public void guncelle() { runOnUiThread(new Runnable() { public void run() { Guncelle.bak(Ana.this, true); } }); }
        @JavascriptInterface public void kapat() { runOnUiThread(new Runnable() { public void run() { finish(); } }); }
    }

    int izinNo;
    void ver(int no, String m) { if (m != null) gelen.put(no, m); js("geldi(" + no + "," + (m != null) + ")"); }
    void tara(final int no) { try { is.execute(new Runnable() { public void run() { ver(no, Dosyalar.tara(getApplicationContext())); } }); } catch (RejectedExecutionException e) { } }
    @Override public void onRequestPermissionsResult(int k, String[] a, int[] c) { if (c.length > 0 && c[0] == 0) tara(izinNo); else ver(izinNo, "izin"); }

    String indir(String adres) throws IOException {
        for (int i = 0; i < 6; i++) {
            if (!Site.uygun(adres)) return null;
            HttpURLConnection c = (HttpURLConnection) new URL(adres).openConnection();
            try {
                c.setInstanceFollowRedirects(false); c.setConnectTimeout(12000); c.setReadTimeout(20000);
                c.setRequestProperty("User-Agent", ua); c.setRequestProperty("Accept", "text/html"); c.setRequestProperty("Accept-Language", "tr,en;q=0.5");
                int k = c.getResponseCode();
                if (k >= 300 && k < 400) { String g = c.getHeaderField("Location"); if (g == null) return null; adres = new URL(new URL(adres), g).toString(); continue; }
                if (k != 200) return null;
                InputStream in = c.getInputStream(); ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] t = new byte[16384]; int n;
                while ((n = in.read(t)) > 0) { o.write(t, 0, n); if (o.size() > 6000000) return null; }
                return o.toString("UTF-8");
            } finally { c.disconnect(); }
        }
        return null;
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        String y = null;
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_LEFT: y = "sol"; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: y = "sag"; break;
            case KeyEvent.KEYCODE_DPAD_UP: y = "yukari"; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: y = "asagi"; break;
            case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER: case KeyEvent.KEYCODE_NUMPAD_ENTER: case KeyEvent.KEYCODE_BUTTON_A: y = "tamam"; break;
            case KeyEvent.KEYCODE_SEARCH: y = "ara"; break;
        }
        if (y == null) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN && (e.getRepeatCount() == 0 || !(y.equals("tamam") || y.equals("ara")))) js("tus('" + y + "')");
        return true;
    }
    @Override public void onBackPressed() { js("geri()"); }
    @Override protected void onResume() { super.onResume(); w.onResume(); okur.onResume(); js("window.dondu&&dondu()"); }
    @Override protected void onPause() { w.onPause(); okur.onPause(); super.onPause(); }
    // a channel's page needs the memory: while it is open this screen lets go of pictures and of the list page
    @Override protected void onStop() {
        super.onStop(); js("window.hafifle&&hafifle(true)"); el.removeCallbacks(adim);
        if (simdi != null) { sira.addFirst(simdi); simdi = null; } okunan = null; okur.loadUrl("about:blank");
    }
    @Override protected void onStart() { super.onStart(); if (w != null) { js("window.hafifle&&hafifle(false)"); el.postDelayed(new Runnable() { public void run() { if (!sira.isEmpty()) sonraki(); } }, 1500); } }
    @Override protected void onDestroy() { is.shutdownNow(); el.removeCallbacksAndMessages(null); ((android.view.ViewGroup) w.getParent()).removeAllViews(); okur.destroy(); okur = null; w.destroy(); w = null; super.onDestroy(); }
}
