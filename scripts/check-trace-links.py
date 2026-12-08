#!/usr/bin/env python3
"""Validate draft trace link targets; never assert semantic completeness."""
import csv
import re
from pathlib import Path

root = Path(__file__).resolve().parent.parent
with (root / 'docs/blueprint/05_SCREEN_CATALOG.csv').open(newline='', encoding='utf-8') as f:
    screens = {row['screen_id'] for row in csv.DictReader(f)}
with (root / 'docs/blueprint/06_ACTION_REGISTRY.csv').open(newline='', encoding='utf-8') as f:
    actions = {row['action_id']: row['screen_id'] for row in csv.DictReader(f)}
with (root / 'docs/blueprint/01_REQUIREMENTS_TRACE.csv').open(newline='', encoding='utf-8') as f:
    trace = {row['requirement_id']: row for row in csv.DictReader(f)}
with (root / 'requirements/trace_links.tsv').open(newline='', encoding='utf-8') as f:
    links = list(csv.DictReader(f, delimiter='\t'))
state_document = (root / 'docs/blueprint/08_STATE_MACHINES.md').read_text(encoding='utf-8')
registry = state_document.split('## Draft trace-state ID registry', 1)[-1]
state_ids = re.findall(r'^\| `([A-Z][A-Z0-9_]+)` \|', registry, re.MULTILINE)
assert len(state_ids) == len(set(state_ids)) and state_ids, 'State registry missing or duplicated'
assert len({row['requirement_id'] for row in links}) == len(links)
for row in links:
    id_ = row['requirement_id']
    assert row['state_id'] in state_ids, f"Unknown trace state: {row['state_id']}"
    assert row['screen_id'] in screens
    assert actions[row['action_id']] == row['screen_id']
    screen_contract = (root / 'docs/blueprint/screens' / (row['screen_id'] + '.md'))
    assert row['acceptance_test_id'] in screen_contract.read_text(encoding='utf-8')
    assert row['link_status'] == 'DRAFT_UNVERIFIED'
    assert all(trace[id_][field] == row[field] for field in
               ('screen_id', 'action_id', 'state_id', 'acceptance_test_id'))
    assert trace[id_]['status'] == 'CANDIDATE_UNVERIFIED'
print(f'{len(links)} draft links have valid targets; no semantic signoff')
