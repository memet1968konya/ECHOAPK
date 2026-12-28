set -eu
python3 server.py >server.log 2>&1 &
adb install demo.apk
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
adb shell pm grant at.echo.player android.permission.POST_NOTIFICATIONS || true
adb shell am start -n at.echo.player/.Player
sleep 9
mkdir -p captures
snap(){
 adb exec-out screencap -p > /tmp/shot.png
 convert /tmp/shot.png -resize 960x540 "captures/$1.jpg"
 adb shell uiautomator dump /sdcard/echo.xml >/dev/null || true
 adb shell cat /sdcard/echo.xml > "captures/$1.xml" || true
}
snap home
read w h < <(identify -format '%w %h\n' /tmp/shot.png)
adb shell input tap $((w*12/100)) $((h*42/100))
sleep 10
snap live
adb shell input tap $((w*13/100)) $((h*54/100))
sleep 5
snap channel
adb shell input tap $((w*70/100)) $((h*55/100))
sleep 2
snap full
adb shell input keyevent 4
sleep 1
adb shell input keyevent 4
sleep 1
adb shell input tap $((w*30/100)) $((h*43/100))
sleep 4
snap video
