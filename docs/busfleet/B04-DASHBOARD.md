# B04 — Owner dashboard (D37–38)

`S-HOME-01`. Every card has a defined source and a drill-through route; no invented statistics.

## Header

Business name + profile entry, alert bell with unread/critical counts (`S-ALERTS-01`), period selector
(today / this week / this month / custom range), bus chips and route chips that filter **all** cards
simultaneously. Active filter set shown as removable chips.

## Summary grid (2 columns)

| Card | Definition | Drill route |
|---|---|---|
| Revenue | Sum of posted ticket income in range, net of refunds | `S-FIN-02` filtered |
| Expense | Sum of posted expenses + fuel + maintenance in range | `S-FIN-03` filtered |
| Operating profit | Revenue − expense (excludes loan principal) | `S-FIN-11` P&L |
| Passenger count | Passengers on posted tickets | `S-TRIP-05` filtered |
| Payment breakdown | Cash / UPI pending / credit, from payment fields | `S-FIN-08` |
| Pending collections | Unpaid credit + unverified UPI | `S-FIN-06` |
| Active buses / trips | Status-derived counts | `S-FLEET-01` / `S-TRIP-03` |
| Attention items | Due service, expiring documents, cash variance | matching lists |

Below: revenue/expense line chart (tap a point → that day's `S-FIN-01`), bus and route ranking,
recent transactions list (tap → exact record).

## Behaviour

- Customise dashboard: reorder and hide **optional** cards only; mandatory cards (revenue, expense,
  attention) cannot be hidden. Long-press to drag, explicit "Restore defaults".
- Quick-add sheet: ticket, trip, income, expense, fuel, maintenance — each entry role-filtered; a role
  without permission does not see the option at all.
- Missing data renders `N/A`, never `0` or a fake trend. No sample statistics in a real business.
- Demo data lives in a separate database and is labelled; it can never mix with real records.

## Task IDs

B04-01 header + filters · B04-02 summary grid bindings · B04-03 chart + ranking · B04-04 recent
list · B04-05 customise/reorder/restore · B04-06 quick-add sheet + role filter · B04-07 N/A and
empty states · B04-08 drill-through + back returns to same filter.

## Gate

Every card/filter/alert has a route and a source definition ✓ · demo data isolated ✓ ·
no artificial statistics ✓. Runtime verification **NOT RUN**.
