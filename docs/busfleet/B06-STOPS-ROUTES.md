# B06 — Stops and routes (D07)

`S-STOP-01` stops · `S-ROUTE-01` list · `S-ROUTE-02` builder · `S-ROUTE-03` detail/versions.

## Stops

Searchable by name or alias. Form: name, name in second language (optional), boarding point flag,
coordinates (optional, never required), notes. A stop may appear in many routes; deleting a stop used
by any route version is refused — archive instead.

## Route list

Columns/chips: direction (up/down), stop count, distance, active fare version, status
(draft/active/archived). Search by name or code.

## Builder (`S-ROUTE-02`)

Name and code, ordered stop timeline, per-leg km, endpoint labels. Add stop opens the stop picker with
"create new stop" inline. Reorder by drag **and** by an accessible move up/down action (drag alone is
not accessible). Insert before/after, remove an occurrence (not the stop itself), reverse preview,
duplicate as variant, unsaved-changes warning on exit. The **same stop may occur twice** on a loop
route and both occurrences are preserved.

## Detail tabs

Stops · Fares · Schedules · Performance · Versions. Actions: archive, duplicate, reverse, create new
version (effective date), export.

## Versioning rules

| Rule | Detail |
|---|---|
| Published versions are immutable | Edit creates a new draft version |
| Effective dating | New version applies from its date; older tickets keep their snapshot |
| Comparison | Diff view shows stops/legs added, removed, reordered |
| Archive | Refused while a scheduled or active trip uses the route |

Distance is operator-entered; the app does not claim a measured geographic distance (no map service,
no network). Any auto-computed value is labelled as an estimate.

## Task IDs

B06-01 stop list/search · B06-02 stop form · B06-03 route list · B06-04 builder reorder + accessible
move · B06-05 insert/remove occurrence · B06-06 reverse/duplicate · B06-07 detail tabs ·
B06-08 version create/compare/effective date · B06-09 archive dependency checks.

## Gate

Loop (repeated stops) and reverse handled ✓ · archive dependencies blocked with the blocking record
named ✓ · no unverified geographic distance ✓. Runtime verification **NOT RUN**.
