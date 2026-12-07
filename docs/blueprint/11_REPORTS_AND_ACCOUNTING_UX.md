# Reports and accounting UX — B15–B21 draft

Status: blueprint draft, not an implemented report or a passed B21 gate. Source phase
cards B15–B21 (D17–D23, D38–D39), original development prompt lines 103–109 and 140–143
and original UI/UX B21 line 128. Source names below describe required
domain records, not existing Room table names. Q-07 business-day/fiscal-year policy,
allocation policy and authorization are unresolved; no financial report has run on
the Android application.

## Navigation and confidentiality

`S-FIN-01` overview opens `S-FIN-11` reports hub. Finance, Operations, Fleet, Staff
and Commercial groups each expose only reports authorized for the current role and
record scope. `S-FIN-04` ledger and exact ticket, trip, expense, fuel, payroll, loan
or settlement detail are drill targets. A conductor sees assigned trip/shift totals
only; no fleet payroll, party balance or other drawer. An accountant sees permitted
finance scope; manager and owner scope follows the role matrix and use-case check.
Deep links, exports and saved presets recheck scope at execution time. Display and
export redact passenger contact and staff personal fields unless expressly required
and authorized. Android share intent is user initiated; exported files use the
configured secure document flow and disclose the period/scope before sharing.

## KPI definitions and source mapping

All money uses integer paise and all counts/km use validated units. Posted journal
sources and immutable source snapshots are authoritative. Draft, voided-before-post,
unknown print status and duplicate retries do not generate a second recognized sale.
An approved refund/correction is a linked financial event in the selected accounting
period, never an edit to an old ticket row. Pending UPI/credit is receivable or pending
collection, not cash. The dashboard labels accrual and cash collection separately.

| KPI | Definition and source record | Boundary / disclosure |
|---|---|---|
| Gross ticket income | Sum posted ticket fare lines before discounts and refunds from issued ticket snapshots / journal references | Include only active authorized records; preserve original route, bus, trip and fare version |
| Discount | Sum posted ticket concessions/discount lines | Do not count as cash outflow a second time |
| Refunds and corrections | Linked posted reversal/refund journal effect, net of any subsequent correction | Display approved liability separately from actual disbursement; never silently remove source sale |
| Net ticket revenue | Gross income minus discounts minus recognized refunds/corrections, with any configured tax treatment stated | If tax is configured, show tax liability separately and define whether sales figures are tax inclusive |
| Confirmed customer collection | Posted verified cash and independently confirmed digital receipts, net of customer refunds/reversals actually disbursed | Operating payouts affect cash balance separately; collection does not equal earned revenue when credit or pending UPI exists |
| Pending / credit | Open ticket/payment allocation balances less actual confirmations | Never render as confirmed cash or a paid badge |
| Operating expense | Posted fuel, maintenance, payroll and other operating expense journal lines, net of linked reversals | Loan principal is balance-sheet movement; financing interest shown separately |
| Operating profit | Recognized operating revenue minus recognized operating expense for the same period and chosen scope | Separate financing interest, tax and nonoperating items; do not subtract a loan principal |
| Cash balance | Opening balance plus posted cash receipts and incoming transfers minus posted payouts and outgoing transfers, by actual drawer/account | A settlement is a transfer, not new revenue; an unverified bank deposit stays in transit/pending reconciliation rather than confirmed bank balance |
| Route revenue | Net posted ticket revenue attributed to the original route/trip snapshot | Refund follows its original source attribution; no retroactive route remap |
| Route expense | Directly attributed operating cost plus only costs allocated under an explicitly named, versioned policy | Unattributed shared cost stays on an unallocated line |
| Route operating profit | Route net revenue minus attributable route operating expense | Clearly label partial profit if unallocated cost remains |
| Cost / km; revenue / km | Attributable operating expense or net route revenue divided by valid operated km | Zero, missing, reset or unverified odometer gives N/A with reason |
| Utilization | Operated scheduled trips divided by eligible scheduled trips | Zero eligible trips gives N/A; cancelled trips and coverage rules shown |
| Load factor | Sum of occupied passenger-segments divided by sum of offered seat-segments across operated route segments | Requires per-segment capacity and occupancy; a whole-trip passenger count or fleet average is insufficient |
| Passenger-km / available seat-km | Sum passengers carried on each verified segment × that segment's km; sum offered seats × operated segment km | Distance-weighted load factor is their ratio only with reliable boarding/alighting and capacity; standing riders shown separately or denominator policy explicit |
| Break-even estimate | Documented fixed operating cost divided by contribution per chosen service unit (unit revenue minus variable cost), with source period and allocation stated | N/A when contribution is zero/negative or costs cannot be classified; label estimate, never audited profit |

Every KPI help/detail view shows formula, included statuses, source entity types,
date key, exclusion rules, scope, allocation policy version and last data refresh.
Money totals must reconcile to the same posted journal filters, with timing/rounding
differences displayed as named lines rather than silently hidden. Some operational
counts come from trip/ticket records and are not journal amounts.

## Periods, filters and comparisons

Hub date choices: business day, week, calendar month, quarter, half-year, year,
custom range and configured financial year. State the timezone and configured
business-day cutoff in the header. Query the persisted business-date key and its
timezone/cutoff policy version for recognized historical events; do not recompute
their business date using today's changed setting. Date boundaries for a new event
use a half-open instant interval under that event's policy snapshot. Retain original
instant and business-date key, including overnight shifts and timezone changes.
Q-07 must settle the fiscal-year start and cutoff before a report is marked final.

