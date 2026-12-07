#!/usr/bin/env python3
"""Validate review candidate structure and source pointers, not semantic completeness."""
import csv
from pathlib import Path
import sys

root = Path(__file__).resolve().parent.parent
files = sorted((root / 'requirements/trace_review').glob('*.tsv'))
fields = ['id', 'source_line', 'requirement', 'owner_role', 'blueprint_destination', 'status']
ids, sources, errors = set(), set(), []
count = 0
for path in files:
    with path.open(newline='', encoding='utf-8') as stream:
        reader = csv.DictReader(stream, delimiter='\t')
        if reader.fieldnames != fields:
            errors.append(f'{path.name}: unexpected columns')
            continue
        for number, row in enumerate(reader, 2):
            count += 1
            location = f'{path.name}:{number}'
            if any(not row.get(field, '').strip() for field in fields):
                errors.append(f'{location}: empty field')
            if row.get('id') in ids:
                errors.append(f'{location}: duplicate ID {row.get("id")}')
            ids.add(row.get('id'))
            if row.get('status') != 'PLANNED':
                errors.append(f'{location}: unsupported status')
            try:
                source, line = row['source_line'].rsplit(':', 1)
                resolved = (root / source).resolve()
                if not resolved.is_relative_to(root / 'requirements/spec/blocks/original_reference_only'):
                    raise ValueError('source outside original reference directory')
                if not resolved.read_text(encoding='utf-8').splitlines()[int(line) - 1].strip():
                    raise ValueError('source line is empty')
                sources.add((source, int(line)))
            except (ValueError, OSError, IndexError, KeyError) as exc:
                errors.append(f'{location}: invalid source pointer: {exc}')
print(f'{count} candidates, {len(sources)} source lines, {len(errors)} structural errors; semantic review remains pending')
for error in errors[:30]: print(error, file=sys.stderr)
sys.exit(bool(errors))
