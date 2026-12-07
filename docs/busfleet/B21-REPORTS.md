# B21 — Profit and reports (D23, D38)

`S-FIN-11` reports hub.

## Hub

Groups: Finance · Operations · Fleet · Staff · Commercial. Saved presets, date range (day / week / month /
quarter / half / year / custom / financial year / business day), compare period, filters: bus, route,
segment, trip, depot, conductor, category, payment method.

Every report displays its **definition** (what is counted, from which source, over which dates) so a
number can be defended. Chart plus an accessible table of the same data. Totals include an explicit
"unallocated" line rather than silently distributing unknown costs.

## Behaviour

Drill from any row to the exact entries. Sort, export PDF/CSV, print/share, save preset, remove preset,
reset filters. Missing data shows `N/A`, never a zero that looks like a real measurement.

## Key formulas (documented, not assumed)

| Metric | Formula |
|---|---|
| Route revenue | Posted ticket income attributed to that route, net of refunds |
| Cost per km | (Fuel + maintenance + tyres + allocated expenses) ÷ km run |
| Revenue per km | Net route revenue ÷ km run |
| Operating profit | Net revenue − operating expenses (excludes loan principal and interest split) |
| Utilisation | Trips operated ÷ trips scheduled |
| Load factor | Passengers ÷ (trips × seat capacity) |

Allocation policy for shared costs is an explicit choice; if none is chosen the cost stays unallocated.

## Boundary behaviour

Zero baseline on charts (no truncation that exaggerates change); periods spanning the business-day
cutoff are split and labelled.

## Task IDs

B21-01 hub groups + presets · B21-02 ranges incl. financial year (Q-07) · B21-03 filters · B21-04 report
definition display · B21-05 chart + accessible table · B21-06 drill-to-entries · B21-07 formulas ·
B21-08 unallocated line · B21-09 export/print/share · B21-10 N/A and zero-baseline behaviour.

## Gate

Formula/source mapping, boundary dates, zero baseline, reconciliation and export
behavior have a draft in `docs/blueprint/11_REPORTS_AND_ACCOUNTING_UX.md`. Owner
policies, actual Room/journal mappings, accessibility and boundary/runtime tests are
unverified. B21 **OPEN**; no report or export runtime test has run.
