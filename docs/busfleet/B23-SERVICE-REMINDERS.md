# B23 — Service and reminders

Fleet maintenance (`R-014`: Fleet = vehicles + maintenance + fuel + inventory) attached to the vehicle
lifecycle in `R-062` (active, parked, running, breakdown, maintenance, retired, sold).

## Source status

The B23 phase card could not be read in this session: the master TXT is not in the repository and the
previously attached copy was unavailable, so spec extraction remains paused at 2 of 133 blocks
(`requirements/spec/STATUS.md`). This document is built from the objective recorded in
`.busfleet_ai/NOW.md` — *due/overdue service by date or km, service plans, completion evidence that
recomputes the next due exactly once* — plus the register clauses above. Everything not in that
sentence is listed under **Derived assumptions** at the end and must be re-checked against the card
before the matching D-phase is implemented. Nothing here is evidence that the card was read.

## Overview

Fleet service screen: every vehicle with its plan, last completion, next due (date and/or km) and a
derived status chip. Filters: status, vehicle, plan. Selecting a row opens the plan with its
completion history. An overdue vehicle cannot lose its badge except by a posted completion or by an
owner-recorded deferral with a reason.

## Service plans

A plan belongs to a vehicle (optionally scoped to a component group such as engine oil, brakes or
tyres) and carries an interval in km, an interval in days, or both; both means *whichever comes
first*. Intervals are owner-configured — no default interval ships, following the `Q-12` pattern: a
plan without configured intervals cannot be activated and shows "Not configured".

## Due computation

| Status | Rule |
|---|---|
| OVERDUE | odometer at or past the next-due odometer, or today past the next-due date |
| DUE SOON | inside the configured warning band (km or days) |
| OK | outside the warning band |
| NO PLAN | the vehicle has no active plan |
| UNKNOWN | the plan has an interval but its input is missing (no odometer reading, no completion date) — never guessed |

`N/A` is shown with the reason it cannot be computed; a missing reading is never replaced by an
estimate.

## Completion evidence

A completion records: completion date, odometer at service, vendor, cost in integer paise,
invoice/photo attachment, work notes. Posting a completion:

1. posts its cost to the ledger **exactly once** as a maintenance expense, with one link and no later
   edit (B17 guard — corrections are reversals, not edits);
2. recomputes the plan's next due from that completion —
   `next_due_odometer = completion odometer + km interval`,
   `next_due_date = completion date + day interval` — and does it **exactly once**: the save is
   idempotent on (plan, completion id), so a retried or replayed save never advances the next due
   twice;
3. keeps the previous next due on the completion row, so the evidence of what was due is preserved
   even after the plan changes.

A posted completion is immutable; a correction is a new record with a reason that supersedes it
while keeping the original (B13 pattern).

## State

- Plan: `DRAFT → ACTIVE → PAUSED → RETIRED`. `RETIRED` is terminal and keeps its history.
- Completion: `DRAFT → POSTED → (CORRECTED | REVERSED)`.
- Status chips are derived from the due computation on read; they are never stored as user-editable
  values.

## Validation and errors

| Condition | Behaviour |
|---|---|
| Completion odometer below the vehicle's last known odometer | Block; offer an odometer correction with reason (B22) |
| Completion date before the plan's last completion | Block |
| Same plan, same date, same odometer as an existing completion | Warn, require explicit confirmation |
| Cost ≤ 0 or not a whole number of paise | Block |
| Plan with neither km nor day interval | Cannot be activated |
| Deferral of an overdue service without a reason | Block |

## Reminders

Reminders derive from the same due computation: a local reminder and an overdue badge per vehicle.
A vehicle without a plan produces no reminder — the app never invents a schedule. Lead time is
configurable and off until the owner sets it. Reminders are local-only; core app use never requires
internet.

## Task IDs

B23-01 overview + status derivation · B23-02 plan create/edit/activate + activation guard · B23-03 due
computation (km, date, both) · B23-04 completion capture + evidence attachment · B23-05 idempotent
next-due recompute · B23-06 ledger link exactly once · B23-07 validation, duplicates, deferral ·
B23-08 reminders · B23-09 service history export.

## Gate

No default service interval shipped ✓ · missing input renders UNKNOWN, never an invented due ✓ ·
next due recomputed exactly once ✓ · cost posted to the ledger once ✓ · posted completions immutable ✓.
Runtime **NOT RUN** — no emulator or device (E-009).

## Derived assumptions to re-check against the card

- The D-phase this blueprint maps to (B22 maps to D24; B23's mapping is unconfirmed).
- Whether a plan is per vehicle only or per component group.
- Whether deferral ("snooze with reason") is in scope at all.
- Reminder lead-time defaults and any channel beyond a local notification.
