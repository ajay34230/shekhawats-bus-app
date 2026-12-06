# Current checkpoint

Phase: B23 — Service and reminders
Task: B23-01 — maintenance overview states (next action)
Status: IN_PROGRESS (B00–B22 verified)

Objective: due/overdue service by date or km, service plans, completion evidence that recomputes the
next due exactly once.

Reference: phases/B/B23.txt

Delivered so far: docs/busfleet/B01…B22 specification documents, one commit per phase. Each documents
clause→task IDs, acceptance checks, state/error rules and a gate table; runtime behaviour is NOT RUN
because this container has no emulator or device.

Check/actual result: every document committed and reviewed against its card in the same pass
(E-014…E-017 for B01; B02–B22 committed 20:21–20:28). No code was changed by the blueprint phases.

Blocker: device/runtime verification (E-009). Open policy questions Q-01…Q-14 still gate fare, tax,
payroll, printer and depreciation specifics; where unknown, documents record the flag instead of inventing
policy.

Spec extraction paused at 2 of 133 blocks on the user's instruction; `requirements/spec/STATUS.md` says so.

Next: B23, then B24–B44 in order, one commit per phase.
