#!/usr/bin/env bash
# Install the debug APK, open every screen (both languages), dump what's on screen, and fail on any crash.
set -u
PKG=com.kodequest.app
mkdir -p smoke
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -c

crashed() { adb logcat -d | grep -q "FATAL EXCEPTION"; }

screen_text() {
  # Print the visible text of the current screen (first 25 strings) so the CI log shows what rendered.
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  adb shell cat /sdcard/ui.xml 2>/dev/null | grep -o 'text="[^"]\+"' | sed 's/text="//; s/"$//' | head -25 | tr '\n' '|'
  echo
}

open_route() {
  local lang=$1 route=$2 name=${2//\//_}
  adb shell am force-stop $PKG
  adb shell am start -W -n $PKG/.MainActivity --es lang "$lang" --es route "$route" >/dev/null
  sleep 6
  adb exec-out screencap -p > "smoke/$lang-$name.png"
  echo "[$lang] $route :: $(screen_text)"
  if crashed; then
    echo "::error::Crash on [$lang] $route"
    adb logcat -d | grep -A 40 "FATAL EXCEPTION" | tee smoke/crash.txt
    exit 1
  fi
}

ROUTES="home kingdom battle labs profile about track/C track/PYTHON track/RUST track/ASM
lesson/c-hello lesson/c-pointers lesson/py-collections lesson/rs-ownership lesson/asm-flow
challenge/c-hello challenge/py-hello challenge/rs-hello challenge/asm-binary
lab/POINTER lab/PY_REFERENCES lab/RUST_OWNERSHIP lab/X86_CPU lab/BINARY lab/STACK_OVERFLOW"

for lang in id en; do
  for r in $ROUTES; do open_route "$lang" "$r"; done
done

# Print a few screenshots into the log as base64 so they can be reviewed without downloading artifacts.
for shot in en-home en-profile en-labs en-kingdom; do
  echo "SHOT-BEGIN $shot"
  base64 -w 50000 "smoke/$shot.png"
  echo "SHOT-END $shot"
done

# Tap through the bottom tabs once more in English on a fresh start.
adb shell am force-stop $PKG
adb shell am start -W -n $PKG/.MainActivity >/dev/null
sleep 5
read -r W H < <(adb shell wm size | grep -o '[0-9]*x[0-9]*' | tail -1 | tr 'x' ' ')
D=$(adb shell wm density | grep -o '[0-9]*' | tail -1)
Y=$(( H - (88 * D / 160) ))
for i in 0 1 2 3 4; do
  X=$(( W * (2 * i + 1) / 10 ))
  adb shell input tap $X $Y; sleep 3
  echo "tab $i :: $(screen_text)"
done

adb logcat -d > smoke/logcat.txt
if crashed || [ -z "$(adb shell pidof $PKG | tr -d '\r')" ]; then
  echo "::error::App crashed or is not running"
  grep -A 40 "FATAL EXCEPTION" smoke/logcat.txt
  exit 1
fi
echo "All screens opened without crashing 🎉"
