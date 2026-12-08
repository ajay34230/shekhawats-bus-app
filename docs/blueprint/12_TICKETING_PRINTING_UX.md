# Ticketing and printing UX — B10–B14 draft

Status: blueprint synthesis, not an implemented sale, ticket renderer or printer test.
Sources: original development lines 83–91 (D11–D15), original UI/UX lines 108–114,
phase cards B10–B14 and the detailed `S-C-02` and proposed `S-PRINT-01` A–H drafts.
Q-06 printer hardware, fare/refund policies and role scope need decisions. The UI
must work offline without a configured printer.

## Conductor journey and transaction boundary

1. Unlock an assigned shift and active trip. `S-C-02` displays persisted bus, route
   direction, current boarding occurrence, scoped issued-tickets-today count and
   honest printer state. A stage change
   checks permission and stage-lock policy; an override requires actor and reason.
2. Select a valid destination in route order. Default one adult; adjust children,
   group, luggage, concession and split payment only when policy and fare versions
   support them. The breakdown shows integer-paise lines and exact total. Cash change
   is computed from allocated cash due. UPI intent return or screenshot stays pending.
3. Tap one primary action: Issue only or Issue & print. Revalidate trip, fare version,
   capacity, authorization and allocation inside a single transaction. Persist one
   stable ticket UUID, unique human serial, fare/route/crew/payment snapshots,
   passenger lines, balanced journal source, audit and print intent atomically.
   Issue only records `NOT_REQUESTED`; it never dispatches a printer. Requested print
   creates a durable queued job. Repeated tap/restart retry with the same request key
   returns the prior ticket. A database failure leaves no partial sale or phantom serial.
4. Show the persisted serial, fare, count, actual payment and print state. A printer
   error never reverses the saved ticket. Next-sale reset follows policy; retaining
   destination requires opt-in. Reprint or PDF fallback opens the saved ticket/queue,
   never the Issue action. Routine sale target is ≤3 taps after trip setup, measured
   on a real device; it is not asserted here.

| State | Visible action and recovery | Data effect |
|---|---|---|
| Missing fare, closed trip, no capacity or scope | Inline reason; Back and local Help remain; no enabled Issue | No ticket, journal, occupancy or queued output |
| Commit pending or result uncertain | Disable repeat; lookup original request key before new sale | No second serial from the same key |
| Commit failed/database full | Name failure, retain draft/key and safe retry | Transaction rolls back entirely |
| Saved ticket, printer absent/denied/disconnected | Open saved detail, configure printer or share real PDF | Sale remains saved; no claimed paper output |
| Unknown print delivery | Explicit audited COPY decision with duplicate-paper warning | Same ticket serial; no second sale or revenue |
| Unauthorized direct route/use-case | Safe role root and explanation | No data exposure or mutation |

## Digital ticket and document layout

`S-TRIP-06` detail has Receipt, Payment, Print history and Corrections sections.
The immutable receipt snapshot includes business name/address/optional logo; serial
and local issue ID; origin, destination, boarding/drop occurrences, journey/issue
time and business date; bus, trip and conductor identifier allowed by policy; fare
version, passenger category/quantity/unit/line total, discount/tax only if configured,
grand total and payment status. Footer uses configured historical text and a truthful
QR label. Do not put passenger name/phone, merchant secrets or payment credentials
in QR. Without a designed cryptographic scheme, the opaque ID supports only lookup
in this device's local records; unknown means **not locally verifiable**, never fake.

The same saved data plus renderer version drives on-screen, image, PDF and thermal
rendering, so later branding/fare edits cannot silently rewrite old tickets. Present
legible previews at 58 mm, 80 mm and A4. Wrap long route/stop/business/footer text,
preserve amount columns, ₹ values, Hindi glyphs and QR quiet zone. A4 repeats context
if paginated. PDF/image share is user initiated with an Android recipient and scoped
content URI; no claim that a third-party app sends while offline. The download/share
action reports actual file generation, failure and cancellation. Print history shows
every attempt, status, device identity and COPY marker. Amended receipts link to the
immutable original and correction, and are visibly labelled amendment.

Offline lookup accepts manual serial even if camera permission is denied. Camera scan
requests permission with rationale; torch appears only on capable devices. A lookup
checks role and record scope before revealing details. No optional personal data is
placed in notifications or lock-screen previews.

## Printer profiles, durable queue and recovery

