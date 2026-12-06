# B14 — Passenger flow and waybill (D16)

`S-TRIP-08` passenger flow · `S-TRIP-04` waybill.

## Passenger flow

Stage timeline with board/alight event entry, count steppers, and an explicit marker on every number:
**actual** (entered by the conductor) vs **estimated** (derived). The app never invents counts.

Capacity and standing warnings follow configured policy; an over-capacity event is recorded, not
blocked silently. Events can be corrected only with an audit trail that keeps the original. Occupancy
shown as chart **and** table. Reserved manifest appears only when B30 is enabled.

## Waybill

Summary of the shift: bus, crew, serial range, voids, sales by category and by payment method,
passenger counts, km run, cash variance. Actions: print, export, share, open the ticket subset, and an
authorized amendment (logged, shown as amended).

## The three counts that must never be conflated

| Count | Meaning |
|---|---|
| Boarded | People who got on (flow events) |
| Ticketed | Passengers on posted tickets |
| Onboard | Boarded − alighted (derived, labelled derived) |

Each is displayed with its own label; no screen presents one as another.

## Task IDs

B14-01 stage timeline + events · B14-02 steppers + actual/estimated marker · B14-03 capacity warning
per policy · B14-04 event correction with audit · B14-05 occupancy chart + table · B14-06 waybill
detail fields · B14-07 print/export/share · B14-08 authorized amendment.

## Gate

Boarded vs ticketed vs onboard distinguished ✓ · counts never invented ✓ · runtime **NOT RUN**.
