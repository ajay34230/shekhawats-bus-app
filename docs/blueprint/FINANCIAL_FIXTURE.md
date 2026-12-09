# Independent D20 accounting fixture — design acceptance

Source: original development prompt line 184. `FINANCIAL_FIXTURE.json` lists eight
balanced journal entries in **integer paise**; `scripts/check-financial-fixture.py`
checks their trial balance and expected amounts. This is an independent expected model
for later Room/use-case tests, not evidence that the Android app posts them.

| Event | Debit | Credit |
|---|---|---|
| Opening float ₹200 | Conductor cash 200 | Opening equity 200 |
| Cash tickets ₹1,000 | Conductor cash 1,000 | Fare revenue 1,000 |
| Pending UPI ticket ₹300 | UPI clearing receivable 300 | Fare revenue 300 |
| Other earned cash ₹100 | Conductor cash 100 | Other revenue 100 |
| Cash ticket refund ₹50 | Fare refund contra revenue 50 | Conductor cash 50 |
| Fuel paid cash ₹400 | Fuel expense 400 | Conductor cash 400 |
| Maintenance on credit ₹150 | Maintenance expense 150 | Accounts payable 150 |
| Bank deposit ₹500 | Bank deposit clearing 500 | Conductor cash 500 |

The recognition policy in this fixture books ticket revenue on issue and keeps the
pending UPI amount in a receivable/clearing account. It does **not** call pending UPI a
confirmed collection. Cash collection net of refund is ₹1,050, and the ₹500 bank
deposit changes asset location without changing revenue, expense or profit. The
deposit clearing account must not be labelled bank verified until independent evidence
is recorded. Expected conductor cash is ₹350 and the counted ₹350 gives zero variance.

Trial-balance debits are cash ₹350, UPI clearing ₹300, deposit clearing ₹500, refund
contra ₹50, fuel ₹400 and maintenance ₹150: total ₹1,750. Credits are opening equity
₹200, fare revenue ₹1,300, other revenue ₹100 and payable ₹150: total ₹1,750.
Net revenue ₹1,350 less direct expenses ₹550 gives operating profit ₹800. A different
owner-approved recognition policy must present its own balanced entries and still
reconcile the same cash outcome; do not silently change this fixture's interpretation.

Later D17–D23 tests must also prove a repeated sale/refund/deposit idempotency key does
not duplicate a journal, a pending refund creates an obligation without moving cash,
and a void cannot reverse an amount already refunded. The fixture checker does not
exercise Room transactions, permissions, printer status or real payment evidence.

## Exact boundary fixtures from the same source clause

These inputs make the companion cases reproducible. They are design/test fixtures,
not claims that Room or the production app has passed them.

- **Fuel:** full at 10,000 km, partial fill 20 L at 10,100 km, ending full fill 30 L
  at 10,200 km. Distance is 200 km; total fuel is 50 L; expected efficiency is
  4 km/L. The 20 L partial fill is counted once.
- **Seat segments:** route A-B-C-D, seat 1 reserved on A-C. Adjacent C-D is allowed;
  overlapping B-D is rejected.
- **Fare snapshot:** issue A-C ticket at ₹40, then publish a new A-C fare of ₹45.
  The old ticket and its receipt remain ₹40.

Room/domain acceptance for these cases remains **NOT_RUN**.
