#!/usr/bin/env bash
set -Eeuo pipefail

DIAG_DIR="emulator-diagnostics"
mkdir -p "$DIAG_DIR"

test_status=0
echo "=== Install/launch smoke test ==="
bash .github/scripts/emulator-smoke-test.sh || test_status=$?

if [[ "$test_status" -eq 0 ]]; then
  echo "=== Connected Android UI tests (12 minute hard limit) ==="
  timeout --signal=TERM --kill-after=30s 12m gradle --no-daemon connectedDebugAndroidTest --stacktrace || test_status=$?
else
  echo "Smoke test failed; skipping instrumentation tests."
fi

# Preserve Gradle's exact instrumentation failure details in the uploaded artifact.
# The previous workflow only uploaded device diagnostics, which omitted the XML/HTML
# test reports needed to identify the failing test and assertion.
mkdir -p "$DIAG_DIR/android-test-reports" "$DIAG_DIR/android-test-results"
if [[ -d app/build/reports/androidTests/connected ]]; then
  cp -R app/build/reports/androidTests/connected/. "$DIAG_DIR/android-test-reports/" || true
fi
if [[ -d app/build/outputs/androidTest-results/connected ]]; then
  cp -R app/build/outputs/androidTest-results/connected/. "$DIAG_DIR/android-test-results/" || true
fi
if [[ -d app/build/reports/tests ]]; then
  mkdir -p "$DIAG_DIR/unit-test-reports"
  cp -R app/build/reports/tests/. "$DIAG_DIR/unit-test-reports/" || true
fi

echo "=== Capturing emulator diagnostics before emulator teardown ==="
adb devices -l > "$DIAG_DIR/adb-devices.txt" 2>&1 || true
adb logcat -d -t 12000 > "$DIAG_DIR/logcat.txt" 2>&1 || true
adb shell dumpsys activity activities > "$DIAG_DIR/activities.txt" 2>&1 || true
adb shell dumpsys window windows > "$DIAG_DIR/windows.txt" 2>&1 || true
adb shell dumpsys package com.sanskritisathi.app > "$DIAG_DIR/package.txt" 2>&1 || true
adb shell uiautomator dump /sdcard/sanskriti-window.xml > "$DIAG_DIR/uiautomator-dump.txt" 2>&1 || true
adb pull /sdcard/sanskriti-window.xml "$DIAG_DIR/window.xml" > /dev/null 2>&1 || true
adb exec-out screencap -p > "$DIAG_DIR/screen.png" 2>/dev/null || true

if [[ "$test_status" -ne 0 ]]; then
  echo "Android emulator test pipeline failed with exit code $test_status."
  exit "$test_status"
fi

echo "Smoke test and connected Android UI tests passed."
