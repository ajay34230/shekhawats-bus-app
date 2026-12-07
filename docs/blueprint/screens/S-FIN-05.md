# S-FIN-05 — cash settlement detail (A–H draft)

Status: **BLUEPRINT DRAFT, NOT IMPLEMENTED OR TESTED**. Sources: original development
prompt lines 103 and 184; original UI/UX prompt line 124 and screen template lines 51–58;
B18; `DEVATOM-103-01…16`; `REVIEW-UIREF-124-01…27`; role matrix. Monetary fields are
integer paise. The D20 independent expected ledger is in `FINANCIAL_FIXTURE.json`.
This contract does not sign off B18 or replace the conductor close wizard `S-C-04`.

## A. Identity and scope

An owner, manager or granted accountant reviews a scoped shift settlement and its
linked drawer transactions. The conductor enters own physical count and sees own
shift summary through `S-C-04`; the conductor cannot approve a variance, post a
manager's transfer or reopen a closed settlement here. A manager with appropriate
depot scope approves a nonzero variance as a distinct actor from its submitter.
The role matrix grants owner full access; exact alternate approval policy, exception
thresholds and bank-clearing workflow remain owner questions. Any deep link or restored
page rechecks session, role, depot, shift, drawer and record scope in the use case.

## B. Entry and exit

Finance → Cashbook `S-FIN-04` → settlement detail `S-FIN-05`; manager's approval inbox
and a scoped alert may deep-link to this same canonical ID with `shiftId` and optional
`settlementId` UUIDs. An accountant follows a read/finance link under granted scope.
An authorized conductor's own close path remains `S-C-04`, which can link a read-only
summary to this detail only if an explicit conductor detail permission is defined.
Invalid, stale, foreign or archived IDs show an actionable denial or not-found state
without revealing other drawer data. Back returns to the caller with filter/scroll
restored. A closing draft restores after process death; Back when dirty offers Keep
editing, Save draft, or Discard. A closed record opens as immutable history. Locked
session routes to unlock, then revalidates the record; no duplicate Finance root.

## C. Layout contract

| Region | Phone portrait | Tablet/landscape |
|---|---|---|
| Top inset/app bar | Back left; shift ID, bus and business date title; status pill and overflow right | List/period filter in left pane, scoped detail in right; one canonical record |
| Context summary | Conductor, shift, drawer, opening float and current close state; names/status not color-only | Summary stays above scroll; role scope visible |
| Main scroll | Ordered expected-cash terms, actual count/denominations, variance, outstanding, linked ledger and transfer history | Terms and ledger may use two columns with accessible linear reading order; equivalent table |
| Bottom sticky action | Save draft / Request manager approval or authorized Close; locked-history action is Print/Share receipt | Does not cover the last term, IME field or system navigation inset |

The main content has one vertical scroll owner. A denomination editor may use a sheet,
not a nested vertical scroller. At 200% text and in Hindi, amount labels wrap with
right-aligned tabular amounts in a separate line when needed. Amounts and action targets
remain at least 48dp high. No fixed-height cash row, no view clipped by keyboard.

## D. Ordered elements and fields

All labels need resource-backed English/Hindi keys and a verified spoken name; the
keys and precise typography values are still pending B02/B13 review.

