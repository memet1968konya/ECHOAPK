package at.dizi.rehber;
import android.net.Uri;
final class Site {
    static String oku(android.content.Context c, String ad) {
        try { java.io.InputStream in = c.getAssets().open(ad); java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream(); byte[] t = new byte[4096]; int n; while ((n = in.read(t)) > 0) o.write(t, 0, n); in.close(); return o.toString("UTF-8").trim(); }
        catch (java.io.IOException e) { return "(function(){return ''})"; }
    }
    static final String[] HOST = {"atv.com.tr", "showtv.com.tr", "nowtv.com.tr", "kanald.com.tr"};
    /** Only the channels' own sites, only encrypted. */
    static boolean uygun(String u) {
        if (u == null) return false;
        Uri a = Uri.parse(u); String h = a.getHost();
        if (h == null || !"https".equalsIgnoreCase(a.getScheme())) return false;
        h = h.toLowerCase(java.util.Locale.ROOT);
        for (String s : HOST) if (h.equals(s) || h.endsWith("." + s)) return true;
        return false;
    }
}
