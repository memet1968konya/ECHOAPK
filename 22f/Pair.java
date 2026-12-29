package at.echo.player;
import android.app.*;
import android.widget.*;
import android.content.*;
import android.view.*;
import android.text.*;
import java.net.*;
import java.io.*;
import java.util.Locale;
import org.json.JSONObject;
import javax.net.ssl.HttpsURLConnection;
public final class Pair {
 static String clean(String s) {
   return s.trim().replace(" ","").toUpperCase(Locale.ROOT);
 }
 static boolean valid(String s){return s.matches("[1-9][0-9]{0,9}-[0-9A-F]{20}");}
 static String[] fetch(String token) throws Exception {
   HttpsURLConnection c=(HttpsURLConnection)new URL("https://163.172.82.63:8443/echo-pair").openConnection();
   try {
     c.setConnectTimeout(8000); c.setReadTimeout(10000); c.setUseCaches(false);
     c.setInstanceFollowRedirects(false); c.setDoOutput(true); c.setRequestMethod("POST");
     c.setRequestProperty("Content-Type","application/x-www-form-urlencoded");
     byte[] b=("code="+token).getBytes("US-ASCII");
     c.setFixedLengthStreamingMode(b.length);
     try(OutputStream o=c.getOutputStream()){o.write(b);}
     int status=c.getResponseCode();
     if(status==403)return null;
     if(status!=200)throw new IOException();
     ByteArrayOutputStream data=new ByteArrayOutputStream();
     try(InputStream in=c.getInputStream()){
       byte[] buf=new byte[512]; int n;
       while((n=in.read(buf))!=-1){if(data.size()+n>4096)throw new IOException();data.write(buf,0,n);}
     }
     JSONObject j=new JSONObject(data.toString("UTF-8"));
     String u=j.getString("username"),p=j.getString("password");
     if(u.trim().isEmpty()||p.isEmpty()||!token.startsWith(j.getString("id")+"-"))throw new IOException();
     return new String[]{u,p};
   } finally {c.disconnect();}
 }
 public static void attach(Activity a,EditText server,EditText user,EditText pass,Button login){
   LinearLayout box=(LinearLayout)login.getParent();
   Button open=new Button(a);
   open.setText("Panel koduyla giriş");open.setAllCaps(false);
   open.setTextColor(0xffffffff);open.setBackgroundColor(0xff06675f);
   box.addView(open,box.indexOfChild(server)<0?box.indexOfChild(login):box.indexOfChild(server),
               new LinearLayout.LayoutParams(-1,-2));
   open.setOnClickListener(v->{
     EditText field=new EditText(a); field.setSingleLine(true);field.setHint("ID-KOD");
     field.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
     field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(48)});
     AlertDialog dialog=new AlertDialog.Builder(a).setTitle("ECHO PANEL")
       .setMessage("Kullanıcı ekranındaki kalıcı kodun tamamını girin.")
       .setView(field).setPositiveButton("Bağlan",null).setNegativeButton("İptal",null).create();
     dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
     dialog.show();
     Button go=dialog.getButton(DialogInterface.BUTTON_POSITIVE);
     go.setOnClickListener(w->{
       String token=clean(field.getText().toString());
       if(!valid(token)){field.setError("ID ve 20 karakterli kodu birlikte girin.");return;}
       go.setEnabled(false); field.setEnabled(false);go.setText("Bekleyin…");
       new Thread(()->{
         String[] result=null;String err="Kod geçersiz veya hesap kapalı.";
         try{result=fetch(token);}catch(Exception e){err="Panelin güvenli bağlantısı kurulamadı. HTTPS ve 8443 portunu kontrol edin.";}
         final String[] r=result;final String message=err;
         a.runOnUiThread(()->{
           if(a.isFinishing()||a.isDestroyed()||!dialog.isShowing()||!login.isAttachedToWindow())return;
           if(r==null){go.setEnabled(true);go.setText("Bağlan");field.setEnabled(true);field.setError(message);field.requestFocus();return;}
           dialog.dismiss();server.setText("05");user.setText(r[0]);pass.setText(r[1]);login.performClick();
         });
       }).start();
     });
   });
 }
}