| ID | Element/placement | Condition, value source and semantic value |
|---|---|---|
| F05-01 | Back and record title / top left | Caller route and scoped shift ID; Back remains available on permission change. |
| F05-02 | Status pill / top right | Draft, approval pending, closed or reopened from persisted settlement; icon + text + status description. |
| F05-03 | Shift context / top | Assigned bus, route, crew, business date and drawer from immutable/open shift record; no unrelated payroll. |
| F05-04 | Opening float / first term | Recorded opening drawer amount; never silently recomputed from a later setting. |
| F05-05 | Cash receipts / next term | Confirmed cash ticket plus other cash income, source-linked; pending UPI/credit excluded. |
| F05-06 | Cash refunds / next term | Actually disbursed cash refunds only; pending refund obligation separate. |
| F05-07 | Cash paid expenses / next term | Paid cash fuel/other expense; credit bills excluded from drawer. |
| F05-08 | Cash-in and cash-out / next terms | Directional source/destination account transfer IDs; bank deposit leaves drawer and enters unverified bank clearing. |
| F05-09 | Expected cash / emphasized summary | F05-04 + F05-05 + incoming transfer − F05-06 − F05-07 − outgoing transfer, integer paise. |
| F05-10 | Actual counted cash / labeled amount input | Required before close; bounded nonnegative integer paise, explicit empty state. |
| F05-11 | Denominations / optional sheet | Structured note count by denomination; computed sum can fill count only after user confirms. |
| F05-12 | Difference / summary | Actual minus expected: positive Excess, negative Shortage, zero Balanced; text and icon, not color alone. |
| F05-13 | Variance reason / field | Required if difference nonzero; bounded text and audit source; no secret credentials. |
| F05-14 | Approval identity / state | Manager actor, amount, reason, timestamp and decision; only actual persisted approval can unlock close. |
| F05-15 | Outstanding with conductor / linked summary | Source-linked amount not hidden by closing/archiving; owner and authorized role scope. |
| F05-16 | Drawer movement / action | Typed destination cash drawer or bank clearing, exact amount, source and no-negative check. |
| F05-17 | Movement preview / confirmation | Shows both balances and unchanged revenue/profit before posting; no bank-verified claim. |
| F05-18 | Transaction ledger/history / main | Ordered source IDs and prior close/reopen/approval/transfer events; no mutation on row open. |
| F05-19 | Sticky primary action / bottom | Save draft, request approval, close or immutable-history receipt according to state/role. |
| F05-20 | Inline error/retry / near failed term | Specific invalid field, permission/insufficient drawer/database error; retry uses same key. |
| F05-21 | Approve variance / manager action | Distinct authorized manager and matching immutable variance snapshot; deny self-approval or changed count. |
| F05-22 | Reject variance / manager action | Scoped manager records reason and returns request to editable draft; original request remains in history. |

## E. State behavior and transaction boundary

Load from persisted shift and transaction links, never from a display-only total. The
expected cash calculation is directional. A transfer has balanced source and
destination account movements and no revenue line. The transfer use case validates
typed destination, positive amount, different accounts, source balance and actor
scope atomically; it refuses negative source drawer unless an explicit, documented
authorized exception policy exists. Bank deposit uses a bank-clearing account until
independent bank verification, not a confirmed bank balance.

`SaveSettlementDraft` stores count, optional denominations and reason, with revision
and no posted ledger change. `RequestVarianceApproval` persists a snapshot of
expected/count/variance and reason. A distinct scoped manager's `ApproveVariance`
records actor, amount, reason and time; editing the count/terms invalidates the
approval. `CloseSettlement` rechecks source version, manager decision if variance
is nonzero, required waybill/shift fields and account balance, then commits close,
waybill/source links and only an explicitly unposted movement once by unique source
ID with an idempotency key. Previously posted deposits/transfers are referenced,
never reposted during close. If denomination entries are supplied, their computed
sum must match the entered physical count or the user explicitly discards the
denomination breakdown before request/close; do not silently prefer one value.
Repeated close returns the saved close, not a second journal. A closed record cannot
be edited or reclosed. Elevated `ReopenSettlement` requires reason and permission,
appends history and linked reversals where needed without modifying prior posted lines.

Preview is read-only. A transfer, bank deposit, handover receipt print and settlement
close are independent persisted operations with separate request keys. Handover
receipt failure/unknown delivery does not repeat the transfer; a reprint retains
transfer ID and is marked COPY. An interrupted close first looks up the persisted
request key and restores draft if absent. An offline device reopens the saved state
without inventing bank verification, UPI confirmation or printer success.

## F. Action applicability

| Action | Scope / result / N/A reason |
|---|---|
| View, search, filter, sort, reset | View scoped settlement and linked ledger; source/date filters and stable sort in ledger; Reset restores scoped defaults, never clears a financial record. |
| Create/add, edit, save, cancel | Count/denomination/reason in an unclosed draft; Save draft writes only draft. Cancel exits to caller with explicit dirty-form choice. Opening float originates at shift start and is immutable here. |
| Deposit/transfer/pay | Authorized cash movement with typed destination and preview; posting moves asset value once, not income. Bank verification is separate from recording deposit. |
| Approve/reject | Explicit F05-21/F05-22 controls for a scoped manager distinct from submitter; rejection records reason and returns to draft. Changed count/terms invalidate approval. No self-approval, and direct invocation is denied without scope. |
| Close/reopen/lock | Authorized close locks record. Elevated reopen appends event and correction plan; no in-place financial rewrite. |
| Print/reprint/share/export | Saved settlement/handover receipt uses durable job/status; reprint is COPY; PDF/CSV or Sharesheet only with record scope, private temp file and explicit user action. Printing/exporting has no balance effect. |
| Retry | Same request key for possibly committed close/transfer; lookup before another request, no duplicate movement. |
| Delete/archive/restore/duplicate/void/refund/reverse | N/A on this screen for posted settlement; reversal is a separately authorized linked correction workflow. Draft discard removes only unsaved input. |
| Hide/pin/favorite/reorder/reminder/snooze/bulk | N/A for settlement records; reminders and notification state belong to linked inbox, not cash posting. |

