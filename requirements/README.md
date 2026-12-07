# Requirements source

The complete binding master is `spec/BusFleet_Pro_Freebuff_Complete_Master.txt`. Its 133
indexed blocks are extracted under `spec/blocks/`. Run `python3 scripts/verify-master-spec.py`
to check their recorded byte sizes and SHA-256 hashes. Read phase packets in bounded slices.

The reference-line inventory and provisional trace fragments help track the original prompts.
They do not prove semantic completeness, accurate mappings, approved roles, implementation or
passing tests. The B00 original-reference sweep and blueprint gate remain in progress. Existing
`REQUIREMENTS.tsv`, `ROLE_MATRIX.md`, `OPEN_QUESTIONS.md` and `PHASE_MAP.tsv` require reconciliation
with that sweep and the full mandatory screen/action/data/test trace.
