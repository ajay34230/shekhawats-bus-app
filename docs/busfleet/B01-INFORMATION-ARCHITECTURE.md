# B01 — Information architecture (D03–05)

Status: document delivered; gate review pending. Source: `phases/B/B01.txt`, CONTROLLER
"NAVIGATION DECISION", `rules/D_SCREEN_SAMPLE.txt` inventory, `requirements/ROLE_MATRIX.md`.

Canonical screen IDs are stable: they are the only identifiers allowed in navigation, deep links,
alerts and reports. One canonical destination per screen — no duplicate root routes.

## 1. Owner tree (bottom tabs, left→right)

| Tab | Icon | Children (canonical IDs) |
|---|---|---|
| Home | home | `S-HOME-01` Dashboard → drill-downs reuse Finance/Trips lists (no copies) |
| Fleet | bus | `S-FLEET-01` list · `S-FLEET-02` detail · `S-FLEET-03` form · `S-FLEET-04` documents · `S-FLEET-05` maintenance · `S-FLEET-06` work order · `S-FLEET-07` fuel · `S-FLEET-08` inventory · `S-FLEET-09` tyres/batteries |
| Trips | route | `S-TRIP-01` schedule calendar · `S-TRIP-02` dispatch · `S-TRIP-03` trip list · `S-TRIP-04` trip detail/waybill · `S-TRIP-05` ticket history · `S-TRIP-06` ticket detail · `S-TRIP-07` refund · `S-TRIP-08` passenger/occupancy · `S-TRIP-09` crew roster |
| Finance | payments | `S-FIN-01` overview · `S-FIN-02` income · `S-FIN-03` expense · `S-FIN-04` cashbook · `S-FIN-05` settlement · `S-FIN-06` receivables · `S-FIN-07` payables · `S-FIN-08` reconciliation · `S-FIN-09` loans/EMI · `S-FIN-10` payroll · `S-FIN-11` reports |
| More | more | `S-STAFF-01` · `S-DEPOT-01` · `S-SAFETY-01` inspections · `S-SAFETY-02` incidents · `S-ALERTS-01` inbox · `S-SET-01` settings · `S-PRINT-01` print queue (scoped) · `S-AUDIT-01` audit log · `S-BACKUP-01` data · `S-SUPPORT-01` help |

**Canonical master data** (reachable from Trips *and* More, same ID, no second screen):
`S-STOP-01` stops · `S-ROUTE-01` route list · `S-ROUTE-02` route builder · `S-ROUTE-03` route
detail/versions · `S-FARE-01` fare matrix · `S-FARE-02` simulator · `S-FARE-03` fare import.

## 2. Conductor tree (bottom tabs)

| Tab | Icon | Children |
|---|---|---|
| Current Trip | play | `S-C-01` current trip (stage, boarding/drop, next stop, stage change) |
| Issue Ticket | ticket | `S-C-02` POS (full-screen, tabs hidden) |
| Ticket History | history | `S-TRIP-05` history (scoped to own trips) · `S-TRIP-06` detail · `S-TRIP-07` refund request |
| Settlement | cash | `S-C-04` shift close wizard |
| Settings | settings | `S-C-05` printer profiles · `S-PRINT-01` scoped print queue · own preferences only |

Pre-shift: `S-C-06` unlock → `S-C-07` shift start (crew/bus/route/fare version/float/odometer/
checklist/printer). These sit outside the tab bar and are skipped when a shift is already active.

## 3. Other roles

- **Manager**: owner tree minus `S-FIN-10` payroll, `S-FIN-09` loans, `S-SET-01` owner-only sections.
- **Accountant**: `S-FIN-01…11`, `S-AUDIT-01`, read-only Fleet/Trips.
- **Mechanic**: `S-FLEET-05`, `S-FLEET-06`, `S-FLEET-08`, `S-FLEET-09`, `S-SAFETY-01` (read assigned bus).
- **Driver**: `S-C-01` read-only current trip + own fuel/expense entry; no ticketing.
- **Inspector (read-only)** uses ticket history and detail (`S-TRIP-05` → `S-TRIP-06`) for authorized ticket lookups, inspections (`S-SAFETY-01`) for authorized inspection records, and the trip list and detail (`S-TRIP-03` → `S-TRIP-04`) for relevant trip records. Lists and search results include only records within the inspector's scope. Opening a detail from a list, QR lookup, deep link or restored session rechecks the session and record authorization. Business-record mutations and incident access are denied. B34 still needs to specify inspection detail navigation within the inspections destination. See `rules/B_NAVIGATION.txt`, line 3, and `requirements/ROLE_MATRIX.md`.

## 4. App start states

1. **Fresh install** → `S-ONB-01` welcome → language → offline setup → business/branding → operating
   defaults → tax (explicitly unconfigured) → first owner account → backup recovery offer → done.
2. **Locked** → biometric or PIN unlock → restore last context (owner: last tab; conductor: current
   trip if a shift is active, else shift start).
3. **Restored shift after reboot** → conductor lands on `S-C-01`, never on POS, with a visible
   "trip restored" note; prior stages remain locked.
4. **Normal return** → last top-level tab, remembering scroll only for the current session.

## 5. Back stack, tabs and edge cases

- Tab reselection pops that tab's stack to its root; pressing back at a tab root returns to Home
  (owner) or exits with confirmation (conductor mid-shift never exits silently).
- A dirty form blocks back/exit with Save draft / Discard / Stay; drafts survive process death.
- Alerts, search results and QR lookups open the canonical screen ID and return to their origin.
- Deep links are limited to canonical IDs and are permission-checked before render.

## 6. Screen count

The prose estimates owner 52, conductor 12, shared master data 8 and optional modules, but
those overlapping role entries do **not** establish a distinct-screen count. The explicit
navigation map currently contains **54 unique canonical IDs** (`05_SCREEN_CATALOG.csv`).
`S-PRINT-01` is a distinct durable job list/detail destination, reused from owner More,
conductor Settings, POS status and ticket detail. Printer profiles remain in `S-C-05`.
The earlier ≈78 estimate remains unsubstantiated: optional flows, nested detail/forms and
modal surfaces must be enumerated and deduplicated before a final count or B01 gate claim.

## 7. Gate checklist

| Gate clause | Draft location and remaining check |
|---|---|
| Every screen reachable via its intended role | Tab/submenu draft above; enumerate missing optional/details, then trace every ID and role path |
| No duplicate root routes | Shared master IDs are proposed; audit every actual route and deep link later |
| No forbidden links | Role trees propose restrictions; use-case enforcement and deep-link denial are not implemented |
| Exact tab names/icons/order | Tables in §1 and §2 |
| Phone and tablet | Compact bottom tabs and expanded rail/two-pane are proposed; no rendered test |
| Start states defined | §4 (fresh, locked, restored, return) |
| Back stack / reselection / unsaved | §5 |
| Alternative entries from alerts/search/records | §5 proposes canonical redirects; enumerate patterns, arguments, stale IDs and return paths |

**Status:** narrative review only. The canonical count, per-screen reachability and deep-link
contracts remain open; B01 gate is **NOT VERIFIED**. Runtime navigation tests belong to
D05/D42 and are **NOT RUN** — no emulator or device in this environment.
