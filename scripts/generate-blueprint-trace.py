#!/usr/bin/env python3
"""Generate a provisional blueprint trace from source fragments; never assert review."""
import csv
from pathlib import Path

root = Path(__file__).resolve().parent.parent
files = sorted((root / 'requirements/trace').glob('*.tsv'))
review_files = sorted((root / 'requirements/trace_review').glob('*.tsv'))
columns = ['requirement_id', 'source_file', 'original_phase', 'exact_requirement_or_summary',
           'role', 'module', 'screen_id', 'action_id', 'state_id', 'acceptance_test_id',
           'status', 'evidence', 'reason_if_NA']
target = root / 'docs/blueprint/01_REQUIREMENTS_TRACE.csv'
target.parent.mkdir(parents=True, exist_ok=True)
review_rows = []
for file in review_files:
    with file.open(newline='', encoding='utf-8') as stream:
        review_rows.extend(csv.DictReader(stream, delimiter='\t'))
reviewed_lines = {row['source_line'] for row in review_rows}
provisional_rows = []
for file in files:
    with file.open(newline='', encoding='utf-8') as stream:
        provisional_rows.extend(row for row in csv.DictReader(stream, delimiter='\t')
                                if row['source_line'] not in reviewed_lines)
rows = review_rows + provisional_rows
ids = [row['id'] for row in rows]
if len(ids) != len(set(ids)):
    raise ValueError('Duplicate candidate and source-fragment requirement IDs')
with target.open('w', newline='', encoding='utf-8') as out:
    writer = csv.DictWriter(out, fieldnames=columns, lineterminator="\n")
    writer.writeheader()
    for row in rows:
        candidate = row['source_line'] in reviewed_lines
        writer.writerow({'requirement_id': row['id'], 'source_file': row['source_line'],
            'original_phase': 'TO_REVIEW', 'exact_requirement_or_summary': row['requirement'],
            'role': row['owner_role'] if candidate else 'TO_REVIEW',
            'module': row['blueprint_destination'], 'screen_id': 'TO_REVIEW',
            'action_id': 'TO_REVIEW', 'state_id': 'TO_REVIEW',
            'acceptance_test_id': 'TO_REVIEW',
            'status': 'LOCKED_PROVISIONAL' if row['status'] == 'LOCKED'
                      else 'CANDIDATE_UNVERIFIED' if candidate else 'PROVISIONAL',
            'evidence': '', 'reason_if_NA': ''})
print(f'Generated {len(review_rows)} candidate rows and {len(provisional_rows)} '
      'unreviewed source fragments; semantic review required')
