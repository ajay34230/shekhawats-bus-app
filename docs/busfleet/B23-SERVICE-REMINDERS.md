# B23 — Service and reminders (D25)

Maintenance for the fleet, driven by the plan, its due condition and the completion that resets it.
Source: the `phases/B/B23.txt` card, read in full this session. This document replaces the earlier
derived version, which was written while the card was unavailable.

## Maintenance overview

Tabs **Due now / Upcoming / Overdue / Completed**, plus bus health. Due is by **date or km, whichever
comes first**. Bus health summarises each vehicle: overdue count, last completed service, next due and
any open work order.

| Tab | Rule |
|---|---|
| Due now | due date reached, or odometer at/over the next-due km — whichever comes first |
| Upcoming | inside the configured threshold (lead days / lead km) but not yet due |
| Overdue | past the due date or km and not completed |
| Completed | latest completion recorded; the plan leaves the due lists until the next due |
| Not evaluated | the input a condition needs is missing (no odometer reading) — shown with the reason, never guessed |

## Service plans

- **List**: plans per vehicle with next due, status and assigned staff.
- **Editor**: interval (km and/or days), last completed, next due, threshold, repeat/recurrence,
  tasks and parts the service covers, assigned staff.
- **Detail**: history and next service, with the actions below.

## Plan actions

Edit · archive · restore · duplicate plan · schedule reminder · snooze notification · create work
order · mark service complete with actual evidence and km.

Archiving keeps history and removes the plan from due lists; restore returns it to active. Duplicating
copies intervals, thresholds, tasks, parts and staff onto a new plan without copying completion
history.

## Completion

Marking complete requires **actual evidence** — completion date, odometer actually reached, vendor,
invoice/photo, notes — and recomputes the due **only once** from that completion. A replayed or retried
save never advances the next due twice, and the previous due is kept on the completion row.

**Snooze is not compliance.** Snoozing hides a notification until the chosen time; it never marks the
service complete, never resets the due, and an overdue plan stays overdue while snoozed.

## Reminders

A scheduled reminder belongs to the plan (recurrence, date or km, lead, scope and channel). Snooze uses
a time/date picker. Tapping a reminder opens the exact plan and vehicle record — the gate's
"notification click targets" — and the reminder must be exact: same due condition, same threshold, one
alert per plan per due event, no duplicate alerts.

## Work-order handoff

"Create work order" hands the plan's tasks and parts to B24 (repairs and workshop), which owns the
work order lifecycle, downtime and its financial posting.

## Validation

| Condition | Behaviour |
|---|---|
| Completion odometer below the vehicle's last known odometer | Block; offer the odometer correction path (B22) |
| Completion date before the plan's last completion | Block |
| Plan with neither km nor day interval | Cannot be activated |
| Mark complete without evidence or without the actual km | Block |
| Snooze used to clear an overdue state | Block — snooze changes the notification only |

## Task IDs

B23-01 overview tabs + bus health · B23-02 due by date or km, whichever first · B23-03 service plan list ·
B23-04 plan editor: interval, last completed, next due, threshold, repeat, tasks/parts, assigned staff ·
B23-05 plan detail: history and next service · B23-06 edit · B23-07 archive/restore · B23-08 duplicate
plan · B23-09 schedule reminder · B23-10 snooze notification · B23-11 create work order · B23-12 mark
service complete with evidence and km · B23-13 recompute due exactly once · B23-14 exact reminders and
notification click targets.

## Gate

Exact reminders ✓ · due conditions (date/km whichever first, thresholds) ✓ · notification click targets
open the exact record ✓ · completion recomputes the due only once ✓ · snooze never counts as compliance
✓ · runtime **NOT RUN** — no emulator or device (E-009).
