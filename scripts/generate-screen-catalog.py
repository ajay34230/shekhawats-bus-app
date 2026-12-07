#!/usr/bin/env python3
"""Inventory canonical B01 screen IDs; generated rows are pending design review."""
import csv
import re
from pathlib import Path

root = Path(__file__).resolve().parent.parent
text = (root / 'docs/busfleet/B01-INFORMATION-ARCHITECTURE.md').read_text()
owner = text.split('## 1. Owner tree', 1)[1].split('## 2. Conductor tree', 1)[0]
conductor = text.split('## 2. Conductor tree', 1)[1].split('## 3. Other roles', 1)[0]
start = text.split('## 4. App start states', 1)[1].split('## 5. Back stack', 1)[0]
fields = ['screen_id','title','roles','parent','entry','type','original_phase',
          'feature_flags','primary_action','data_dependencies','alternate_entry',
          'offline_mode','status']
records = {}
for section, role in ((owner, 'Owner'), (conductor, 'Conductor'), (start, 'TO_REVIEW')):
    parent = 'TO_REVIEW'
    for line in section.splitlines():
        if line.startswith('|') and line.count('|') >= 3 and not line.startswith('|---'):
            parent = line.split('|')[1].strip()
        for screen_id in re.findall(r'`(S-[A-Z]+-\d+)`', line):
            if screen_id not in records:
                records[screen_id] = dict.fromkeys(fields, 'TO_REVIEW')
                records[screen_id].update(screen_id=screen_id, title='TO_REVIEW', roles=role,
                    parent=parent if parent else 'TO_REVIEW',
                    entry='B01 canonical navigation map',
                    offline_mode='REQUIRED_IF_ENABLED', status='CATALOGUED_UNVERIFIED')
            else:
                roles = records[screen_id]['roles'].split(';')
                if role not in roles and role != 'TO_REVIEW':
                    records[screen_id]['roles'] = ';'.join(roles + [role])
                if parent not in (records[screen_id]['parent'], 'TO_REVIEW'):
                    records[screen_id]['alternate_entry'] = parent
metadata = root / 'docs/blueprint/screen_metadata.tsv'
if metadata.exists():
    with metadata.open(newline='', encoding='utf-8') as stream:
        reader = csv.DictReader(stream, delimiter='\t')
        if reader.fieldnames != fields:
            raise ValueError('Screen metadata columns differ from the catalog')
        seen = set()
        for row in reader:
            screen_id = row['screen_id']
            if screen_id not in records or screen_id in seen:
                raise ValueError(f'Unknown or duplicate screen metadata ID: {screen_id}')
            if any(not row[field].strip() for field in fields):
                raise ValueError(f'Incomplete metadata: {screen_id}')
            seen.add(screen_id)
            records[screen_id].update(row)
out = root / 'docs/blueprint/05_SCREEN_CATALOG.csv'
with out.open('w', newline='', encoding='utf-8') as stream:
    writer = csv.DictWriter(stream, fieldnames=fields, lineterminator='\n')
    writer.writeheader()
    writer.writerows(records.values())
print(f'{len(records)} B01 canonical IDs inventoried; complete screen coverage and contract review pending')
