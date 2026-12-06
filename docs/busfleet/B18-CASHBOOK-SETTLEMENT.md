# B18 — Cashbook and conductor settlement (D20)

`S-FIN-04` cashbook · `S-FIN-05` settlement.

## Cashbook

Cash drawer list with current balance per drawer (office, conductor, depot). Transaction ledger with
source (ticket, refund, expense, deposit, transfer) and destination. A **transfer between drawers is not
income** and changes no revenue: both sides are recorded and the totals are unchanged.

## Shift settlement

Expected cash (opening float + cash fares − cash refunds − cash expenses + deposits) versus actual
counted. Denomination entry optional. Shown line by line with the difference computed and labelled
shortage or excess; a reason and approval are required before closing with a variance.

## Money movement

Add deposit/transfer with destination drawer, verify amount, preview showing revenue unchanged, print
handover receipt. Close and reopen with authorization; reopen keeps the earlier close in history.
Outstanding amounts owed by a conductor remain visible until settled.

## Failure states

| Situation | Behaviour |
|---|---|
| Count not entered | Close blocked, field named |
| Variance without reason | Close blocked |
| Transfer to same drawer | Refused with explanation |
| Offline/process death mid-close | Settlement draft restored, nothing half-posted |

## Task IDs

B18-01 drawer list + balances · B18-02 transaction ledger + sources · B18-03 expected-cash formula ·
B18-04 counted entry + variance labels · B18-05 reason/approval gate · B18-06 deposit/transfer +
preview · B18-07 handover receipt · B18-08 close/reopen with history · B18-09 failure states.

## Gate

Drawer transfer is not income ✓ · exact reconciliation ✓ · failure states ✓. Runtime **NOT RUN**.
