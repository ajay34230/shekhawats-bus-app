# B25 — Inventory (D27)

Stock is an accounting position, not a count of boxes. Every quantity on screen must be explainable by
movements, and every movement must post its cost consequence once. Source: the `phases/B/B25.txt` card,
read in full this session.

## Stock list and catalog

The stock list is searchable by SKU, category and location and shows quantity and low-stock state against
each item's minimum. Items are added with catalog category, unit of measure, preferred vendor, minimum
threshold and a cost policy (weighted average or latest cost) that is fixed per item, not per receipt.
Low stock raises the item's own state; it is never a silent red number.

## Item detail

Detail shows stock by location, the movement ledger (every receipt, issue, return, transfer and adjustment
with user, time and reference), warranty where the item carries one, and the orders that consumed it. The
ledger is append-only: a wrong movement is corrected by a reversing entry with a reason, never by editing
history.

## Movements

Actions: purchase receipt, issue (to a bus, work order or staff), return, transfer between locations,
adjust with reason, reorder reminder, archive/restore and export. Archive hides the item from pickers while
its ledger and reports stay intact; restore brings it back. Reorder reminder uses the item threshold and
the vendor lead time and lands in the alert inbox (B35), not as an ad-hoc popup.

## Movement form and transfer preview

Every movement form captures quantity, unit, location and a reference (vendor bill, work order, trip or
staff). A transfer previews source and destination and the resulting balance on both sides before commit;
an invalid or negative balance is rejected as policy, not clamped to zero.

## Purchase versus consumption accounting

Purchase is money spent when stock arrives; consumption is the cost recognised when stock is issued or
used. They are separate postings with separate reports, so a purchase never reads as an expense twice and
an issue never reads as a second payment. Stock value follows the item cost policy and is reconciled
against the movement ledger.

## Rules

| Condition | Behaviour |
|---|---|
| Movement would drive a location negative | Blocked unless the adjustment policy allows it, with a recorded reason |
| Issue without a reference (work order, trip, staff) | Blocked |
| Edit or delete a posted movement | Impossible — reversing entry only |
| Transfer to the same location, or invalid quantity/unit | Rejected before commit |
| Receipt with unit cost but no vendor or bill reference | Flagged as unverified; not posted as costed stock |
| Archive an item with stock on hand | Blocked until the stock is transferred or adjusted out |
| A purchase re-posted as consumption (or the reverse) | Blocked — one posting per document |
| Low stock crossed by any movement | Item state updated and one alert emitted |

## States

- Movement: `DRAFT → POSTED → REVERSED (with reason)`. Only `POSTED` changes quantity.
- Item: `ACTIVE → ARCHIVED → RESTORED`; archived items keep ledger and history.
- Stock per location: `OK | LOW | OUT`.
- Reorder: `NONE → REQUESTED → RECEIVED | CANCELLED`.

## Task IDs

B25-01 stock list search/filters and low stock · B25-02 add/edit item: category, unit, vendor, threshold,
cost policy · B25-03 item detail: stock by location, ledger, warranty, linked orders · B25-04 purchase
receipt · B25-05 issue to bus/work order · B25-06 return · B25-07 transfer with source/destination
preview · B25-08 adjust with reason · B25-09 movement form fields and reference requirement · B25-10
reject invalid or negative balances per policy · B25-11 archive/restore · B25-12 reorder reminder ·
B25-13 export · B25-14 purchase versus consumption accounting split · B25-15 reversed, never edited
movements · B25-16 stock value reconciled against the ledger.

## Gate

Movement and accounting consistency ✗ (documented only) · append-only ledger ✗ · invalid/negative
rejected as policy ✗ · purchase and consumption posted separately ✗ · runtime **NOT RUN** — no emulator
or device (E-009).
