# B18 — Cashbook and conductor settlement (D20)

`S-FIN-04` cashbook · `S-FIN-05` settlement.

## Cashbook

Cash drawer list with current balance per drawer (office, conductor, depot). Transaction ledger with
source (ticket, refund, expense, deposit, transfer) and destination. A **transfer between drawers is not
income** and changes no revenue: both sides are recorded and the totals are unchanged.

## Shift settlement

Expected cash for a specific drawer = opening float + cash receipts + cash-in transfers − cash
refunds − paid cash expenses − cash-out transfers. A deposit or handover leaving the conductor
drawer reduces its expected cash and increases the receiving drawer or bank balance; it never
changes revenue. Bank verification remains separate from recording the transfer. Compare expected
cash with actual counted cash. Denomination entry optional. Show each term and the computed
difference line by line, labelled
shortage or excess; a reason and approval are required before closing with a variance.

## Money movement

Add deposit/transfer with a typed destination account (cash drawer or bank clearing account),
verify amount, preview showing revenue unchanged, and issue a handover receipt via a durable
print job. Bank verification is a separate later action; a recorded deposit is not proof of
bank credit. Reject a transfer that would make the source drawer negative unless a documented,
authorized exception policy explicitly permits it. Print failure or uncertain delivery does
not repeat the transfer; a receipt reprint uses the same transfer ID and is marked COPY.
Close and reopen with authorization; reopen keeps the earlier close in history.
Outstanding amounts owed by a conductor remain visible until settled.

## Acceptance fixture for D20

Opening conductor float ₹200 + cash fares ₹1,000 + other cash income ₹100 − cash refund ₹50 −
cash fuel expense ₹400 − cash deposit to bank ₹500 = expected conductor drawer ₹350. Counted
cash ₹350 yields zero variance. The ₹500 deposit moves value from drawer to bank once; earned
income and profit remain unchanged by the transfer. A repeated deposit request with the same
idempotency key must not reduce the drawer a second time. A ₹10 cash-in transfer from another
drawer raises this drawer's expected balance to ₹360 and decreases the source drawer by ₹10;
it changes neither revenue nor the combined balance. A ₹300 pending UPI collection and a
₹150 maintenance bill on credit add nothing to this drawer. Reconcile the separate earned
revenue, pending collection, payable and profit fields against the independent original
fixture before implementation acceptance. These are design acceptance cases only;
the ledger, database and UI tests have not run.

## Failure states

| Situation | Behaviour |
|---|---|
| Count not entered | Close blocked, field named |
| Variance without reason | Close blocked |
| Variance without a distinct authorized manager decision | Close blocked; record actor, amount, reason and time |
| Transfer to same drawer | Refused with explanation |
| Transfer would make source drawer negative | Refused unless an explicit authorized exception policy applies |
| Offline/process death mid-close | Settlement draft restored, nothing half-posted |

## Task IDs

B18-01 drawer list + balances · B18-02 transaction ledger + sources · B18-03 expected-cash formula ·
B18-04 counted entry + variance labels · B18-05 reason/approval gate · B18-06 deposit/transfer +
preview · B18-07 handover receipt · B18-08 close/reopen with history · B18-09 failure states.

## Gate

Drawer transfer and directional cash reconciliation are specified. No calculation or end-to-end
settlement has been implemented or run; runtime **NOT RUN**.