`S-C-05` shows supported adapter/profile, pairing and actual connection state,
scan/add with Android-version permission rationale, test page, width/density,
font/logo, default printer, auto-print preference and diagnostics. Classic SPP is
separate from supported BLE/vendor, USB and network adapters. The selected Q-06
device determines real commands and acknowledgement capability; hide unsupported
feed, cutter, battery and paper indicators. Hindi bitmap fallback is a capability
test, not an assumption. A test page is not a sold ticket.

Proposed `S-PRINT-01` displays durable job, ticket serial, time, status, attempt count
and exact error. Dispatch is off the main thread with a single writer and a persisted
start marker before output. A byte-write success can mean `sent`, not proof of paper.
Only a supported physical-output signal can yield `confirmed`; otherwise unknown
delivery stays `unknown`. A process crash with in-flight output and no proof of
no-output resumes as unknown and is not automatically replayed. A proven pre-send
no-output failure can safely retry the same job; zero reported bytes alone is not
sufficient proof. `queued` unsent can be cancelled with audit; a dispatch/cancel race
has one winner. An unknown or confirmed ticket is printed again only through an
explicit audited COPY job with the original serial and no financial mutation.

Paper out, disconnect, permission denial and no profile have separate error sheets
showing saved serial and safe next action. PDF share is offered only when an actual
renderer and share target exist. Profile removal cannot delete job history. Printer
hardware and adapter behavior remain unverified; never mark a physical test passed
from a fake transport or emulator.

## History and corrections

`S-TRIP-05` supports scoped serial search and date/bus/route/conductor/payment/ticket
status filters; business-date grouping and totals reconcile to journal effects.
`S-TRIP-07` previews original and eligible remaining amount, selected passenger lines,
refund method, seat-segment effect, reason and authorized approver. Refund approval
may create a liability; money leaves cash only when actual disbursement is recorded.
Partial/full/repeated refunds must not exceed the policy-allowed remaining value or
the applicable net collected amount; credit/pending allocations need separate
adjustment instead of a fictitious cash refund. Original
ticket and fare snapshot remain immutable. Closed-trip correction needs elevated
permission, linkage and audit; bulk void is not a convenience action. A correction
prints/shares a labelled amended receipt. A lost paper ticket uses COPY reprint and
does not issue a new sale.

## Planned verification (not run)

| ID | Setup / action | Expected result |
|---|---|---|
| TKT-01 | Common cash sale offline, one adult | ≤3 measured taps from ready POS; one serial, ticket and balanced journal |
| TKT-02 | Child/group/free/discount/split and missing segment fare | Exact lines and allocation or blocked Issue with reason; no invented fare |
| TKT-03 | Double tap, concurrent requests, restart, rollover | Same request key once; distinct keys unique serial/capacity; no sequence reuse |
| TKT-04 | Database rollback, full storage, interrupted commit | No half ticket/journal/print job; safe request-key lookup/retry |
| TKT-05 | Issue only with no printer | Saved receipt and `NOT_REQUESTED`; no transport command |
| TKT-06 | PDF/image 58/80/A4, Hindi, long names/footer | Legible wraps, exact amounts, readable QR, opens/shares actual file |
| TKT-07 | Scan known/unknown and camera denial | Scoped local lookup or truthful not-locally-verifiable result; manual serial works |
| TKT-08 | Paper out/disconnect/permission/no profile | Saved sale; distinct guidance and truthful failed/unknown job |
| TKT-09 | Crash before/after first device command, uncertain output | No auto duplicate; explicit audited COPY with original serial; revenue unchanged |
| TKT-10 | Supported device physical acknowledgement versus byte write only | Confirmed only on proven output; write alone never marked physically printed |
| TKT-11 | Partial, repeated, full refund and closed trip | Eligible cap enforced, permission/audit/link, pending vs disbursed and seat release once |
| TKT-12 | Unauthorized role/deep link, 200% text, Hindi, TalkBack, rotation | No scope leak; fields, status, fallback and Back reachable |
| TKT-13 | 100 prints/reprints on actual chosen 58/80mm hardware | Record model, firmware, paper, Hindi, reconnect and observed output; pending Q-06/device |

Before a blueprint gate: map every action/field to canonical screen, role, state and
test IDs; produce real wireframes; resolve printer hardware and owner policies; test
Room transactions, emulator permissions, PDF output and actual hardware. The
`S-PRINT-01` route and registries are still proposed. This file does not close B10–B14.
