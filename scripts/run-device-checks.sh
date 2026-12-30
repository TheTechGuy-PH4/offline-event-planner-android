#!/usr/bin/env bash
set -euo pipefail
# Retain only fresh device captures in this run artifact, even if tests fail.
rm -f docs/screenshots/*.png
trap 'adb logcat -d > app/build/reports/device-logcat.txt || true' EXIT
adb shell rm -rf /sdcard/Download/event-planner-ci-screenshots
./gradlew --no-daemon connectedDebugAndroidTest
bash scripts/pull-screenshots.sh
