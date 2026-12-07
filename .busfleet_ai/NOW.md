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

Blocker: device/runtime verification (E-009). Owner policy questions Q-01…Q-14 still gate tax, fare,
payroll, printer and depreciation specifics.

Tracked debt: TASKS.tsv carries per-task rows for B00–B02 and B23–B26 only; B03–B22 still need a
backfill. It is held back by the per-write ceiling on the GitHub contents API and the absence of git
credentials in this sandbox — the full 196-row register is about 50 KB.

Next: B27 — Staff and duty (D29): staff list and restricted detail tabs, roster shifts with conflict and
overlap rules, leave, attendance with manual corrections, and privacy limits on tracking.
