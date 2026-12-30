"""Verify the unchanged original ZIP/README and every archived ZIP member."""
from pathlib import Path
import hashlib,json,zipfile
root=Path(__file__).resolve().parents[1]
manifest=json.loads((root/'docs/original-artifacts-manifest.json').read_text())
for record in manifest['files']:
    data=(root/record['preserved_path']).read_bytes()
    assert len(data)==record['bytes'] and hashlib.sha256(data).hexdigest()==record['sha256'],record['path']
actual={p.relative_to(root).as_posix() for p in (root/'archive/coursework').rglob('*') if p.is_file()}
assert actual=={row['preserved_path'] for row in manifest['files']}
members=json.loads((root/'docs/original-zip-members.json').read_text())
with zipfile.ZipFile(root/members['archive']) as archive:
    files=[info for info in archive.infolist() if not info.is_dir()]
    assert len(files)==members['file_count']==len(members['files'])
    assert {info.filename for info in files}=={row['path'] for row in members['files']}
    for row in members['files']:
        data=archive.read(row['path'])
        assert len(data)==row['bytes'] and hashlib.sha256(data).hexdigest()==row['sha256'],row['path']
print(f"Verified two original repository files and {len(files)} unchanged ZIP members.")
