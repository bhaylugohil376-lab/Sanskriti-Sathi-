#!/usr/bin/env bash
set -Eeuo pipefail

APK="app/build/outputs/apk/debug/app-debug.apk"
PACKAGE="com.sanskritisathi.app"

[[ -s "$APK" ]] || { echo "Debug APK missing or empty: $APK"; exit 1; }

adb start-server
adb wait-for-device

# Do not treat the first boot_completed=1 as ready: system_server can still
# restart briefly, which leaves PackageManager unavailable during installation.
stable_checks=0
for attempt in $(seq 1 90); do
  boot_state="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\\r' || true)"
  package_service="$(adb shell service check package 2>&1 || true)"
  package_check="$(adb shell pm list packages 2>&1 || true)"

  # PackageManager being registered is not sufficient: install-create exercises
  # the same PackageInstaller/StorageManager path used by adb install. This
  # catches system_server restarts and incomplete storage-service startup.
  install_probe="$(adb shell pm install-create 2>&1 || true)"
  probe_ready=0
  if [[ "$install_probe" =~ \\[([0-9]+)\\] ]]; then
    session_id="${BASH_REMATCH[1]}"
    if adb shell pm install-abandon "$session_id" >/dev/null 2>&1; then
      probe_ready=1
    fi
  fi

  if [[ "$boot_state" == "1" ]] &&
     grep -q "Service package: found" <<<"$package_service" &&
     grep -q "^package:android$" <<<"$package_check" &&
     [[ "$probe_ready" == "1" ]]; then
    stable_checks=$((stable_checks + 1))
    if [[ "$stable_checks" -ge 3 ]]; then
      echo "Android PackageManager and install-session path remained healthy across 3 checks."
      break
    fi
  else
    stable_checks=0
  fi

  echo "Waiting for stable Android install services ($attempt/90)..."
  sleep 5
done
[[ "$stable_checks" -ge 3 ]] || {
  echo "Android/Package Manager did not become stable."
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
  echo "APK install attempt $attempt failed; checking emulator services before retry."
  adb reconnect || true
  adb wait-for-device
  sleep 20
  adb shell service check package
  adb shell pm list packages >/dev/null
done
[[ "$installed" == "1" ]] || { echo "APK installation failed after 3 attempts."; exit 1; }

adb shell am force-stop "$PACKAGE"
adb shell monkey -p "$PACKAGE" 1
sleep 15
adb shell pidof "$PACKAGE" >/dev/null
adb logcat -d -t 3000 > /tmp/sanskriti-logcat.txt
if grep -E 'FATAL EXCEPTION|Process: com[.]sanskritisathi[.]app|Fatal signal' /tmp/sanskriti-logcat.txt; then
  echo "Fatal app crash detected in logcat."
  exit 1
fi
echo "APK installed and app launch smoke test passed."
