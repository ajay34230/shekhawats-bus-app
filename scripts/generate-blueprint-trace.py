#!/usr/bin/env python3
"""Generate a provisional blueprint trace from source fragments; never assert review."""
import csv
import re
from pathlib import Path

root = Path(__file__).resolve().parent.parent
files = sorted((root / 'requirements/trace').glob('*.tsv'))
review_files = sorted((root / 'requirements/trace_review').glob('*.tsv'))
columns = ['requirement_id', 'source_file', 'original_phase', 'exact_requirement_or_summary',
           'role', 'module', 'screen_id', 'action_id', 'state_id', 'acceptance_test_id',
           'status', 'evidence', 'reason_if_NA']
target = root / 'docs/blueprint/01_REQUIREMENTS_TRACE.csv'
target.parent.mkdir(parents=True, exist_ok=True)
phase_at = {}
source_dir = root / 'requirements/spec/blocks/original_reference_only'
for source in source_dir.glob('*.txt'):
    phase = 'GLOBAL'
    for number, line in enumerate(source.read_text(encoding='utf-8').splitlines(), 1):
        if source.name == 'BusFleet_Pro_Master_Prompt.txt':
            match = re.match(r'^PHASE (\d{2}) —', line)
            if match:
                phase = 'D' + match.group(1)
            elif line.startswith(('SCREEN AND NAVIGATION INVENTORY', 'SAMPLE DESIGN SPECIFICATION',
                                  'REFERENCE FINANCE TEST FIXTURE', 'FINAL ACCEPTANCE CHECKLIST',
                                  'RESEARCH REFERENCES', 'START EXECUTION')):
                phase = 'GLOBAL_APPENDIX'
        else:
            match = re.match(r'^B(\d{2}) —', line)
            if match:
                phase = 'B' + match.group(1)
            elif line.startswith(('REQUIRED STATE AND ACTION CHECKLIST', 'EXAMPLE ACTION CONTRACT',
                                  'FINAL BLUEPRINT QUALITY GATE')):
                phase = 'GLOBAL_CHECKLIST'
        phase_at[f'{source.relative_to(root)}:{number}'] = phase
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
links = {}
link_path = root / 'requirements/trace_links.tsv'
if link_path.exists():
    with link_path.open(newline='', encoding='utf-8') as stream:
        for link in csv.DictReader(stream, delimiter='\t'):
            requirement_id = link['requirement_id']
            if requirement_id not in ids or requirement_id in links:
                raise ValueError(f'Unknown or duplicate trace link: {requirement_id}')
            if link['link_status'] != 'DRAFT_UNVERIFIED':
                raise ValueError(f'Unsupported link status: {requirement_id}')
            links[requirement_id] = link
with target.open('w', newline='', encoding='utf-8') as out:
    writer = csv.DictWriter(out, fieldnames=columns, lineterminator="\n")
    writer.writeheader()
    for row in rows:
        candidate = row['source_line'] in reviewed_lines
        link = links.get(row['id'], {})
        writer.writerow({'requirement_id': row['id'], 'source_file': row['source_line'],
            'original_phase': phase_at[row['source_line']], 'exact_requirement_or_summary': row['requirement'],
            'role': row['owner_role'] if candidate else 'TO_REVIEW',
            'module': row['blueprint_destination'], 'screen_id': link.get('screen_id', 'TO_REVIEW'),
            'action_id': link.get('action_id', 'TO_REVIEW'), 'state_id': link.get('state_id', 'TO_REVIEW'),
            'acceptance_test_id': link.get('acceptance_test_id', 'TO_REVIEW'),
            'status': 'LOCKED_PROVISIONAL' if row['status'] == 'LOCKED'
                      else 'CANDIDATE_UNVERIFIED' if candidate else 'PROVISIONAL',
            'evidence': '', 'reason_if_NA': ''})
print(f'Generated {len(review_rows)} candidate rows and {len(provisional_rows)} '
      'unreviewed source fragments; semantic review required')
