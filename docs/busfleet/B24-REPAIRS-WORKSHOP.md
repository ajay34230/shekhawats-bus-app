# B24 — Repairs, breakdowns and workshop (D26)

A defect becomes a work order, and the work order is what releases the vehicle. Source: the
`phases/B/B24.txt` card, read in full this session.

## Issue list and intake

Issue list with severity, status and bus, plus filters and search. Creating an issue captures
description, photo, time and an optional location, linked to the bus (and trip when there is one), with
a severity. When a vehicle is not roadworthy the app shows **safely stopped** guidance — stop safely,
switch on hazards, do not continue the trip, report — and never advice to keep running.

## Detail, triage and release

Issue detail shows the timeline, severity and the bus status it produced, lets an authorized user assign
a mechanic or vendor, convert the issue into a work order, record a tow and a substitution, and mark the
bus out of service. Resolution requires inspection and approval evidence; a status tap alone cannot
resolve a safety-critical defect.

## Work orders

Board and list views plus detail. A work order carries tasks, labour, parts, estimate versus actual,
invoice, warranty and downtime, with its own status lifecycle. Draft items can be added and edited;
parts are issued and returned against stock; the order is approved, closed, and reopened only with
authorization and a reason.

## Rules

| Condition | Behaviour |
|---|---|
| Issue on a running trip | Selling for that bus stops; crew sees safely-stopped guidance |
| Resolve a safety-critical issue without inspection/approval | Blocked |
| Close a work order with an unresolved safety-critical task | Blocked |
| Hide or dismiss a safety-critical alert to release the vehicle | Impossible — the alert persists until the defect is resolved (B35 rule) |
| Issue more parts than stock | Blocked unless an authorized adjustment with reason (B25) |
| Estimate/actual variance beyond the configured threshold | Flagged, approval required before close |
| Invoice total ≠ parts + labour + tax lines | Blocked |
| Downtime recorded without a reported time | Blocked |

## Financial link

Work-order cost posts to the ledger exactly once as a maintenance expense, with a single link and no
later edit (B17 guard; corrections are reversals). Warranty recovery is recorded separately and never
nets off the expense line.

## States

- Issue: `OPEN → TRIAGED → ASSIGNED → IN_REPAIR → RESOLVED | CANCELLED`. `RESOLVED` requires inspection
  and approval.
- Work order: `DRAFT → APPROVED → IN_PROGRESS → CLOSED → REOPENED (authorized)`.
- Bus status follows `R-062`: breakdown/maintenance while unresolved, back to active only through the
  resolution path.

## Downtime

Downtime is resolved time minus reported time, shown per vehicle and carried into reports; an estimated
release date is optional and labelled as an estimate.

## Task IDs

B24-01 issue list, filters and search · B24-02 create issue + safely-stopped guidance · B24-03 issue
detail timeline, severity and bus status · B24-04 assign mechanic or vendor · B24-05 convert issue to
work order · B24-06 tow and substitution record · B24-07 mark out of service · B24-08 resolve with
inspection/approval · B24-09 work-order board and list · B24-10 work-order detail: tasks, labour, parts ·
B24-11 estimate vs actual, invoice, warranty · B24-12 downtime · B24-13 status lifecycle with authorized
reopen · B24-14 safety-critical alert cannot be hidden · B24-15 export.

## Gate

Defect → repair → release chain unbroken ✓ · linked financial costs posted once ✓ · safety-critical
release cannot be achieved by hiding the alert ✓ · runtime **NOT RUN** — no emulator or device (E-009).
