# State machines — design draft

Sources: B09–B13, B15, B18, B27 phase overviews and `rules/D_INVARIANTS.txt`. These
transitions specify the intended behavior of the offline app. The current Android source does
not implement them, and no transition has passed a runtime test. Each transition needs an
atomic database operation, use-case authorization, an idempotency key for replay-prone
mutations and a linked audit record; UI visibility alone is insufficient authorization.

## Shift and trip

| From → to | Guard and permission | Atomic effect and invalid transition | Planned test |
|---|---|---|---|
| No active shift → open | Assigned crew/bus, published fare version, opening float and odometer, pre-trip checks; authorized owner/manager or own conductor shift | Create shift and immutable opening snapshot once. Refuse bus unavailable, crew overlap or repeated start. | ST-SHIFT-01 |
| Open → paused | Authorized operator, nonempty reason | Append pause event. Ticket sale unavailable while paused unless explicit owner policy later permits it. | ST-SHIFT-02 |
| Paused → open | Authorized operator, nonempty reason | Append resume event; no duplicate stage advancement. | ST-SHIFT-03 |
| Open/paused → closing draft | Authorized operator | Persist close wizard fields as draft; no posted ledger change. Restore draft after process death. | ST-SHIFT-04 |
| Closing draft → closed | Required odometer/count/waybill/cash fields, variance approval where needed | Persist close, waybill and journal link once. Second tap/retry returns the same close. Closed POS and stage changes denied. | ST-SHIFT-05 |
| Closed → reopened | Elevated permission, reason and approved correction plan | Append reopen event, retain original close, reverse linked posted effects by new entries where needed; no in-place edits. | ST-SHIFT-06 |
| Planned trip → active | Open assigned shift, valid bus/route/direction/fare version and pre-trip checks; authorized operator | Append activation once, bind one authoritative ticket writer. Reject duplicate or conflicting active trips. | ST-TRIP-01 |
| Active/paused trip → completed | Closing odometer, stage and passenger/financial summary; authorized operator | Append completion and close sale eligibility atomically. Restored sessions show completed state and cannot issue tickets. | ST-TRIP-02 |
| Planned/active/paused trip → cancelled | Authorized operator and reason; reconcile issued tickets and any required refunds first | Append cancellation and preserve prior records. Block cancellation that strands unreconciled sales or creates contradictory shift state. | ST-TRIP-03 |
| Completed/cancelled trip → reopened | Elevated permission, reason and correction plan | Append reopen event, retain original close/cancellation and linked history; never rewrite old ticket/ledger entries. | ST-TRIP-04 |
| Active stage → next ordered stage | Own active trip; valid route occurrence and monotonic sequence | Append stage event. A mistaken stage uses an approved linked correction, never rewrites the event. | ST-STAGE-01 |

## Ticket, refund and print

| From → to | Guard and permission | Atomic effect and invalid transition | Planned test |
|---|---|---|---|
| Sale draft → issued | Active authoritative trip/device; published segment fare; category, quantity, payment and remaining capacity valid; conductor or owner permission | In one transaction, persist a new ticket UUID/serial, immutable fare/payment/route snapshots, allocation, journal, audit and print job. Retry by idempotency key returns existing ticket and never creates revenue twice. Missing fare blocks sale. | ST-TICKET-01 |
| Issued → amended/voided | Eligible original ticket, authorizer and reason; account for all pending and disbursed refunds | Append linked correction/void event and only the remaining balanced reversal, retain original. Block double reversal of refunded value; do not hard-delete ticket or reuse serial. | ST-TICKET-02 |
| Issued/part-refunded → refund pending | Ticket not voided; remaining refundable amount minus pending obligations and disbursed refunds covers requested amount; passenger lines checked, approver and reason | Append linked refund obligation and reserve eligible remainder once. Pending disbursement does not reduce the drawer. | ST-REFUND-01 |
| Refund pending → partially/fully disbursed | Explicit verified payment method and permitted disbursement | Post matching payment and cash movement once; repeated request cannot exceed original eligible amount. Never infer settlement from displayed QR. | ST-REFUND-02 |
| Print queued → sent/failed | Job exists for persisted ticket; permitted printer profile | Record attempt without creating a ticket or journal entry. Queue cancellation allowed only while unsent. | ST-PRINT-01 |
| Print sent → confirmed/unknown/failed | Only adapter acknowledgement may establish confirmed; a definite adapter failure may establish failed; uncertain physical output means unknown | Preserve the actual status. Unknown is never automatically retried, as physical output may already exist. | ST-PRINT-02 |
| Existing ticket → reprint request | Ticket lookup and print permission | Reuse serial, stamp COPY, append attempt; revenue and passenger count unchanged. | ST-PRINT-03 |

