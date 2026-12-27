# ECHO Dizi

Android TV ve telefon için dizi rehberi. atv, Show TV, NOW ve Kanal D'nin dizi ve programlarını kanalların kendi sayfalarından açar, USB'deki ve cihazdaki videoları oynatır.

**TV'ye indirme:** `github.com/memet1968konya/ECHOAPK/raw/main/tv.apk`

| Dosya | Ne işe yarar |
|---|---|
| `assets/stil.css` | Renkler, boyutlar, düzen |
| `assets/app.js` | Ekranlar, arama, favoriler, kumanda |
| `assets/site.js` | Kanal sayfalarının okunması |
| `assets/topla.js` | Show TV sezonlarının toplanması |
| `assets/buyut.js` | Kanal oynatıcısının tam ekran yapılması |
| `assets/logo.svg`, `ikon.py` | Logo, ikon ve TV afişi |
| `src/at/dizi/rehber/` | Android kodu: `Ana` (ana ekran), `Oynat` (kanal sayfası), `Video` (kendi videolar) |

## Yeni sürüm

1. Dosyayı değiştirin.
2. `AndroidManifest.xml` içinde `versionCode` sayısını bir artırın, `versionName` değerini değiştirin.
3. `main` dalına gönderin. GitHub APK'yı derler ve `tv.apk` dosyasını yeniler. İndirme adresi aynı kalır. Kurulu uygulamalar açılışta `surum.json` dosyasına bakar ve yeni sürümü sorar.

`tv.apk` dosyasının yenilenmesi için imza anahtarı gerekir: Settings → Secrets and variables → Actions → `ECHO_DIZI_ANAHTAR` (anahtar dosyasının base64 metni). Anahtar dosyasını depoya koymayın, depo herkese açık.
