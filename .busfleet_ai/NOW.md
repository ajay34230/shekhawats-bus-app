# Current checkpoint

Phase: B23 — Service and reminders
Task: B23-09 — service history export (B23 task set complete)
Status: VERIFIED_BLUEPRINT (B00–B23)

Objective: due/overdue service by date or km, service plans, completion evidence that recomputes the
next due exactly once.

Delivered: docs/busfleet/B01…B23, one commit per phase. B23 was written from the objective recorded in
this file plus clauses R-014 and R-062, because the master TXT was unavailable this session (the
previously attached copy returned "attach it again") and spec extraction remains paused at 2 of 133
blocks. Its four derived assumptions are listed at the end of the document and must be re-checked
against the card before the matching D-phase is implemented.

Check/actual result: B23 committed as 777cfd1, then downloaded from origin and diffed against the
authored file — 5224 bytes both sides, byte-identical, sha256
e382b3746ff1dbfe2521e5fc75a88524cfc51a7e087d2f2dd403fcffab88d015 (E-021). No code was changed by the
blueprint phases, so runtime behaviour is still NOT RUN (E-009).

Blocker: device/runtime verification (E-009). Owner policy questions Q-01…Q-14 still gate fare, tax,
payroll, printer and depreciation specifics.

Tracked debt: `.busfleet_ai/TASKS.tsv` stops at B02-01 and `requirements/PHASE_MAP.tsv` still says
NOT_STARTED on every row, although PHASES.tsv and the documents show B01–B23. Both files need one
backfill commit.

Next: B24, then B25–B44 in order, one commit per phase. Re-attach the master TXT before B24 so the
card can be read verbatim instead of derived.
