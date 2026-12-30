#!/usr/bin/env bash
set -euo pipefail
trap 'adb logcat -d > app/build/reports/device-logcat.txt || true' EXIT
./gradlew --no-daemon connectedDebugAndroidTest
bash scripts/pull-screenshots.sh
