#!/usr/bin/env bash
set -euo pipefail
mkdir -p docs/screenshots
for name in login events calendar editor; do
  adb exec-out run-as com.motherland.eventplanner cat "files/screenshots/$name.png" > "docs/screenshots/$name.png"
done
python3 - <<'PY'
from pathlib import Path
for p in Path('docs/screenshots').glob('*.png'):
    assert p.read_bytes().startswith(b'\x89PNG\r\n\x1a\n'),p
    print(p.name,p.stat().st_size,'bytes')
PY
