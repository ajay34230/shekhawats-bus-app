#!/usr/bin/env python3
"""Check review queue structure and candidate counts, never semantic accuracy."""
import csv
from collections import Counter
from pathlib import Path

root = Path(__file__).resolve().parent.parent
counts = Counter()
for path in (root / 'requirements/trace_review').glob('*.tsv'):
    with path.open(encoding='utf-8', newline='') as handle:
        for row in csv.DictReader(handle, delimiter='\t'):
            counts[row['source_line']] += 1
with (root / 'requirements/REFERENCE_LINE_INVENTORY.tsv').open(encoding='utf-8', newline='') as handle:
    inventory = {row['source_id']: f"{row['source_path']}:{row['line']}"
                 for row in csv.DictReader(handle, delimiter='\t')
                 if row['review_status'] == 'CANDIDATE_DECOMPOSED'}
with (root / 'requirements/SEMANTIC_REVIEW.tsv').open(encoding='utf-8', newline='') as handle:
    rows = list(csv.DictReader(handle, delimiter='\t'))
assert len(rows) == len(inventory) == len(counts)
assert len({row['source_id'] for row in rows}) == len(rows)
for row in rows:
    assert int(row['candidate_count']) == counts[inventory[row['source_id']]]
    assert row['semantic_status'] in {'UNREVIEWED', 'SPOT_CHECKED_INCOMPLETE',
                                      'REVIEWED_WITH_OPEN_ISSUES', 'VERIFIED'}
    if row['semantic_status'] != 'UNREVIEWED':
        assert row['evidence'], row['source_id']
statuses = Counter(row['semantic_status'] for row in rows)
print(f'{len(rows)} source lines queued; statuses {dict(statuses)}; semantic signoff not implied')
