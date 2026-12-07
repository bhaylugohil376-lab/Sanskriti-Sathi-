#!/usr/bin/env bash
set -Eeuo pipefail

DIAG_DIR="emulator-diagnostics"
DEBUG_APK="app/build/outputs/apk/debug/app-debug.apk"
RELEASE_APK="app/build/outputs/apk/release/app-release.apk"
PACKAGE="com.sanskritisathi.app"
mkdir -p "$DIAG_DIR"

test_status=0
echo "=== Debug APK install/launch smoke test ==="
bash .github/scripts/emulator-smoke-test.sh || test_status=$?

if [[ "$test_status" -eq 0 ]]; then
  echo "=== Connected Android instrumentation tests (20 minute hard limit) ==="
  timeout --signal=TERM --kill-after=30s 20m gradle --no-daemon connectedDebugAndroidTest --stacktrace || test_status=$?
else
  echo "Smoke test failed; skipping instrumentation tests."
fi

if [[ "$test_status" -eq 0 ]]; then
  echo "=== Adaptive UI smoke tests: landscape + 130% font scale ==="
  original_font_scale="$(adb shell settings get system font_scale 2>/dev/null | tr -d '\r')"
  original_accel_rotation="$(adb shell settings get system accelerometer_rotation 2>/dev/null | tr -d '\r')"
  original_user_rotation="$(adb shell settings get system user_rotation 2>/dev/null | tr -d '\r')"
  [[ -n "$original_font_scale" && "$original_font_scale" != "null" ]] || original_font_scale="1.0"
  [[ -n "$original_accel_rotation" && "$original_accel_rotation" != "null" ]] || original_accel_rotation="1"
  [[ -n "$original_user_rotation" && "$original_user_rotation" != "null" ]] || original_user_rotation="0"

  adb shell settings put system font_scale 1.3 || test_status=$?
  adb shell settings put system accelerometer_rotation 0 || test_status=$?
  adb shell settings put system user_rotation 1 || test_status=$?

  if [[ "$test_status" -eq 0 ]]; then
    for screen in ExploreActivity ReelActivity ChatActivity MyProfileActivity GitaActivity; do
      echo "--- Launching $screen in landscape at 130% font scale ---"
      adb shell am force-stop "$PACKAGE" || true
      adb logcat -c
      if ! adb shell am start -W -n "$PACKAGE/.$screen"; then
        echo "$screen failed to launch in adaptive UI smoke test."
        test_status=1
        break
      fi
      sleep 2
      adb exec-out screencap -p > "$DIAG_DIR/${screen}-landscape-large-font.png" 2>/dev/null || true
      screen_logcat="$(adb logcat -d -t 4000 2>&1 || true)"
      if grep -E 'FATAL EXCEPTION|Fatal signal|Process: com[.]sanskritisathi[.]app' <<<"$screen_logcat"; then
        echo "Crash detected while opening $screen in landscape at 130% font scale."
        test_status=1
        break
      fi
    done
  fi

  adb shell settings put system font_scale "$original_font_scale" || true
  adb shell settings put system accelerometer_rotation "$original_accel_rotation" || true
  adb shell settings put system user_rotation "$original_user_rotation" || true
fi

if [[ "$test_status" -eq 0 ]]; then
  echo "=== Install and launch signed release APK ==="
  [[ -s "$RELEASE_APK" ]] || { echo "Release APK missing."; test_status=1; }
  if [[ "$test_status" -eq 0 ]]; then
    adb uninstall "$PACKAGE" >/dev/null 2>&1 || true
    adb install --no-streaming "$RELEASE_APK" || test_status=$?
  fi
  if [[ "$test_status" -eq 0 ]]; then
    adb logcat -c
    adb shell am start -n "$PACKAGE/.WelcomeActivity"
    release_pid=""
    for attempt in $(seq 1 30); do
      release_pid="$(adb shell pidof "$PACKAGE" 2>/dev/null | tr -d '\r' | awk '{print $1}' || true)"
      [[ -n "$release_pid" ]] && break
      sleep 2
    done
    [[ -n "$release_pid" ]] || { echo "Signed release app process did not start."; test_status=1; }
    if [[ "$test_status" -eq 0 ]]; then
      sleep 4
      release_logcat="$(adb logcat -d -t 3000 --pid="$release_pid" 2>&1 || true)"
      if grep -E 'FATAL EXCEPTION|Fatal signal|Process: com[.]sanskritisathi[.]app' <<<"$release_logcat"; then
        echo "Fatal crash in signed release app."
        test_status=1
      else
        echo "Signed release APK installed and launcher process remained alive."
      fi
    fi
  fi
fi

echo "=== Capturing emulator diagnostics before emulator teardown ==="
adb devices -l > "$DIAG_DIR/adb-devices.txt" 2>&1 || true
adb logcat -d -t 12000 > "$DIAG_DIR/logcat.txt" 2>&1 || true
adb shell dumpsys activity activities > "$DIAG_DIR/activities.txt" 2>&1 || true
adb shell dumpsys window windows > "$DIAG_DIR/windows.txt" 2>&1 || true
adb shell dumpsys package "$PACKAGE" > "$DIAG_DIR/package.txt" 2>&1 || true
adb shell uiautomator dump /sdcard/sanskriti-window.xml > "$DIAG_DIR/uiautomator-dump.txt" 2>&1 || true
adb pull /sdcard/sanskriti-window.xml "$DIAG_DIR/window.xml" > /dev/null 2>&1 || true
adb exec-out screencap -p > "$DIAG_DIR/screen.png" 2>/dev/null || true

if [[ "$test_status" -ne 0 ]]; then
  echo "Android test pipeline failed with exit code $test_status."
  exit "$test_status"
fi

echo "Debug UI/media picker tests and signed release install/launch passed."
