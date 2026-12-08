#!/usr/bin/env python3
"""Inventory required blueprint artifacts; existence alone never passes the blueprint gate."""
from pathlib import Path
import sys

root = Path(__file__).resolve().parent.parent / 'docs/blueprint'
names = [
    '00_INDEX.md', '01_REQUIREMENTS_TRACE.csv', '02_ROLE_ACCESS_MATRIX.csv',
    '03_INFORMATION_ARCHITECTURE.md', '04_DESIGN_SYSTEM.md', 'design_tokens.json',
    '05_SCREEN_CATALOG.csv', 'screens', '06_ACTION_REGISTRY.csv', '07_FIELD_REGISTRY.csv',
    '08_STATE_MACHINES.md', '09_MOTION_AND_FEEDBACK.md', '10_REMINDERS_AND_NOTIFICATIONS.md',
    '11_REPORTS_AND_ACCOUNTING_UX.md', '12_TICKETING_PRINTING_UX.md',
    '13_ACCESSIBILITY_LOCALIZATION.md', '14_OFFLINE_CLOUD_BOUNDARIES.md', '15_USER_JOURNEYS.md',
    '16_QA_MATRIX.csv', '17_WIREFRAMES.md', 'wireframes', '18_PROTOTYPE_REVIEW.md',
    '19_BLUEPRINT_SIGNOFF.md',
]
missing = [name for name in names if not (root / name).exists()]
print(f'{len(names) - len(missing)}/{len(names)} required blueprint paths exist')
for name in missing:
    print(f'MISSING {name}')
signoff = root / '19_BLUEPRINT_SIGNOFF.md'
approved = signoff.exists() and 'signoff_status: VERIFIED' in signoff.read_text(encoding='utf-8')
if not approved:
    print('Blueprint gate BLOCKED: path existence is not content completeness or signed verification.')
else:
    print('Signoff marker present; independent content and evidence review remains required.')
sys.exit(1 if missing or not approved else 0)
