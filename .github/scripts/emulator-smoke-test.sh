#!/usr/bin/env bash
set -Eeuo pipefail

APK="app/build/outputs/apk/debug/app-debug.apk"
PACKAGE="com.sanskritisathi.app"
LAUNCHER=".WelcomeActivity"

[[ -s "$APK" ]] || { echo "Debug APK missing or empty: $APK"; exit 1; }

adb start-server
adb wait-for-device

# Wait for Android's package service to finish booting.
stable_checks=0
for attempt in $(seq 1 90); do
  boot_state="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  package_service="$(adb shell service check package 2>&1 || true)"
  package_check="$(adb shell pm list packages 2>&1 || true)"

  if [[ "$boot_state" == "1" ]] &&
     grep -q "Service package: found" <<<"$package_service" &&
     grep -q "^package:android$" <<<"$package_check"; then
    stable_checks=$((stable_checks + 1))
    if [[ "$stable_checks" -ge 3 ]]; then
      echo "Android boot and PackageManager remained healthy across 3 checks."
      break
    fi
  else
    stable_checks=0
  fi

  echo "Waiting for Android PackageManager ($attempt/90)..."
  sleep 5
done

[[ "$stable_checks" -ge 3 ]] || {
  echo "Android/PackageManager did not become stable."
  adb devices -l
  adb shell getprop sys.boot_completed || true
  adb shell service check package || true
  exit 1
}

installed=0
for attempt in 1 2 3; do
  if adb install --no-streaming -r -t "$APK"; then
    installed=1
    break
  fi
  echo "APK install attempt $attempt failed; reconnecting to emulator."
  adb reconnect || true
  adb wait-for-device
  sleep 10
done
[[ "$installed" == "1" ]] || { echo "APK installation failed after 3 attempts."; exit 1; }

# Do not use am start -W here. On slow hosted emulators it can report
# "Status: timeout" even after ActivityManager has accepted and started the
# launcher activity. Verify the real outcome by checking the app process
# and crash log instead of treating the wait-for-first-draw timeout as failure.
adb logcat -c
launch_output="$(adb shell am start -n "$PACKAGE/$LAUNCHER" 2>&1)" || {
  echo "$launch_output"
  echo "Unable to submit launch request for $PACKAGE/$LAUNCHER."
  exit 1
}
echo "$launch_output"
grep -Eq "Starting: Intent|Warning: Activity not started" <<<"$launch_output" || {
  echo "ActivityManager did not accept the launcher start request."
  exit 1
}

app_pid=""
for attempt in $(seq 1 60); do
  app_pid="$(adb shell pidof "$PACKAGE" 2>/dev/null | tr -d '\r' || true)"
  [[ -n "$app_pid" ]] && break
  sleep 2
done
[[ -n "$app_pid" ]] || {
  echo "Application process did not appear after launch."
  adb logcat -d -t 3000
  exit 1
}

sleep 5
adb logcat -d -t 3000 > /tmp/sanskriti-logcat.txt
if grep -E 'FATAL EXCEPTION|Process: com[.]sanskritisathi[.]app|Fatal signal' /tmp/sanskriti-logcat.txt; then
  echo "Fatal app crash detected in logcat."
  exit 1
fi

echo "APK installed; launcher activity started; app process $app_pid is alive."
