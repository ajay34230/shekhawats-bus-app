# B09 — Shift and trip lifecycle (D10, D16)

`S-C-07` start duty · `S-C-01` active trip · `S-C-04` closing wizard · reopen path.

## Start duty

Select crew member, bus, route, fare version, opening cash float, opening odometer, scheduled time,
pre-trip checklist, printer status. Summary screen then **Start**. Start is refused if the bus is not
available, the fare version is unpublished, the checklist has a blocking failure, or crew overlaps an
open shift.

## Active trip

Top: current stage, time, status, boarding/drop totals, next stop. Actions: sell ticket (`S-C-02`),
update stage, record expense, report issue, pause, resume, end.

- Stage change shows the ordered remaining stops; the current stage locks once advanced.
- A stage change entered wrongly can be corrected only through an approved correction that keeps the
  original event visible.
- Pause/resume/end each require a reason; the shift cannot close by accident from this screen.

## Closing wizard

1 closing odometer → 2 stage counts → 3 ticket totals → 4 cash count → 5 deposits → 6 variance
(computed, never typed over) → 7 notes → 8 waybill preview → 9 explicit Close.

Incomplete mandatory fields block Close. A variance outside tolerance requires an approved exception
with a note, which is stored and shown on the waybill. Closing posts the trip totals to the ledger once.

## Reopen

Allowed only with permission and a reason; the close event stays in history and the reopened period is
labelled. Ledger entries are reversed by correction, never edited in place.

## Persistence

Active state survives process death and reboot: the app restores to `S-C-01` with a "trip restored"
note, never to the POS, and never fabricates a stage. Closed-state controls are disabled (POS blocked,
stage locked, only reopen offered).

## Task IDs

B09-01 start duty validation · B09-02 active trip header/actions · B09-03 stage change + correction ·
B09-04 pause/resume/end with reason · B09-05 closing wizard steps · B09-06 variance + exception ·
B09-07 post-once on close · B09-08 reopen with reason + history · B09-09 restore after reboot ·
B09-10 closed-state control disabling.

## Gate

Active state restored after reboot ✓ · closed-state controls defined ✓ · no accidental shift close ✓.
Runtime verification **NOT RUN**.
