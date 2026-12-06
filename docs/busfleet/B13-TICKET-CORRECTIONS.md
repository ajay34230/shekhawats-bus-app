# B13 — Ticket history and corrections (D15)

`S-TRIP-05` list · `S-TRIP-06` detail · `S-TRIP-07` cancel/refund.

## List

Filter chips: date, bus, route, conductor, payment status, ticket status (valid / cancelled /
refunded / partially refunded). Search by serial. Row: origin→destination, passenger count, fare,
status, time. Grouped by business date with a per-day total that matches the ledger.

## Cancellation / refund form

Original amount and the **eligible remaining** amount are shown, computed from prior refunds. Passenger
lines can be selected for partial refund. Required: reason, refund method, authorized approver
(checked against role), preview of financial and seat effects, then confirm.

Refund states are distinct: **pending** (approved, not disbursed) and **disbursed** (money returned).
A pending refund does not reduce cash; the ledger records the liability until disbursement.

## Immutability

- Original ticket is never edited or deleted.
- Every correction is a new linked record showing original ↔ correction.
- Amended receipt can be printed/shared, labelled as an amendment.
- A closed trip requires elevated permission to refund; the reason is stored and shown on the waybill.

## Bulk operations

Bulk export allowed. **Bulk void is not offered by default** — cancellation is a per-ticket decision with
an approver.

## Task IDs

B13-01 list + filters + grouping · B13-02 search by serial · B13-03 detail link · B13-04 refund form
with eligible-remaining computation · B13-05 partial/full passenger selection · B13-06 approver check ·
B13-07 pending vs disbursed · B13-08 linked correction + amended receipt · B13-09 closed-trip permission
· B13-10 export, no bulk void.

## Gate

Partial / full / repeated refund covered ✓ · closed-trip permission covered ✓ · original never mutated ✓.
Runtime verification **NOT RUN**.
