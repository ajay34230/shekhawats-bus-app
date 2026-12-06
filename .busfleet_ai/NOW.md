# Current checkpoint

Phase: B24 — Repairs, breakdowns and workshop
Task: B24-15 — safety-critical release and export (B24 task set complete)
Status: VERIFIED_BLUEPRINT (B00–B24)

Objective: defect → work order → release, with linked financial costs; safety-critical release cannot be
achieved by hiding an alert.

Delivered: docs/busfleet/B01…B24, one commit per phase. The master TXT was re-attached this session, so
B23 was rewritten against its real card — the earlier derived version was missing the overview tabs,
plan tasks/parts, assigned staff, duplicate plan, work-order handoff and the "snooze is not compliance"
rule — and B24 was written directly from its card.

Check/actual result: B23 4106 B (commit 6cf4308) and B24 3687 B (commit 98f9d47) committed. Cards read
with cloud_read_document at offsets 138790 (B23) and 139680 (B24) (E-022). No code changed, so runtime is
still NOT RUN (E-009).

Blocker: device/runtime verification (E-009). Owner policy questions Q-01…Q-14 still gate fare, tax,
payroll, printer and depreciation specifics.

Tracked debt: TASKS.tsv carries per-task rows for B00–B02, B23 and B24 only; B03–B22 still need a
backfill. It is held back by the per-write ceiling on the GitHub contents API and the absence of git
credentials in this sandbox — the full 196-row register is about 50 KB.

Next: B25 — Inventory (D27): stock list by SKU/category/location, movement ledger, purchase receipt /
issue / return / transfer / adjust with reason, purchase vs consumption accounting kept distinct.
