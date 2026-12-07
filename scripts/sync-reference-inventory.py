#!/usr/bin/env python3
"""Mark original prompt lines with candidate rows; does not certify semantic coverage."""
import csv
from pathlib import Path

root = Path(__file__).resolve().parent.parent
inventory = root / 'requirements/REFERENCE_LINE_INVENTORY.tsv'
review = root / 'requirements/trace_review'
sources = set()
for path in sorted(review.glob('*.tsv')):
    with path.open(encoding='utf-8', newline='') as handle:
        for row in csv.DictReader(handle, delimiter='\t'):
            sources.add(row['source_line'])

with inventory.open(encoding='utf-8', newline='') as handle:
    reader = csv.DictReader(handle, delimiter='\t')
    fields = reader.fieldnames
    rows = list(reader)
seen = set()
for row in rows:
    pointer = f"{row['source_path']}:{row['line']}"
    if pointer in sources:
        seen.add(pointer)
        if row['review_status'] not in ('NOT_REVIEWED', 'CANDIDATE_DECOMPOSED'):
            raise ValueError(f'Candidate maps to classified heading/citation: {pointer}')
        row['review_status'] = 'CANDIDATE_DECOMPOSED'
        row['notes'] = ('Candidate rows in requirements/trace_review; '
                        'completeness and mapping review pending')
missing = sources - seen
if missing:
    raise ValueError(f'Candidate pointers absent from inventory: {sorted(missing)[:10]}')
with inventory.open('w', encoding='utf-8', newline='') as handle:
    writer = csv.DictWriter(handle, fieldnames=fields, delimiter='\t', lineterminator='\n')
    writer.writeheader()
    writer.writerows(rows)
print(f'{len(seen)} source lines have candidate decomposition; semantic review pending')