## Journal, cash and staff

| From → to | Guard and permission | Atomic effect and invalid transition | Planned test |
|---|---|---|---|
| Journal draft → posted | Balanced debits/credits in integer paise; valid source and authorizer | Immutable lines and source link posted once. Reject repeated post and unbalanced entry. | ST-LEDGER-01 |
| Journal posted → reversed | Authorized correction, reason, new idempotency key | Append balanced inverse linked to original; never edit the original lines. | ST-LEDGER-02 |
| Settlement draft → closed | Counted cash and reconciliation; a variance requires a distinct authorized manager's recorded approval, actor, amount, reason and time | Persist source-linked transfers and close exactly once. Cash-in raises destination account and cash-out lowers source; bank clearing is separate from bank verification. No negative drawer without an explicit authorized exception. Transfers never create earned revenue. | ST-CASH-01 |
| Staff active → archived → restored | Role and depot scope; archive blocked by open shift or unposted payroll draft | Hide archived person from new assignments while retaining historical crew, payroll and audit links; restore revalidates conflicts. | ST-STAFF-01 |
| Leave requested → approved/rejected | Authorized approver and recorded reason; approval checks existing assigned shifts | Preserve decision; approved leave blocks overlapping assignments. Rejected request remains in history. | ST-LEAVE-01 |
| Attendance check-in → check-out/corrected | Own or authorized staff action; manual correction requires actor and reason | Store original event and linked correction; if a posted payroll input changes, require payroll reversal/repost first. | ST-ATTEND-01 |

Every denied transition needs an explicit, accessible reason and must leave persisted balances
unchanged. Route, payment, cash and payroll rules with unresolved owner policies remain
unconfigured; do not infer real rates, printer acknowledgements or paid status. Recovery after
restart must read persisted state rather than infer success from a previous UI tap.

## Draft trace-state ID registry

These IDs identify the narrower state or guard exercised by the 14 draft candidate links.
They are design contracts, not implemented transitions or evidence of test execution. A
trace link may reference an ID here only after its source clause and target test are reviewed.

| State ID | Parent transition | Guard / observable persisted outcome |
|---|---|---|
| `SALE_DRAFT_TO_ISSUED` | ST-TICKET-01 | Valid sale commits one ticket, immutable fare snapshot, balanced journal and queued print job together. |
| `ACTIVE_STAGE_CHANGE` | ST-STAGE-01 | Only the assigned active trip advances in ordered route occurrence; prior stage event remains. |
| `SUBMITTING_IDEMPOTENT` | ST-TICKET-01 | Repeated confirm with the same idempotency key returns the same ticket and one revenue posting. |
| `MISSING_FARE_BLOCKED` | ST-TICKET-01 | No published segment fare means no issue, ticket serial or ledger posting. |
| `COMMIT_FAILED_RETRY` | ST-TICKET-01 | Failed atomic commit leaves no partial sale; retry uses the same key and reads persisted result. |
| `SETTLEMENT_DRAFT_COUNT` | ST-CASH-01 | Count and denomination input remain draft until authorized close; no posted cash effect. |
| `VARIANCE_APPROVAL` | ST-CASH-01 | Variance close requires a distinct manager approval with actor, amount, reason and time. |
| `TRANSFER_NO_NEGATIVE_GUARD` | ST-CASH-01 | Source drawer cannot fall below zero without a recorded, authorized exception. |
| `TRANSFER_PREVIEW` | ST-CASH-01 | Preview shows source debit and destination credit without posting or creating earned revenue. |
| `SETTLEMENT_DRAFT_TO_CLOSED` | ST-CASH-01 | Reconciled close and linked transfers post once; retry returns the original close. |
