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

1. Kaynakları değiştirin.
2. `AndroidManifest.xml` içindeki `versionCode` sayısını artırın ve `versionName` değerini güncelleyin.
3. Pull request derlemesini kontrol edin ve `main` dalına birleştirin. GitHub Actions orijinal imza anahtarı varsa yeni APK'yı oluşturup imzasını, paket adını ve sürümünü doğrular.
4. Yayın başarılıysa **tv.apk ve surum.json aynı Git commit'inde** yenilenir. İndirme adresi değişmez. APK'nın SHA-256 değeri ve boyutu sürüm verisine eklenir.
5. Uygulama açılışta güncel sürümü kontrol eder. 2.2 ve sonrası “Güncelleme” menüsünden yeniden kontrol edilebilir. Android sistem yükleyicisinde kullanıcı onayı gereklidir; gerekiyorsa ECHO Dizi'ye uygulama yükleme izni verilir.

### Orijinal imza anahtarı

GitHub Settings → Secrets and variables → Actions → New repository secret: `ECHO_DIZI_ANAHTAR`. İçeriği ilk dağıtılan APK'yı imzalayan **orijinal** `anahtar.jks` dosyasının base64 metnidir. Anahtar dosyasını veya kodlanmış değerini depoya yüklemeyin veya paylaşmayın.

Orijinal APK sertifikasının SHA-256 parmak izi:

`30:d0:8d:bf:e9:a9:0b:cd:e1:bd:4e:aa:aa:19:51:20:b7:71:11:05:6a:aa:06:d8:f3:3e:dd:a1:21:95:df:1f`

Secret eklendikten sonra Actions → ECHO Dizi APK → Run workflow (main) seçilebilir. Anahtar yoksa veya farklıysa mevcut `tv.apk` ve `surum.json` değişmez. Geçici imzayla yapılan PR derlemesi yalnızca testtir.
