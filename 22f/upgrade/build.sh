set -eu
mkdir -p build dex
J="${ANDROID_JAR:?Set ANDROID_JAR to Android 35 android.jar}"
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -classpath "$J" -d build Pair.java
sdk/d8 --min-api 21 --lib "$J" --output dex build/at/echo/player/*.class
java -jar apktool.jar b unpack -o unsigned.apk