Filters: bus, route/version, ordered segment, trip, depot, conductor, category and
payment method/status, intersected with permission scope. A payment-method filter
on revenue must use allocation snapshots and disclose split payments, so a split
ticket is not counted twice. Filter chips show active values and `Reset` restores
the authorized default, never deletes a preset. Sort controls label metric and
direction; stable ties use ID. A comparison period uses the same duration and filter
definition, but display a warning if source coverage/policy changed. A zero prior
baseline shows absolute difference with percent change N/A, not infinity. Charts
start at a truthful zero where quantitative bar height implies magnitude and expose
the exact same rows in an accessible table. Missing data is N/A with reason; a real
measured zero remains 0.

## Report interaction contract

| Action | Guard, effect and recovery |
|---|---|
| Open group/report | Load local snapshot in background; empty state names period and filters; error offers safe retry without posting |
| Drill row/point/KPI | Open exact authorized source list, then source detail with Back restoring filters and scroll; no ledger mutation |
| Save preset | Validate unique user-scoped name and allowed filters; store definition/version, not static totals; future opening rechecks permissions |
| Rename/remove preset | Confirmation for removal; affect preference only, never accounting history; default/system presets cannot be silently deleted |
| Compare period | Use the same KPI definition and policy version or label incompatibility; never merge unknown values into zero |
| Export CSV/PDF | Recompute from the same versioned query/snapshot; include title, definition, dates, timezone, scope, applied filters, generated-at, totals, N/A and policy version; safe failure leaves no success claim |
| Print/share | User-triggered real document output; printer unknown remains unknown and retry follows B12 COPY rules; Android share target chosen by user |
| Reset filters | Restore authorized defaults and visible rows; no mutation of posted records |

CSV uses escaped values and spreadsheet formula-injection protection on user text;
PDF table pagination preserves headers and totals. Exports must not include hidden
out-of-scope rows, even if a preset was saved under broader permissions. Large local
datasets use paging/aggregation with cancellable progress and no main-thread scan.
The precise export format, filename retention and secure storage are to be validated
in B37/B38 and Android tests, not assumed working here.

## Reconciliation and example boundaries

For each period/scope, compare report posted revenue/expense by source reference to
the journal accounts; expose missing source, unbalanced entry, duplicate source,
unallocated cost and unmatched settlement as exceptions. A refund approval and cash
disbursement have distinct events; cash movement occurs only on actual payout. A
drawer-to-bank deposit moves balances without changing operating profit. A loan
repayment separates principal from interest. An unverified UPI ticket may contribute
to earned revenue under the chosen recognition rule but not confirmed collection.
The existing `FINANCIAL_FIXTURE.json` is a design oracle: eight balanced entries,
cash ₹350, pending UPI ₹300 and operating profit ₹800. It does not prove a Room
query or report UI result.

## Planned verification (not run)

| ID | Scenario | Expected result |
|---|---|---|
| REP-01 | Sale, discount, reversal/refund and period crossing | Gross, discount, refund and net reconcile to linked posted sources once |
| REP-02 | Pending UPI, credit, split allocation, later independent confirmation | Revenue and collections are separately labelled; payment filter never double-counts ticket |
| REP-03 | Fuel/maintenance shared cost with no allocation policy | Explicit unallocated cost; route partial profit disclosed, no invented share |
| REP-04 | Versioned allocation policy selected, then changed | Historical report identifies policy version and remains reproducible |
| REP-05 | Zero/missing/reset km and zero scheduled trips | Ratios/utilization N/A with reasons; actual measured zero remains 0 |
| REP-06 | Overnight business day, leap day, quarter and fiscal-year boundary | Correct half-open periods, timezone/cutoff label, no missing/duplicate event |
| REP-07 | Zero comparison baseline and mismatched coverage | Absolute delta; percent N/A; warning for incompatible periods |
| REP-08 | Drill, rotate, Back, reset, reopen preset | Exact source records, same filter/scroll, authorized default restored |
| REP-09 | Scope revoked after preset saved; deep link and export attempted | Query/use case denies unauthorized rows; no sensitive file emitted |
| REP-10 | CSV/PDF with user-entered formula text, Hindi, large values and N/A | Escaped spreadsheet-safe CSV; legible paged PDF and equal accessible table |
| REP-11 | Settlement deposit and loan principal/interest | Transfer/principal never inflate revenue or operating expense; interest separate |
| REP-12 | Database/export failure, no internet and 200k synthetic tickets | Honest error/progress, no success claim or partial leaked export; measured latency recorded |
| REP-13 | Cutoff/timezone setting changes after posting | Historical event stays in its stored business date; new policy version and comparison caveat visible |
| REP-14 | Missing boarding/alighting, standing riders and break-even with nonpositive contribution | Distance-weighted ratios and break-even N/A or clearly estimated; standing riders separate, no false exact load |

Before B21 signoff: review each formula with owner policy, map actual Room entities and
journal account IDs, register each report screen/action/field, run boundary and
reconciliation tests on implementation, inspect both themes/Hindi/TalkBack, and verify
PDF/CSV artifacts. This document is a scoped design artifact only.
