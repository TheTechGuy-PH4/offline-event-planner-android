#!/usr/bin/env bash
set -euo pipefail
df -h "$HOME"
free_kb=$(df -Pk "$HOME" | awk 'NR==2 {print $4}')
if (( free_kb < 10485760 )); then
    echo "Need 10 GiB free before emulator startup" >&2
    exit 1
fi
