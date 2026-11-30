#!/usr/bin/env bash
set -Eeuo pipefail

APK="app/build/outputs/apk/debug/app-debug.apk"
PACKAGE="com.sanskritisathi.app"
LAUNCHER=".WelcomeActivity"

[[ -s "$APK" ]] || { echo "Debug APK missing or empty: $APK"; exit 1; }

adb start-server
adb wait-for-device

# Wait for Android's package service to finish booting. Avoid repeated
# install-create probes: they put unnecessary load on PackageManager while
# the emulator is still settling.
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

# Launch the declared launcher activity directly. Monkey is intentionally
# avoided because its event service can abort under high CPU load on hosted
# emulators even when the application itself is healthy.
adb logcat -c
launch_output="$(adb shell am start -W -n "$PACKAGE/$LAUNCHER" 2>&1)" || {
  echo "$launch_output"
  echo "Unable to start $PACKAGE/$LAUNCHER."
  exit 1
}
echo "$launch_output"
grep -q "Status: ok" <<<"$launch_output" || {
  echo "Android ActivityManager did not confirm a successful launch."
  exit 1
}

app_pid=""
for attempt in $(seq 1 30); do
  app_pid="$(adb shell pidof "$PACKAGE" 2>/dev/null | tr -d '\r' || true)"
  [[ -n "$app_pid" ]] && break
  sleep 2
done
[[ -n "$app_pid" ]] || {
  echo "Application process did not remain alive after launch."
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
