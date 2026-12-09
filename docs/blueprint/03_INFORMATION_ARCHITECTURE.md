# Information architecture — canonical navigation draft

Source: [`B01-INFORMATION-ARCHITECTURE.md`](../busfleet/B01-INFORMATION-ARCHITECTURE.md),
`requirements/spec/blocks/CONTROLLER.txt` navigation decision and
`requirements/spec/blocks/rules/B_NAVIGATION.txt`. The B01 document is the current navigation
source. Its 66 currently inventoried canonical IDs, including 12 B03 setup/login destinations, are listed in `05_SCREEN_CATALOG.csv`;
the B00 count of about 78 remains an estimate. The difference must be reconciled before the
B01 gate. Neither the IDs nor this document imply any app screen exists yet.

## Role routes

- Owner: Home, Fleet, Trips, Finance, More, with one canonical nested destination per entity.
  Routes, stops and fares are reachable from multiple entries but share the same screen ID.
- Conductor: Current Trip, Issue Ticket, Ticket History, Settlement, Settings. POS is full
  screen. Shift unlock and start are outside the tab bar. The scoped durable print queue
  is `S-PRINT-01`, reached from printer settings, POS status or saved ticket detail;
  printer profile administration stays in `S-C-05`.
- Manager, accountant, mechanic and driver use role-scoped subsets of these destinations.
  Inspectors have read-only, authorized ticket/inspection/trip lookups; every list, detail,
  QR lookup and deep link rechecks record scope. Inspection detail navigation needs B34 design.
- Reserved seats, passes, parcels/charters, depots/agents and payroll must be hidden while
  their module flag or owner policy is off; enabling them requires a complete screen contract
  and role authorization, not merely a visible menu item.

## Entry and back behavior

Fresh install enters onboarding; locked sessions enter unlock. On restart with an active
conductor shift, restore the current trip context with explicit status and no automatic sale.
Deep links resolve to a canonical ID and validate both session and record scope before data
access. A result launched from search, alerts or QR lookup returns to its caller. Reselecting
a tab returns to its root; nested forms prompt Save draft, Discard or Continue editing when
dirty. Back from active POS must not silently close a shift. Wide layouts substitute a rail
and optional detail pane for the compact bottom navigation, never show both global controls.

## Design work still required

Specify every deep-link pattern and argument type, including invalid or stale IDs and locked
sessions. Reconcile the 66 inventoried IDs and remaining source flows with the estimated 78 distinct screens and identify
sheets/dialogs/optional variants. For each, assign exact role scope, feature flag, primary
action and data dependencies; populate the catalog, screen A–H contract, action and field
registries and offline/large-font test IDs. B01's narrative claims are not runtime evidence.
