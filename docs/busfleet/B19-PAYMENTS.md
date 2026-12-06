# B19 — Payments and reconciliation (D21)

`S-FIN-08` payments.

## List

Filters: method, status, amount, date, source. Tabs: **Pending / Confirmed / Refunded**. Pending is not
counted as confirmed cash anywhere in the app (dashboard, cashbook, reports).

## Confirmation rules (the heart of this phase)

| Evidence | Effect |
|---|---|
| UPI app "returned to merchant" intent | Nothing. Recorded as pending only |
| Payment screenshot | Attachment only — **never** auto-confirms |
| Independent evidence (bank/merchant statement entry) | Manual confirmation by an authorized user, with identity and timestamp |
| Provider API confirmation | Reserved; not implemented offline |

The confirmation control requires the user to state what they verified; the record stores who confirmed
and when. There is no path where opening the UPI app marks a ticket paid.

## Actions

Record split/partial/credit, attach evidence, confirm manually, reject/mark failed, reverse/refund, and
record the refund disbursement separately from the approval. A duplicate external reference raises a
warning before saving.

## Merchant QR

Settings screen with preview and an explicit warning that a QR does not prove payment; the generated
QR is for the merchant's own collection, not a verification mechanism.

## Task IDs

B19-01 list + tabs + filters · B19-02 pending/confirmed/refunded model · B19-03 evidence attachment ·
B19-04 manual confirmation with identity/time · B19-05 split/partial/credit · B19-06 reject/fail ·
B19-07 reverse/refund + disbursement · B19-08 duplicate reference warning · B19-09 merchant QR +
warning · B19-10 pending excluded from confirmed totals.

## Gate

No screenshot or intent return auto-confirms ✓ · pending excluded from confirmed cash ✓.
Runtime **NOT RUN**; provider confirmation is explicitly out of scope offline.