Overflow in order: View history, Print/Share/Export, Reopen (only elevated closed
record), Help. Financial correction is separated and named with reason; no misleading
Delete command. If not permitted, an action is absent and a direct invocation is
still denied at the use case. Conductor own count stays in `S-C-04`.

## G. Feedback and motion

Count and variance update immediately from local data without fake animation.
Saving/closing shows a pressed and busy state and blocks duplicate tap, then reports
actual persisted revision/close ID. Print queued follows durable job persistence;
sent follows a transport attempt; confirmed requires supported adapter acknowledgement.
Unknown or failed follows actual evidence. An inline error
keeps the count, source terms and sticky action reachable. A reduced-motion or
animation-disabled setting uses instant state changes or brief opacity; no bouncing
money, flashing variance or celebratory animation. Announce status once to TalkBack,
restore focus after a sheet/dialog, and never announce a pending bank deposit as paid.

## H. Planned acceptance (no test run)

| ID | Input/action | Expected UI and persisted state |
|---|---|---|
| SET-01 | Source fixture: float ₹200, cash fares ₹1,000, other cash ₹100, cash refund ₹50, cash fuel ₹400, bank deposit ₹500; counted ₹350 | Expected ₹350, variance zero; pending UPI ₹300 and maintenance credit ₹150 excluded from drawer; independent trial balance totals ₹1,750 per side and profit ₹800. |
| SET-02 | Transfer ₹10 from another drawer into conductor drawer | Destination expected ₹360, source down ₹10, combined assets and revenue unchanged; repeat key does not move again. |
| SET-03 | Deposit from source to same account, negative amount, or amount above available cash | Explicit refusal; no drawer, bank-clearing, revenue or audit-post effect (denied attempt can be logged separately). |
| SET-04 | Submit nonzero shortage/excess without reason or manager decision | Close blocked; count and draft retained, no posted change. |
| SET-05 | Scoped manager approves a variance with actor/time/reason; submitter edits count afterward | Approval invalidated; second review required; self-approval and out-of-scope deep link denied. |
| SET-06 | Two close taps or process death during close, then same-key retry | Exactly one closed settlement, waybill/source link and posting; restore shows actual closed or draft state. |
| SET-07 | Owner/manager reopens with reason after close | Prior close remains visible; linked correction/reversal once, no original journal mutation. |
| SET-08 | Printer disconnect/uncertain receipt delivery; operator reprints | Transfer unchanged; failed/unknown status truthful; COPY with original ID, not duplicate deposit. |
| SET-09 | Offline restart, Hindi/English, 200% font, TalkBack, landscape/tablet | Values/labels/action reachable, focus logical, no phantom bank verification; layout keeps sticky action clear of IME. |
| SET-10 | Conductor/driver/inspector/accountant without requisite scope invokes close/approve/transfer via deep link or use case | Denied with no posted change; conductor may count own shift through `S-C-04` only. |
| SET-11 | Enter denomination counts totaling ₹340 but physical count ₹350 | Block request/close with mismatch; user corrects breakdown or explicitly discards it, with no financial posting. |
| SET-12 | Post ₹500 deposit, then close and retry close | Close references the existing transfer ID; exactly one ₹500 cash-out and matching clearing debit in all journal/source records. |

These are target scripts. Owner policies on variance exceptions, allowed deposit roles,
cash exception threshold, print hardware and business-day cutoff are unresolved.
Exact localization keys, per-control translation and final wireframe are pending;
the B18 gate and all runtime/Android/printer tests remain **NOT VERIFIED**.
