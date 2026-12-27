package at.dizi.rehber;
import android.content.Context;
import android.database.Cursor;
import android.graphics.*;
import android.media.MediaMetadataRetriever;
import android.provider.MediaStore;
import android.util.Base64;
import org.json.*;
import java.io.*;
import java.util.*;

/** Finds the person's own videos on the device and on USB drives. */
final class Dosyalar {
    static final Set<String> bilinen = Collections.synchronizedSet(new HashSet<String>());
    static final String[] UZANTI = {".mp4", ".mkv", ".webm", ".avi", ".mov", ".m4v", ".3gp", ".ts", ".mpg", ".mpeg", ".wmv", ".flv"};

    static String tara(Context c) {
        TreeMap<String, long[]> hepsi = new TreeMap<String, long[]>(String.CASE_INSENSITIVE_ORDER);
        Cursor k = null;
        try {
            k = c.getContentResolver().query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, new String[]{MediaStore.Video.Media.DATA, MediaStore.Video.Media.DURATION}, null, null, null);
            while (k != null && k.moveToNext()) { String p = k.getString(0); if (p != null && new File(p).isFile()) hepsi.put(p, new long[]{k.getLong(1)}); }
        } catch (RuntimeException e) { } finally { if (k != null) k.close(); }
        // a USB drive is not always in the media index, so its folders are read as well
        Set<File> kok = new LinkedHashSet<File>();
        for (File f : c.getExternalFilesDirs(null)) if (f != null) { String p = f.getPath(); int i = p.indexOf("/Android/"); if (i > 0) kok.add(new File(p.substring(0, i))); }
        File[] s = new File("/storage").listFiles();
        if (s != null) for (File f : s) if (!f.getName().equals("self") && !f.getName().equals("emulated")) kok.add(f);
        int[] kalan = {20000};
        for (File f : kok) gez(f, 0, hepsi, kalan);
        JSONArray l = new JSONArray(); bilinen.clear();
        for (Map.Entry<String, long[]> e : hepsi.entrySet()) try {
            File f = new File(e.getKey()); String a = f.getName(), ust = f.getParentFile().getName(); int i = a.lastIndexOf('.');
            if (kok.contains(f.getParentFile())) ust = ust.equals("0") ? "Cihaz" : "USB";
            bilinen.add(e.getKey()); l.put(new JSONObject().put("p", e.getKey()).put("a", i > 0 ? a.substring(0, i) : a).put("k", ust).put("d", e.getValue()[0]));
        } catch (JSONException x) { }
        return l.toString();
    }
    private static void gez(File d, int derin, Map<String, long[]> hepsi, int[] kalan) {
        File[] l = d.listFiles(); if (l == null) return;
        for (File f : l) {
            if (kalan[0]-- <= 0) return;
            String a = f.getName().toLowerCase(Locale.ROOT); if (a.startsWith(".")) continue;
            if (f.isDirectory()) { if (derin < 6 && !(derin == 0 && a.equals("android"))) gez(f, derin + 1, hepsi, kalan); continue; }
            for (String u : UZANTI) if (a.endsWith(u)) { if (!hepsi.containsKey(f.getPath())) hepsi.put(f.getPath(), new long[]{0}); break; }
        }
    }
    static String kucuk(String p) {
        if (!bilinen.contains(p)) return null;
        MediaMetadataRetriever m = new MediaMetadataRetriever();
        try {
            m.setDataSource(p); String s = m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION); long ms = s == null ? 0 : Long.parseLong(s);
            Bitmap b = m.getFrameAtTime(Math.min(ms / 5, 60000) * 1000); if (b == null) return null;
            int g = 400, y = Math.max(1, b.getHeight() * g / b.getWidth()); Bitmap k = Bitmap.createScaledBitmap(b, g, y, true);
            ByteArrayOutputStream o = new ByteArrayOutputStream(); k.compress(Bitmap.CompressFormat.JPEG, 78, o);
            return "data:image/jpeg;base64," + Base64.encodeToString(o.toByteArray(), Base64.NO_WRAP);
        } catch (RuntimeException e) { return null; } finally { try { m.release(); } catch (Exception e) { } }
    }
}
