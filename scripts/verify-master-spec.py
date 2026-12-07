#!/usr/bin/env python3
"""Verify extracted specification files against the uploaded master index."""
from pathlib import Path
import hashlib
import re
import sys

root = Path(__file__).resolve().parent.parent
master = root / 'requirements/spec/BusFleet_Pro_Freebuff_Complete_Master.txt'
blocks = root / 'requirements/spec/blocks'
text = master.read_bytes()
index = text.split(b'NEW BLOCK INDEX', 1)[1].split(b'END OF NEW BLOCK INDEX', 1)[0]
entries = re.findall(rb'^([^\n|]+) \| (\d+) \| (\d+) \| (\d+) \| ([0-9a-f]{64})$', index, re.M)
errors = []
if len(entries) != 133:
    errors.append(f'Expected 133 entries, found {len(entries)}')
seen = set()
for raw_path, _, _, raw_size, expected in entries:
    name = raw_path.decode('utf-8')
    path = blocks / name
    if name in seen or not path.resolve().is_relative_to(blocks.resolve()):
        errors.append(f'Invalid or duplicate path: {name}')
        continue
    seen.add(name)
    if not path.is_file():
        errors.append(f'Missing: {name}')
        continue
    data = path.read_bytes()
    if len(data) != int(raw_size) or hashlib.sha256(data).hexdigest().encode() != expected:
        errors.append(f'Size or hash mismatch: {name}')
for error in errors:
    print(error, file=sys.stderr)
print(f'{len(entries) - sum(1 for e in errors if not e.startswith("Expected"))}/{len(entries)} blocks verified')
sys.exit(bool(errors))
