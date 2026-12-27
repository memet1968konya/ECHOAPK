package at.dizi.rehber;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.widget.Toast;
import java.io.*;
import java.net.*;

/** Asks once per start whether a newer version lies in the repository, and installs it if the person wants it. */
public class Guncelle extends ContentProvider {
    static final String KOK = "https://raw.githubusercontent.com/memet1968konya/ECHOAPK/main/";
    static boolean soruldu;

    static byte[] al(String u, int en) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection(); c.setConnectTimeout(12000); c.setReadTimeout(30000); c.setUseCaches(false);
        try {
            if (c.getResponseCode() != 200) throw new IOException("" + c.getResponseCode());
            InputStream in = c.getInputStream(); ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] t = new byte[16384]; int n;
            while ((n = in.read(t)) > 0) { o.write(t, 0, n); if (o.size() > en) throw new IOException("buyuk"); }
            return o.toByteArray();
        } finally { c.disconnect(); }
    }
    static void bak(final Activity a) {
        if (soruldu) return; soruldu = true;
        new Thread() { public void run() { try {
            org.json.JSONObject j = new org.json.JSONObject(new String(al(KOK + "surum.json", 5000), "UTF-8")); final String ad = j.getString("ad");
            if (j.getInt("kod") <= a.getPackageManager().getPackageInfo(a.getPackageName(), 0).versionCode) return;
            a.runOnUiThread(new Runnable() { public void run() {
                if (a.isFinishing()) return;
                new AlertDialog.Builder(a, android.R.style.Theme_Material_Dialog_Alert).setTitle("Yeni sürüm: " + ad).setMessage("ECHO Dizi güncellensin mi? İzledikleriniz ve favorileriniz kalır.")
                    .setPositiveButton("Güncelle", new DialogInterface.OnClickListener() { public void onClick(DialogInterface d, int i) { indir(a); } }).setNegativeButton("Sonra", null).show();
            } });
        } catch (Exception e) { } } }.start();
    }
    static File dosya(Context c) { return new File(c.getCacheDir(), "yeni.apk"); }
    static void indir(final Activity a) {
        soyle(a, "Güncelleme indiriliyor...");
        new Thread() { public void run() { try {
            byte[] b = al(KOK + "tv.apk", 60000000); FileOutputStream o = new FileOutputStream(dosya(a)); o.write(b); o.close();
            Uri u = Uri.parse("content://at.dizi.rehber.guncelle/yeni.apk");
            if (Build.VERSION.SDK_INT < 24) { File d = new File(a.getExternalCacheDir(), "yeni.apk"); o = new FileOutputStream(d); o.write(b); o.close(); u = Uri.fromFile(d); }
            a.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(u, "application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) { soyle(a, "Güncelleme indirilemedi. Daha sonra yeniden deneyin."); } } }.start();
    }
    static void soyle(final Activity a, final String s) { a.runOnUiThread(new Runnable() { public void run() { Toast.makeText(a, s, Toast.LENGTH_LONG).show(); } }); }

    // hands the downloaded file, and nothing else, to the system installer
    @Override public boolean onCreate() { return true; }
    @Override public ParcelFileDescriptor openFile(Uri u, String m) throws FileNotFoundException { return ParcelFileDescriptor.open(dosya(getContext()), ParcelFileDescriptor.MODE_READ_ONLY); }
    @Override public String getType(Uri u) { return "application/vnd.android.package-archive"; }
    @Override public android.database.Cursor query(Uri u, String[] p, String s, String[] a, String o) {
        android.database.MatrixCursor c = new android.database.MatrixCursor(new String[]{"_display_name", "_size"}); c.addRow(new Object[]{"yeni.apk", dosya(getContext()).length()}); return c;
    }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
