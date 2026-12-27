package at.dizi.rehber;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.File;

/** Plays one of the person's own files and remembers where it was left. */
public class Video extends Activity {
    VideoView v; LinearLayout serit; TextView simge, zaman, yazi; SeekBar cubuk; SharedPreferences yer; String p; int kalinan, hedef = -1; boolean hazir, surukle, durdu;
    final Handler el = new Handler();
    final Runnable sakla = new Runnable() { public void run() { serit.setVisibility(View.GONE); } };
    final Runnable sus = new Runnable() { public void run() { yazi.setVisibility(View.GONE); } };
    final Runnable say = new Runnable() { public void run() { yenile(); el.postDelayed(this, 500); } };
    final Runnable git = new Runnable() { public void run() { if (hedef >= 0) { v.seekTo(hedef); hedef = -1; } } };

    TextView metin(float b, int renk) { TextView t = new TextView(this); t.setTextSize(b); t.setTextColor(renk); t.setSingleLine(true); t.setEllipsize(android.text.TextUtils.TruncateAt.END); return t; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        p = getIntent().getStringExtra("p"); if (p == null || !new File(p).isFile()) { finish(); return; }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); yer = getSharedPreferences("yer", 0); kalinan = b != null ? b.getInt("k") : yer.getInt(p, 0);
        int e = Math.round(30 * getResources().getDisplayMetrics().density);
        FrameLayout kok = new FrameLayout(this); kok.setBackgroundColor(0xff000000);
        v = new VideoView(this); v.setFocusable(false); kok.addView(v, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        TextView ad = metin(22, 0xffffffff); String a = new File(p).getName(); int n = a.lastIndexOf('.'); ad.setText(n > 0 ? a.substring(0, n) : a);
        simge = metin(18, 0xffffc94d); simge.setPadding(0, 0, e / 3, 0); zaman = metin(16, 0xffd5d8dc);
        cubuk = new SeekBar(this); cubuk.setFocusable(false); cubuk.setProgressTintList(ColorStateList.valueOf(0xffffc94d)); cubuk.setThumbTintList(ColorStateList.valueOf(0xffffc94d));
        cubuk.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int i, boolean u) { if (u) { hedef = i; goster(4000); } }
            public void onStartTrackingTouch(SeekBar s) { surukle = true; }
            public void onStopTrackingTouch(SeekBar s) { surukle = false; git.run(); }
        });
        LinearLayout alt = new LinearLayout(this); alt.setGravity(Gravity.CENTER_VERTICAL); alt.addView(simge); alt.addView(cubuk, new LinearLayout.LayoutParams(0, -2, 1)); alt.addView(zaman);
        serit = new LinearLayout(this); serit.setOrientation(LinearLayout.VERTICAL); serit.setPadding(e * 3 / 2, e * 2, e * 3 / 2, e);
        serit.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xf0101216, 0xb0101216, 0x00101216})); serit.addView(ad); serit.addView(alt, -1, -2); kok.addView(serit, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        yazi = metin(20, 0xffffffff); yazi.setSingleLine(false); yazi.setBackgroundColor(0xcc101216); yazi.setPadding(e, e / 3, e, e / 3); yazi.setVisibility(View.GONE); FrameLayout.LayoutParams ust = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL); ust.topMargin = e; kok.addView(yazi, ust);
        kok.setOnClickListener(new View.OnClickListener() { public void onClick(View w) { if (serit.getVisibility() == View.VISIBLE) durdur(); else goster(4000); } });
        setContentView(kok);
        v.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { public void onPrepared(MediaPlayer m) {
            hazir = true; int son = v.getDuration(); cubuk.setMax(Math.max(1, son));
            if (kalinan > 15000 && kalinan < son - 30000) { v.seekTo(kalinan); soyle(sure(kalinan) + " noktasından devam ediyor"); }
            if (!durdu) v.start(); goster(4000);
        } });
        v.setOnErrorListener(new MediaPlayer.OnErrorListener() { public boolean onError(MediaPlayer m, int x, int y) { hazir = false; el.removeCallbacks(sus); yazi.setText("Bu video açılamadı. Cihaz bu biçimi desteklemiyor olabilir."); yazi.setVisibility(View.VISIBLE); return true; } });
        v.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { public void onCompletion(MediaPlayer m) { yer.edit().remove(p).apply(); hazir = false; finish(); } });
        v.setVideoPath(p); el.post(say);
    }
    static String sure(int ms) { int t = ms / 1000; return t >= 3600 ? String.format(java.util.Locale.ROOT, "%d:%02d:%02d", t / 3600, t / 60 % 60, t % 60) : String.format(java.util.Locale.ROOT, "%d:%02d", t / 60, t % 60); }
    void soyle(String s) { yazi.setText(s); yazi.setVisibility(View.VISIBLE); el.removeCallbacks(sus); el.postDelayed(sus, 3500); }
    void goster(int ms) { serit.setVisibility(View.VISIBLE); el.removeCallbacks(sakla); if (hazir && !durdu) el.postDelayed(sakla, ms); yenile(); }
    void yenile() {
        if (!hazir) return;
        int an = hedef >= 0 ? hedef : v.getCurrentPosition(); if (hedef < 0) kalinan = an; if (!surukle) cubuk.setProgress(an);
        simge.setText(durdu ? "❚❚" : "►"); zaman.setText(sure(an) + "  /  " + sure(v.getDuration()));
    }
    void durdur() { if (!hazir) return; durdu = !durdu; if (durdu) v.pause(); else v.start(); goster(4000); }
    void sar(int ms) { if (!hazir) return; int t = hedef >= 0 ? hedef : v.getCurrentPosition(); hedef = Math.max(0, Math.min(v.getDuration() - 2000, t + ms)); el.removeCallbacks(git); el.postDelayed(git, 350); goster(4000); }
    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode(); boolean bas = e.getAction() == KeyEvent.ACTION_DOWN; if (v == null) return super.dispatchKeyEvent(e);
        switch (k) {
            case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER: case KeyEvent.KEYCODE_BUTTON_A: case KeyEvent.KEYCODE_SPACE: case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: if (bas && e.getRepeatCount() == 0) durdur(); return true;
            case KeyEvent.KEYCODE_MEDIA_PLAY: if (bas && durdu) durdur(); return true;
            case KeyEvent.KEYCODE_MEDIA_PAUSE: if (bas && !durdu) durdur(); return true;
            case KeyEvent.KEYCODE_DPAD_LEFT: case KeyEvent.KEYCODE_MEDIA_REWIND: if (bas) sar(e.getRepeatCount() > 15 ? -60000 : -10000); return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT: case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD: if (bas) sar(e.getRepeatCount() > 15 ? 60000 : 10000); return true;
            case KeyEvent.KEYCODE_DPAD_UP: case KeyEvent.KEYCODE_DPAD_DOWN: if (bas) goster(4000); return true;
        }
        return super.dispatchKeyEvent(e);
    }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION); }
    @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); b.putInt("k", kalinan); }
    @Override protected void onPause() { super.onPause(); if (v != null && hazir) { yenile(); durdu = true; v.pause(); yer.edit().putInt(p, kalinan).apply(); } }
    @Override protected void onResume() { super.onResume(); if (v != null && hazir) goster(4000); }
    @Override protected void onDestroy() { el.removeCallbacksAndMessages(null); if (v != null) v.stopPlayback(); super.onDestroy(); }
}
