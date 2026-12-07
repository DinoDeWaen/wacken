#!/bin/sh
# Offline native smoke checks on an explicitly selected Android emulator.
set -eu
WACKEN_TEST_SERIAL=${1:-emulator-5554}
WACKEN_TEST_CLASS=${2:-be.wacken.planner.CriticalFlowsAndroidTest}
WACKEN_ADB=${ANDROID_ADB:-$(command -v adb || printf '%s' "$HOME/Library/Android/sdk/platform-tools/adb")}
case "$WACKEN_TEST_SERIAL" in emulator-*) ;; *) echo "Select an emulator serial; this runner changes only its test network." >&2; exit 2;; esac
WACKEN_CONNECTED=$("$WACKEN_ADB" devices | awk 'NR>1 && $2 == "device" {print $1}')
if [ "$WACKEN_CONNECTED" != "$WACKEN_TEST_SERIAL" ]; then echo "Connect only the selected test emulator before running." >&2; exit 2; fi
if [ "$("$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell getprop ro.kernel.qemu | tr -d '\r')" != 1 ]; then
  echo "The selected target is not an emulator." >&2; exit 2
fi
if [ -z "${JAVA_HOME:-}" ] && [ "$(uname)" = Darwin ]; then
  JAVA_HOME=$(/usr/libexec/java_home -v 21)
  export JAVA_HOME
fi
WACKEN_WIFI=$("$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell settings get global wifi_on | tr -d '\r')
WACKEN_DATA=$("$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell settings get global mobile_data | tr -d '\r')
WACKEN_FLIGHT=$("$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell settings get global airplane_mode_on | tr -d '\r')
WACKEN_API=$("$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell getprop ro.build.version.sdk | tr -d '\r')
case "$WACKEN_API" in ''|*[!0-9]*) echo "Could not determine emulator API level." >&2; exit 2;; esac
case "$WACKEN_WIFI:$WACKEN_DATA:$WACKEN_FLIGHT" in [0123]:[01]:[01]) ;; *) echo "Emulator settings are not ready; wait for boot before running." >&2; exit 2;; esac
set_airplane_mode() {
  if [ "$1" = 1 ]; then WACKEN_FLIGHT_COMMAND=enable; WACKEN_FLIGHT_STATE=true;
  else WACKEN_FLIGHT_COMMAND=disable; WACKEN_FLIGHT_STATE=false; fi
  if [ "$WACKEN_API" -ge 30 ]; then
    "$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell cmd connectivity airplane-mode "$WACKEN_FLIGHT_COMMAND"
  else
    # API23 has no modern connectivity shell command. Notify the system after
    # changing the setting so cellular state follows it on the older emulator.
    "$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell settings put global airplane_mode_on "$1"
    "$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell am broadcast -a android.intent.action.AIRPLANE_MODE --ez state "$WACKEN_FLIGHT_STATE" >/dev/null
  fi
}
restore_network() {
  stop_network_trace
  set_airplane_mode "$WACKEN_FLIGHT"
  if [ "$WACKEN_WIFI" = 1 ] || [ "$WACKEN_WIFI" = 3 ]; then "$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell svc wifi enable;
  else "$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell svc wifi disable; fi
  if [ "$WACKEN_DATA" = 1 ]; then "$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell svc data enable;
  else "$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell svc data disable; fi
}
# Passive, opt-in diagnostics retained by the existing testing.py evidence log.
# Track the active adb/sleep child so stopping the monitor also reaps its child.
WACKEN_TRACE_PID=
trace_sample() {
  printf '[network-trace] %s airplane_mode_on=' "$(date -u '+%Y-%m-%dT%H:%M:%SZ')"
  "$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell settings get global airplane_mode_on &
  WACKEN_TRACE_CHILD=$!
  wait "$WACKEN_TRACE_CHILD" || :
  WACKEN_TRACE_CHILD=
}
trace_network() {
  WACKEN_TRACE_CHILD=
  trap 'if [ -n "$WACKEN_TRACE_CHILD" ]; then kill "$WACKEN_TRACE_CHILD" 2>/dev/null || :; wait "$WACKEN_TRACE_CHILD" 2>/dev/null || :; fi; exit 0' TERM INT HUP
  while :; do
    trace_sample
    sleep 1 &
    WACKEN_TRACE_CHILD=$!
    wait "$WACKEN_TRACE_CHILD" || :
    WACKEN_TRACE_CHILD=
  done
}
stop_network_trace() {
  if [ -n "$WACKEN_TRACE_PID" ]; then
    kill "$WACKEN_TRACE_PID" 2>/dev/null || :
    wait "$WACKEN_TRACE_PID" 2>/dev/null || :
    WACKEN_TRACE_PID=
    echo '[network-trace] stopped'
  fi
}
trap restore_network EXIT HUP INT TERM
# Cold dependency/build preparation can outlast an emulator framework restart.
# Finish it before imposing the offline fixture; retain the original settings
# above so preparation failures also restore the selected emulator correctly.
echo '[smoke-runner] Preparing app and test APKs before offline setup'
ANDROID_SERIAL="$WACKEN_TEST_SERIAL" ./gradlew :app:assembleDebug :app:assembleDebugAndroidTest
# A no-SIM emulator may keep the mobile-data preference enabled after svc data
# disable. Airplane mode disables cellular radio independently of that preference.
set_airplane_mode 1
"$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell svc wifi disable
"$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell svc data disable
if [ "$("$WACKEN_ADB" -s "$WACKEN_TEST_SERIAL" shell settings get global airplane_mode_on | tr -d '\r')" != 1 ]; then
  echo "Could not disable the emulator cellular radio." >&2; exit 2
fi
set -- :app:connectedDebugAndroidTest
if [ "$WACKEN_TEST_CLASS" != all ]; then set -- "$@" "-Pandroid.testInstrumentationRunnerArguments.class=$WACKEN_TEST_CLASS"; fi
if [ "${WACKEN_NETWORK_TRACE:-0}" = 1 ]; then
  echo '[network-trace] before-gradle'
  trace_sample
  trace_network &
  WACKEN_TRACE_PID=$!
  echo "[network-trace] started pid=$WACKEN_TRACE_PID"
fi
ANDROID_SERIAL="$WACKEN_TEST_SERIAL" ./gradlew "$@"
