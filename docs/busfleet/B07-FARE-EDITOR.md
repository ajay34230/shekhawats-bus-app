# B07 — Fare editor (D08)

`S-FARE-01` matrix · `S-FARE-02` simulator · `S-FARE-03` import.

## Fare list

Grouped by route → direction → effective date → status (draft/published/superseded). Published fares
are shown read-only with the date they took effect.

## Matrix editor

Rows = origin stops, columns = destination stops, sticky headers on both axes, horizontally
scrollable. **Accessible alternative:** a list view "Stops → fares from this stop" with the same data,
so the matrix is never the only route to a fare.

Cell states: value · zero · not-set · not-applicable (same stop, reverse-only, blocked). Not-set and
invalid cells explain themselves when tapped; a cell is edited in a bottom sheet with the currency
keyboard (integer paise).

## Categories and rules

Adult / Child / Concession / Free / Luggage / Return, chosen by tabs or picker. Rule setup supports
fixed, stage-based and distance-based pricing with minimum fare, rounding, and exceptions. Unknown
policy is **not invented**: any rule the owner has not confirmed is flagged and the editor refuses to
publish with that category enabled (links Q-02, Q-03).

## Change control

- Bulk change previews old → new → difference → affected count before saving.
- "Copy previous version" seeds a new draft.
- Import (CSV) previews rows, errors and duplicates; nothing is applied until confirmed.
- Save draft → **Publish with effective date** (authorized role) → previous version becomes superseded.
- Missing-segment checklist blocks publish while any segment in the route lacks a fare.

## Simulator (`S-FARE-02`)

Origin, destination, category, quantity → itemised result (base, minimum-fare adjustment, rounding,
total), with the fare version used stated.

## Immutability

A published version never changes. Rollback is a new version carrying the older values; tickets already
issued keep their stored fare snapshot and receipt text (B11/B13).

## Task IDs

B07-01 fare list · B07-02 matrix + accessible list · B07-03 cell sheet + cell states · B07-04
categories · B07-05 pricing rules with unconfirmed-policy guard · B07-06 bulk change preview ·
B07-07 import preview · B07-08 draft→publish gate + missing checklist · B07-09 simulator ·
B07-10 version supersede/rollback.

## Gate

Missing / zero / invalid fare states specified ✓ · historical receipt behaviour specified ✓ ·
published versions immutable ✓. Runtime verification **NOT RUN**; fare policy still open (Q-02, Q-03).
