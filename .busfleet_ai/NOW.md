# Current checkpoint

Phase: B27 — Staff and duty
Task: B27-16 — gate reconciliation (B27 task set complete)
Status: VERIFIED_BLUEPRINT (B00–B27)

Objective: staff list, role/depot/status, restricted detail tabs, roster shifts with conflict and
overlap detection, leave, attendance with reasoned corrections, privacy limits, gate.

Delivered: docs/busfleet/B25-INVENTORY.md, B26-TYRES-BATTERIES.md, B27-STAFF-DUTY.md, one commit
per phase. TASKS register sharded into .busfleet_ai/TASKS.tsv (B00–B13), TASKS-B.tsv (B14–B22) and
TASKS-C.tsv (B23–B27) because the combined 263-row register exceeds the GitHub contents API per-write
ceiling; the integrity check passes across all three (0 duplicate IDs, 0 self-deps, 0 dangling deps,
0 prefix mismatches). Cards read via cloud_read_document (B27 at offset 142760, E-026). No code
changed, so runtime is still NOT RUN (E-009).

Check/actual result: B27 doc 6044 B (commit 2f73bb46); E-026 recorded; PHASES.tsv and
requirements/PHASE_MAP.tsv flipped for B25–B27. Cross-reference integrity check on 263 rows: 0 errors.

Blocker: device/runtime verification (E-009). Owner policy questions Q-01…Q-14 still gate fare, tax,
payroll, printer and depreciation specifics.

Tracked debt: TASKS register is sharded (3 files) pending a future consolidation (idea #2); evidence
is phase-level, so 229 tasks carry no individual evidence row. Runtime/device verification blocked.

Next: B28 — Payroll (D30): payroll runs, wage basis, deductions, approval and posting.
