# B15 — Finance ledger and overview (D17, D23)

`S-FIN-01` overview · `S-FIN-04` accounts/journal.

## Overview

Period and context chips (bus, route, depot). Metrics, each with a written definition available from a
help affordance:

gross revenue · discount − · refund − · **net revenue** · tax liability (only if configured, else
"not configured") · confirmed collection · pending/credit · expense · **operating profit** ·
overhead and interest (shown separately so loan principal never inflates profit) · cash balance ·
unallocated costs (never silently distributed).

Cash and accrual views are separate screens/toggles, never mixed into one number.

## Ledger model

One canonical ledger. Every entry is double-entry with balanced debit/credit lines, a source reference
(ticket, expense, settlement, payroll, loan), status (draft / posted / reversed), actor and timestamp.
Money is integer paise everywhere; no float, ever.

| Action | Rule |
|---|---|
| Edit draft | Allowed, audited |
| Delete draft | Allowed |
| Post | Once; creates immutable lines |
| Edit posted | Not offered |
| Reverse posted | New reversal entry with reason + approval; original visible |

## Drill-down

Every displayed value links to its source records and back to the same filter. Opening a detail must
not create or duplicate a ledger entry — navigation is read-only.

## Period boundaries

Business day start (Q-04) determines which date a late-night entry belongs to; period totals use the
business date, and the boundary is shown in the header when a range crosses it.

## Task IDs

B15-01 overview metrics + definitions · B15-02 cash vs accrual separation · B15-03 account list
· B15-04 journal list + filters · B15-05 entry detail (balanced lines, source, audit) ·
B15-06 draft edit/delete · B15-07 post once · B15-08 reversal with reason/approval ·
B15-09 drill-down without duplication · B15-10 period/business-date boundaries · B15-11 reconciliation
test mapping.

## Gate

All money definitions ✓ · integer paise ✓ · period boundaries ✓ · reconciliation test mapped
(ledger sum = posted source documents) ✓. Reconciliation itself is **NOT RUN** — no implementation yet.
