#!/usr/bin/env bash
# Install the debug APK, open the app, tap around a bit, and fail if it crashes.
set -u
mkdir -p smoke
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -c
adb shell am start -W -n com.kodequest.app/.MainActivity
sleep 15
adb exec-out screencap -p > smoke/01-launch.png
# Tap each bottom tab (screen is 1080x1920 on the default AVD; tabs sit near the bottom)
for x in 108 324 540 756 972; do
  adb shell input tap $x 1840; sleep 4
  adb exec-out screencap -p > smoke/tab-$x.png
done
adb logcat -d > smoke/logcat.txt
grep -E "FATAL EXCEPTION|AndroidRuntime|Process: com.kodequest" -A 40 smoke/logcat.txt > smoke/crash.txt || true
pid=$(adb shell pidof com.kodequest.app | tr -d '\r')
echo "pid=$pid"
if [ -s smoke/crash.txt ] || [ -z "$pid" ]; then
  echo "::error::App crashed or is not running"
  cat smoke/crash.txt
  exit 1
fi
echo "App is alive 🎉"
