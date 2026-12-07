# Current checkpoint

Phase: B26 — Tyres and batteries
Task: B26-16 — unique fitment and life-metric reconciliation (B26 task set complete)
Status: VERIFIED_BLUEPRINT (B00–B26)

Objective: one serial in one position at a time, an accessible alternative at parity with the wheel diagram,
and life metrics that cannot be computed from a missing odometer reading.

Delivered: docs/busfleet/B00…B26, one commit per phase. B26 was written directly from its card (offset
141500 of the re-attached master) in commit a0e1408, 4029 B.

Check/actual result: document re-read from the contents API at exactly 4029 B; the card was read with
cloud_read_document (E-024). No code changed, so runtime is still NOT RUN (E-009).

Task register: backfilled and now complete — TASKS.tsv carries per-task rows for every phase B00–B26
(247 rows, 27 phases), committed in two staged writes (50a825c then c87baff, E-025). Each write replaced
the whole file, so each was verified after commit: batch 1 landed at exactly 25644 B and batch 2 at
38473 B, with no duplicate task ids and no dangling dependencies.

Blocker: device/runtime verification (E-009). Owner policy questions Q-01…Q-14 still gate tax, fare,
payroll, printer and depreciation specifics.

Next: B27 — Staff and duty (D29): staff list and restricted detail tabs, roster shifts with conflict and
overlap rules, leave, attendance with manual corrections, and privacy limits on tracking.
