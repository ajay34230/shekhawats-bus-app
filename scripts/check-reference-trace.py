#!/usr/bin/env python3
"""Check structural integrity of provisional reference trace files, not semantic coverage."""
import csv
import hashlib
from pathlib import Path
import sys

root = Path(__file__).resolve().parent.parent
inventory = root / 'requirements/REFERENCE_LINE_INVENTORY.tsv'
errors = []
with inventory.open(encoding='utf-8', newline='') as f:
    source_rows = list(csv.DictReader(f, delimiter='\t'))
valid_lines = set()
for row in source_rows:
    path, number = row['source_path'], int(row['line'])
    key = (path, number)
    if key in valid_lines:
        errors.append(f'inventory duplicate line: {path}:{number}')
    valid_lines.add(key)
    try:
        line = (root / path).read_text(encoding='utf-8').splitlines()[number - 1]
        digest = hashlib.sha256(line.encode()).hexdigest()
        if not line.strip() or digest != row['line_sha256']:
            errors.append(f'inventory mismatch: {path}:{number}')
    except (OSError, IndexError):
        errors.append(f'inventory missing: {path}:{number}')
for path in {p for p, _ in valid_lines}:
    for number, line in enumerate((root / path).read_text(encoding='utf-8').splitlines(), 1):
        if line.strip() and (path, number) not in valid_lines:
            errors.append(f'inventory omitted nonempty line: {path}:{number}')
seen = set()
count = 0
covered = set()
for trace in sorted((root / 'requirements/trace').glob('*.tsv')):
    with trace.open(encoding='utf-8', newline='') as f:
        reader = csv.DictReader(f, delimiter='\t')
        expected = ['id', 'source_line', 'requirement', 'owner_role', 'blueprint_destination', 'status']
        if reader.fieldnames != expected:
            errors.append(f'{trace}: bad columns {reader.fieldnames}')
            continue
        for line, row in enumerate(reader, 2):
            count += 1
            loc = f'{trace.name}:{line}'
            if any(not row.get(k, '').strip() for k in expected):
                errors.append(f'{loc}: missing field')
            if row['id'] in seen:
                errors.append(f'{loc}: duplicate id {row["id"]}')
            seen.add(row['id'])
            try:
                path, number = row['source_line'].rsplit(':', 1)
                key = (path, int(number))
                if key not in valid_lines:
                    errors.append(f'{loc}: source line not present in inventory')
                else:
                    covered.add(key)
            except (ValueError, AttributeError):
                errors.append(f'{loc}: invalid source line')
            if row['status'] not in {'PLANNED', 'EXISTING_UNVERIFIED', 'LOCKED'}:
                errors.append(f'{loc}: invalid status {row["status"]}')
print(f'{count} provisional fragments; {len(covered)}/{len(valid_lines)} nonempty source lines referenced; {len(errors)} structural errors')
print('Source references do not prove atomicity, accurate mapping, review, or completed implementation.')
for error in errors[:30]: print(error, file=sys.stderr)
sys.exit(bool(errors))
