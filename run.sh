set -eu
python3 server.py >server.log 2>&1 &
adb shell input keyevent 82
adb shell wm dismiss-keyguard
sleep 16
adb shell input keyevent 4
adb install demo.apk
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
adb shell pm grant at.echo.player android.permission.POST_NOTIFICATIONS || true
adb shell am start -n at.echo.player/.Player
sleep 24
adb shell wm dismiss-keyguard
if adb shell dumpsys window | grep -i "mCurrentFocus.*isn.t responding"; then adb shell input keyevent 4; sleep 4; fi
mkdir -p captures
snap(){
 adb exec-out screencap -p > /tmp/shot.png
 convert /tmp/shot.png -resize 960x540 "captures/$1.jpg"
 adb shell uiautomator dump /sdcard/echo.xml >/dev/null || true
 adb shell cat /sdcard/echo.xml > "captures/$1.xml" || true
}
snap home
read w h < <(identify -format '%w %h\n' /tmp/shot.png)
adb shell input tap $((w*58/100)) $((h*12/100))
sleep 2
snap vpn
adb shell input keyevent 4
sleep 1
adb shell input tap $((w*12/100)) $((h*42/100))
sleep 9
snap live
adb shell input tap $((w*13/100)) $((h*44/100))
sleep 3
adb shell input tap $((w*43/100)) $((h*44/100))
sleep 5
snap channel
adb shell input tap $((w*80/100)) $((h*33/100))
sleep 2
snap full
touch reject
adb shell am force-stop at.echo.player
adb shell am start -n at.echo.player/.Player
sleep 4
adb shell input swipe 500 730 500 120 400
sleep 1
snap denied
