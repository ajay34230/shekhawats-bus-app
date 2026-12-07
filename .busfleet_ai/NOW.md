# Current checkpoint

Phase: B25 — Inventory
Task: B25-16 — stock value reconciled against the ledger (B25 task set complete)
Status: VERIFIED_BLUEPRINT (B00–B25)

Objective: every quantity explained by an appended movement; purchase and consumption posted separately;
invalid or negative movements rejected as policy rather than clamped.

Delivered: docs/busfleet/B00…B25, one commit per phase. B25 was written directly from its card (offset
140762 of the re-attached master) in commit 1cf7656, 4142 B.

Check/actual result: document re-read from the contents API at exactly 4142 B; the card was read with
cloud_read_document (E-023). No code changed, so runtime is still NOT RUN (E-009).

Blocker: device/runtime verification (E-009). Owner policy questions Q-01…Q-14 still gate tax, fare,
payroll, printer and depreciation specifics.

Tracked debt: TASKS.tsv carries per-task rows for B00–B02 and B23–B25 only; B03–B22 still need a
backfill. It is held back by the per-write ceiling on the GitHub contents API and the absence of git
credentials in this sandbox — the full 196-row register is about 50 KB.

Next: B26 — Tyres and batteries (D28): wheel-position diagram or accessible list, unique fitment, asset
life metrics and the battery install/replacement workflow.
