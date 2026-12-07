# B26 — Tyres and batteries (D28)

A tyre is a serialised asset with a position, a life and a cost per kilometre; the screen must never allow
the same serial in two fitted positions. Source: the `phases/B/B26.txt` card, read in full this session.

## Component screen and its accessible alternative

The bus component screen shows the wheel positions as a diagram with asset status, tyre or battery serial,
km, warranty and inspection state. The same data and the same actions are available as an accessible list
of positions — not a stub fallback: every position, serial, action and record the diagram offers exists in
the list, with proper labels and reading order.

## Catalog

The asset catalog lists tyres and batteries with filters fitted / spare / retread / scrap. Adding an asset
captures serial, make and size (or battery specification), purchase date, cost, warranty and expected life.
Detail shows the timeline of fit, remove, rotate, repair, retread, scrap and — for batteries — install and
replacement, together with tread depth and pressure records for tyres and inspection records for both.

## Actions

Fit, remove, rotate, repair, retread, scrap, record tread and pressure, record inspection and renewal
reminder, view cost per km, export history. A fitment confirmation shows the target position and its
current occupant before it commits, so a duplicate fitment is prevented rather than allowed and cleaned up
afterwards. Battery position, install and replacement follow the same pattern with a battery-specific
specification, warranty and replacement reason.

## Rules

| Condition | Behaviour |
|---|---|
| Serial already fitted to another position | Blocked — the asset must be removed or transferred, never copied |
| Fit without a wheel or battery position | Blocked |
| Remove or rotate without an odometer reading | Blocked (cost per km depends on it) |
| Retread or scrap an asset that is still fitted | Blocked until it is removed and its position is empty |
| Fit a scrapped asset | Impossible |
| Battery replacement without a reason and warranty state | Blocked |
| Tread or pressure outside the plausible range | Flagged for confirmation, not silently saved |
| Diagram cannot be used (accessibility or small screen) | The accessible list carries every datum and action |
| Inspection overdue and the bus still scheduled | Surfaced to the alert inbox (B35), not hidden |

## Life metrics

Cost per km is the asset cost plus its retreads and repairs divided by the kilometres run across its fitted
periods; a missing odometer reading therefore blocks the movement instead of producing a wrong figure.
Per-asset life metrics are km run, tread at fit and removal, retread count and inspections passed or failed.
Aggregates by bus and by wheel position feed reports and the export.

## States

- Tyre: `IN_STOCK → FITTED → REMOVED → (FITTED | RETREAD | SCRAPPED)`.
- Battery: `IN_STOCK → INSTALLED → REMOVED → (INSTALLED | SCRAPPED)`.
- Position: `EMPTY | OCCUPIED (serial)`.
- Inspection: `DUE | OVERDUE | PASSED | FAILED`.

## Task IDs

B26-01 component screen diagram: wheel positions, status, serial · B26-02 accessible list alternative with
full parity · B26-03 catalog filters fitted/spare/retread/scrap · B26-04 add tyre asset (serial, size, cost,
warranty, life) · B26-05 add battery asset with specification · B26-06 asset detail timeline · B26-07 fit
with duplicate-fitment confirmation · B26-08 remove and rotate · B26-09 repair and retread · B26-10 scrap ·
B26-11 tread and pressure record · B26-12 inspection and renewal reminder · B26-13 cost per km ·
B26-14 history and export · B26-15 battery install and replacement workflow · B26-16 unique-fitment and
life-metric reconciliation.

## Gate

Unique fitment ✗ (documented only) · life metrics defined with a blocked path for missing odometer ✗ ·
accessible alternative at parity ✗ · battery workflow distinct from tyre workflow ✗ · runtime **NOT RUN** —
no emulator or device (E-009).
