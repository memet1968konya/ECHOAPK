# Builds out/DiziRehberim.apk. Needs: aapt apksigner zipalign dalvik-exchange libandroid-23-java openjdk-17-jdk-headless python3-pil
set -e; cd "$(dirname "$0")"; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS; J=/usr/lib/android-sdk/platforms/android-23/android.jar; rm -rf out; mkdir -p out/c out/g; python3 ikon.py
aapt package -f -m -J out/g -M AndroidManifest.xml -S res -A assets -I $J -F out/a.apk
/usr/lib/jvm/java-17-openjdk-amd64/bin/javac -nowarn -source 7 -target 7 -encoding UTF-8 -bootclasspath $J -d out/c stub/android/webkit/*.java src/at/dizi/rehber/*.java out/g/at/dizi/rehber/R.java
rm -rf out/c/android; dalvik-exchange --dex --output=out/classes.dex out/c; (cd out && aapt add a.apk classes.dex >/dev/null)
[ -f anahtar.jks ] || keytool -genkeypair -keystore anahtar.jks -storepass dizirehber -keypass dizirehber -alias d -keyalg RSA -keysize 2048 -validity 10000 -dname CN=DiziRehberim 2>/dev/null
zipalign -f 4 out/a.apk out/b.apk; apksigner sign --ks anahtar.jks --ks-pass pass:dizirehber --min-sdk-version 21 --out out/DiziRehberim.apk out/b.apk; apksigner verify -v out/DiziRehberim.apk | head -4; aapt dump badging out/DiziRehberim.apk | head -12; ls -la out/DiziRehberim.apk
