#!/usr/bin/env bash
set -Eeuo pipefail

DIAG_DIR="emulator-diagnostics"
mkdir -p "$DIAG_DIR"

test_status=0
echo "=== Emulator install/launch precondition ==="
bash .github/scripts/emulator-smoke-test.sh || test_status=$?

if [[ "$test_status" -eq 0 ]]; then
  echo "=== Connected Android UI tests (12 minute hard limit) ==="
  timeout --signal=TERM --kill-after=30s 12m gradle --no-daemon connectedDebugAndroidTest --stacktrace || test_status=$?
else
  echo "Emulator install/launch precondition failed; functional tests cannot run."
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
# A disconnected/hung emulator can leave adb shell blocked indefinitely. Bound
# every diagnostic call so a failed UI test still reaches artifact upload.
run_diag() {
  local name="$1"
  shift
  if timeout --signal=TERM --kill-after=5s 20s "$@" > "$DIAG_DIR/$name" 2>&1; then
    echo "Captured $name"
  else
    rc=$?
    echo "Diagnostic $name unavailable (exit $rc)." >> "$DIAG_DIR/$name"
  fi
}
run_diag adb-devices.txt adb devices -l
run_diag logcat.txt adb logcat -d -t 12000
run_diag activities.txt adb shell dumpsys activity activities
run_diag windows.txt adb shell dumpsys window windows
run_diag package.txt adb shell dumpsys package com.sanskritisathi.app
run_diag uiautomator-dump.txt adb shell uiautomator dump /sdcard/sanskriti-window.xml
if timeout --signal=TERM --kill-after=5s 20s adb pull /sdcard/sanskriti-window.xml "$DIAG_DIR/window.xml" > /dev/null 2>&1; then
  echo "Captured window.xml"
else
  echo "Window hierarchy pull unavailable." > "$DIAG_DIR/window-pull.txt"
fi
if timeout --signal=TERM --kill-after=5s 20s adb exec-out screencap -p > "$DIAG_DIR/screen.png" 2> "$DIAG_DIR/screencap-error.txt"; then
  echo "Captured emulator screenshot"
else
  rm -f "$DIAG_DIR/screen.png"
  echo "Emulator screenshot unavailable." >> "$DIAG_DIR/screencap-error.txt"
fi

if [[ "$test_status" -ne 0 ]]; then
  echo "Android emulator test pipeline failed with exit code $test_status."
  exit "$test_status"
fi

echo "Emulator precondition and connected Android functional regression suite passed."
