package at.dizi.rehber;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.widget.Toast;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Arrays;
import org.json.JSONObject;

/** Version lookup, bounded download and verification before handing the APK to Android's installer. */
public class Guncelle extends ContentProvider {
    static final String KOK = "https://raw.githubusercontent.com/memet1968konya/ECHOAPK/main/";
    static final String MIME = "application/vnd.android.package-archive";
    static final String AUTHORITY = "at.dizi.rehber.guncelle";
    static final long MAX_APK = 60000000L;
    static boolean soruldu;
    static volatile boolean kontrol, indiriliyor;

    static HttpURLConnection baglan(String suffix) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(KOK + suffix).openConnection();
        c.setConnectTimeout(12000);
        c.setReadTimeout(30000);
        c.setUseCaches(false);
        c.setInstanceFollowRedirects(false);
        c.setRequestProperty("Cache-Control", "no-cache");
        if (c.getResponseCode() != 200) {
            c.disconnect();
            throw new IOException("HTTP");
        }
        return c;
    }

    static byte[] al(String suffix, int max) throws IOException {
        HttpURLConnection c = baglan(suffix);
        try {
            InputStream in = c.getInputStream();
            try {
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                byte[] b = new byte[8192];
                int n;
                while ((n = in.read(b)) != -1) {
                    if (o.size() + n > max) throw new IOException("too large");
                    o.write(b, 0, n);
                }
                return o.toByteArray();
            } finally { in.close(); }
        } finally { c.disconnect(); }
    }

    static class Surum {
        final int kod;
        final String ad, hash;
        final long boyut;
        Surum(JSONObject j) throws Exception {
            kod = j.getInt("kod");
            ad = j.getString("ad");
            hash = j.optString("sha256", "").toLowerCase(java.util.Locale.US);
            boyut = j.optLong("boyut", -1);
            if (kod <= 0 || ad.length() == 0 || ad.length() > 80) throw new IOException("version");
        }
        boolean dogrulanabilir() {
            return hash.matches("[0-9a-f]{64}") && boyut > 0 && boyut <= MAX_APK;
        }
    }

    static void bak(final Activity a) { bak(a, false); }

    static void bak(final Activity a, final boolean elle) {
        if (kontrol || indiriliyor) {
            if (elle) soyle(a, "Güncelleme işlemi devam ediyor.");
            return;
        }
        if (!elle && soruldu) return;
        soruldu = true;
        kontrol = true;
        if (elle) soyle(a, "Güncelleme kontrol ediliyor...");
        new Thread() { public void run() {
            try {
                final Surum yeni = new Surum(new JSONObject(new String(
                    al("surum.json?t=" + System.currentTimeMillis(), 8192), "UTF-8")));
                PackageInfo mevcut = a.getPackageManager().getPackageInfo(a.getPackageName(), 0);
                if (yeni.kod <= mevcut.versionCode) {
                    if (elle) soyle(a, "Uygulama güncel: " + mevcut.versionName);
                    return;
                }
                if (!yeni.dogrulanabilir()) {
                    if (elle) soyle(a, "Yeni sürüm henüz doğrulanabilir değil. Daha sonra deneyin.");
                    return;
                }
                a.runOnUiThread(new Runnable() { public void run() {
                    if (a.isFinishing()) return;
                    new AlertDialog.Builder(a, android.R.style.Theme_Material_Dialog_Alert)
                        .setTitle("Yeni sürüm: " + yeni.ad)
                        .setMessage("ECHO Dizi güncellensin mi? Mevcut uygulamanın üstüne kurulur, favorileriniz korunur.")
                        .setPositiveButton("Güncelle", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int i) { indir(a, yeni); }
                        }).setNegativeButton("Sonra", null).show();
                }});
            } catch (Exception e) {
                if (elle) soyle(a, "Güncelleme kontrol edilemedi. İnternet bağlantısını kontrol edin.");
            } finally { kontrol = false; }
        }}.start();
    }

    static File dosya(Context c) { return new File(c.getCacheDir(), "yeni.apk"); }

    static String hex(byte[] b) {
        StringBuilder h = new StringBuilder(b.length * 2);
        for (byte x : b) {
            int v = x & 255;
            h.append("0123456789abcdef".charAt(v >>> 4));
            h.append("0123456789abcdef".charAt(v & 15));
        }
        return h.toString();
    }

    static boolean ayniImza(Signature[] a, Signature[] b) throws Exception {
        if (a == null || b == null || a.length == 0 || a.length != b.length) return false;
        String[] x = new String[a.length], y = new String[b.length];
        for (int i = 0; i < a.length; i++) {
            x[i] = hex(MessageDigest.getInstance("SHA-256").digest(a[i].toByteArray()));
            y[i] = hex(MessageDigest.getInstance("SHA-256").digest(b[i].toByteArray()));
        }
        Arrays.sort(x); Arrays.sort(y);
        return Arrays.equals(x, y);
    }

    static void kontrolEt(Activity a, File f, Surum yeni) throws Exception {
        if (!yeni.dogrulanabilir() || f.length() != yeni.boyut) throw new IOException("size");
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        FileInputStream in = new FileInputStream(f);
        try {
            byte[] b = new byte[32768]; int n;
            while ((n = in.read(b)) != -1) md.update(b, 0, n);
        } finally { in.close(); }
        if (!hex(md.digest()).equals(yeni.hash)) throw new IOException("sha256");
        PackageManager pm = a.getPackageManager();
        PackageInfo mevcut = pm.getPackageInfo(a.getPackageName(), PackageManager.GET_SIGNATURES);
        PackageInfo aday = pm.getPackageArchiveInfo(f.getAbsolutePath(), PackageManager.GET_SIGNATURES);
        if (aday == null || !a.getPackageName().equals(aday.packageName) ||
            aday.versionCode != yeni.kod || aday.versionCode <= mevcut.versionCode ||
            !ayniImza(mevcut.signatures, aday.signatures)) {
            throw new IOException("package, version or signer");
        }
    }

    static void indir(final Activity a, final Surum yeni) {
        if (indiriliyor || !yeni.dogrulanabilir()) return;
        indiriliyor = true;
        soyle(a, "Güncelleme indiriliyor...");
        new Thread() { public void run() {
            File tmp = new File(a.getCacheDir(), "yeni-indirilen.apk");
            File hedef = dosya(a);
            try {
                boolean hazir = false;
                if (hedef.isFile()) {
                    try { kontrolEt(a, hedef, yeni); hazir = true; }
                    catch (Exception e) { hedef.delete(); }
                }
                if (!hazir) {
                    if (tmp.exists() && !tmp.delete()) throw new IOException("temporary file");
                    HttpURLConnection c = baglan("tv.apk?v=" + yeni.kod + "&h=" + yeni.hash);
                    try {
                        InputStream in = c.getInputStream();
                        try {
                            FileOutputStream out = new FileOutputStream(tmp);
                            try {
                                long toplam = 0;
                                byte[] b = new byte[32768]; int n;
                                while ((n = in.read(b)) != -1) {
                                    toplam += n;
                                    if (toplam > yeni.boyut || toplam > MAX_APK) throw new IOException("too large");
                                    out.write(b,0,n);
                                }
                                out.getFD().sync();
                            } finally { out.close(); }
                        } finally { in.close(); }
                    } finally { c.disconnect(); }
                    kontrolEt(a, tmp, yeni);
                    if (!tmp.renameTo(hedef)) throw new IOException("cache rename");
                }
                final Uri u;
                if (Build.VERSION.SDK_INT < 24 && a.getExternalCacheDir() != null) {
                    File d = new File(a.getExternalCacheDir(), "yeni.apk");
                    FileInputStream in = new FileInputStream(hedef);
                    try {
                        FileOutputStream out = new FileOutputStream(d);
                        try {
                            byte[] b = new byte[32768]; int n;
                            while ((n = in.read(b)) != -1) out.write(b,0,n);
                        } finally { out.close(); }
                    } finally { in.close(); }
                    kontrolEt(a, d, yeni);
                    u = Uri.fromFile(d);
                } else {
                    u = Uri.parse("content://" + AUTHORITY + "/yeni.apk");
                }
                a.runOnUiThread(new Runnable() { public void run() {
                    if (a.isFinishing()) return;
                    try {
                        // This project compiles against API 23; call the API 26 permission method reflectively.
                        if (Build.VERSION.SDK_INT >= 26) {
                            boolean izin = true;
                            try {
                                izin = Boolean.TRUE.equals(PackageManager.class.getMethod("canRequestPackageInstalls")
                                    .invoke(a.getPackageManager()));
                            } catch (Exception e) { }
                            if (!izin) {
                                soyle(a, "ECHO Dizi için uygulama yükleme iznini açın, sonra Güncelleme'ye tekrar basın.");
                                a.startActivity(new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES",
                                    Uri.parse("package:" + a.getPackageName())));
                                return;
                            }
                        }
                        a.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(u, MIME)
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                    } catch (Exception e) {
                        soyle(a, "Android yükleyicisi açılamadı. Uygulama yükleme iznini kontrol edin.");
                    }
                }});
            } catch (Exception e) {
                soyle(a, "Güncelleme doğrulanamadı veya indirilemedi. Mevcut sürüm korunuyor.");
            } finally {
                tmp.delete();
                indiriliyor = false;
            }
        }}.start();
    }

    static void soyle(final Activity a, final String s) {
        a.runOnUiThread(new Runnable() { public void run() {
            if (!a.isFinishing()) Toast.makeText(a, s, Toast.LENGTH_LONG).show();
        }});
    }

    private boolean izinli(Uri u) {
        return u != null && "content".equals(u.getScheme()) && AUTHORITY.equals(u.getAuthority())
            && "/yeni.apk".equals(u.getPath());
    }
    @Override public boolean onCreate() { return true; }
    @Override public ParcelFileDescriptor openFile(Uri u, String m) throws FileNotFoundException {
        if (!izinli(u) || !"r".equals(m)) throw new FileNotFoundException("Invalid update path");
        return ParcelFileDescriptor.open(dosya(getContext()), ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public String getType(Uri u) { return izinli(u) ? MIME : null; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
        if (!izinli(u)) return null;
        String[] cols = p == null ? new String[]{"_display_name","_size"} : p;
        MatrixCursor c = new MatrixCursor(cols);
        Object[] vals = new Object[cols.length];
        for (int i=0;i<cols.length;i++) {
            if ("_display_name".equals(cols[i])) vals[i] = "yeni.apk";
            else if ("_size".equals(cols[i])) vals[i] = dosya(getContext()).length();
        }
        c.addRow(vals);
        return c;
    }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
