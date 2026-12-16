#!/usr/bin/env bash
# Installs the APK on an emulator, walks through the main screens and prints any crash.
PKG=com.modern.launcher.glass
ACT=$PKG/com.modern.launcher.MainActivity

shot() {
  adb exec-out screencap -p > "/tmp/$1.png"
  python3 -c "import sys; from PIL import Image; im=Image.open(sys.argv[1]).convert('RGB'); im.thumbnail((360, 900)); im.save(sys.argv[2], quality=60)" "/tmp/$1.png" "/tmp/$1.jpg"
  echo "@@IMG $1@@"; base64 -w 200 "/tmp/$1.jpg"; echo "@@END@@"
}
alive() { if adb shell pidof $PKG >/dev/null; then echo "RESULT $1: ALIVE"; else echo "RESULT $1: DEAD"; fi; }
tap_desc() {
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null
  adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null
  xy=$(python3 -I - "$1" <<'PY'
import re, sys, xml.etree.ElementTree as ET
for n in ET.parse('/tmp/ui.xml').iter('node'):
    if sys.argv[1] in (n.get('content-desc'), n.get('text')):
        a, b, c, d = map(int, re.findall(r'\d+', n.get('bounds')))
        print((a + c) // 2, (b + d) // 2)
        break
PY
)
  if [ -n "$xy" ]; then adb shell input tap $xy; else echo "NOT FOUND: $1"; fi
  sleep 3
}

adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -c
adb shell am start -W -n $ACT
sleep 12; alive start; shot 1-home
for i in 1 2 3 4 5 6; do
  adb shell am force-stop $PKG; adb shell am start -W -n $ACT >/dev/null; sleep 5; alive "restart-$i"
done

adb shell cmd package set-home-activity $ACT
adb shell input keyevent KEYCODE_HOME
sleep 5; alive as-home

adb shell input swipe 540 1700 540 500 200; sleep 4; alive drawer; shot 2-drawer
adb shell input swipe 200 1200 900 1200 300; sleep 2; alive page
adb shell input keyevent KEYCODE_BACK; sleep 2

tap_desc "الإعدادات"; alive settings; shot 3-settings
adb shell input swipe 540 1900 540 400 300; sleep 2; alive settings-scroll
adb shell input keyevent KEYCODE_BACK; sleep 2

tap_desc "ترتيب وبعثرة"; tap_desc "قلب"; alive arrange; shot 4-heart
tap_desc "تم ✓"; alive done

# A higher density gives several drawer pages, to see the page effect halfway.
adb shell wm density 600; sleep 4
adb shell am force-stop $PKG; adb shell am start -W -n $ACT >/dev/null; sleep 8
adb shell input swipe 540 1700 540 500 200; sleep 4; shot 5-pages
adb shell input swipe 200 1200 900 1200 8000 & sleep 4; shot 6-flip; wait
sleep 2; alive pages
adb shell wm density reset

echo "===== CRASH LOG ====="
adb logcat -d -b crash | tail -120
adb logcat -d | grep -E "ANR in|Force finishing|has died" | grep -i launcher | tail -20
echo "===== END CRASH LOG ====="
if adb logcat -d -b crash | grep -q "$PKG"; then echo "RESULT final: CRASHED"; exit 1; fi
echo "RESULT final: NO CRASH"
