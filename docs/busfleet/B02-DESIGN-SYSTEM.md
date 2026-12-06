# B02 — Design system (D03, D40)

Tokens + component library. Every later screen must consume these tokens; no ad-hoc colours, sizes
or durations. Read window began mid-card, so the métail of the clause is what is reproduced here.

## 1. Colour tokens (integer-free, no meaning inferred)

| Token | Light | Dark | Use |
|---|---|---|---|
| `surface` | `#FFFFFF` | `#121417` | page |
| `surfaceVariant` | `#F3F4F6` | `#1C1F24` | cards, sheets |
| `outline` | `#D5D8DE` | `#33383F` | dividers, borders |
| `onSurface` | `#14171C` | `#E8EAEE` | body text |
| `onSurfaceVariant` | `#5A6068` | `#A5ACB6` | secondary |
| `primary` | `#0B5FFF` | `#7AA4FF` | primary action (not money) |
| `success` | `#0F8A4B` | `#4CC27F` | paid/confirmed |
| `warning` | `#B26A00` | `#E0A145` | pending/variance |
| `danger` | `#C0332B` | `#FF7A70` | failed/void/overdue |
| `info` | `#0E7490` | `#5DD3E5` | neutral notice |

Status pills use colour + icon + text; colour is never the only signal (accessibility).

## 2. Type scale (Roboto / system font, dynamic type honoured)

display 32/40 · h1 24/32 · h2 20/28 · h3 17/24 · body 15/22 · bodySmall 13/18 · label 13/16
(medium) · caption 11/14 · mono/amounts 17/24 tabular figures for money, odometer, serials.
Text scaling to 200% must not clip: no fixed-height text containers.

## 3. Grid, spacing, shape, elevation

4dp base: 4, 8, 12, 16, 24, 32, 48. Phone margins 16dp, card padding 16dp, list row min 56dp
(64dp with two lines). Tablet: 12-column grid, 24dp margins, two-pane detail. Radius 8 (chips,
inputs) / 12 (cards) / 16 (sheets) / 50% (pills). Elevation 0 flat, 1 card, 2 sheet/dialog, 3 FAB.
Touch targets ≥ 48dp; keyboard focus ring 2dp `primary` offset 2dp.

## 4. Icons and motion

Material Symbols Outlined, 24dp (20dp inline, 32dp nav selected). Every icon paired with a label or
content description. Motion: 120ms micro (press/ripple), 200ms standard (expand, sheet), 300ms page
transition; easing standard `cubic-bezier(0.2,0,0,1)`, decelerate for entrances. Reduced-motion
setting collapses all transitions to ≤ 80ms cross-fade. No motion carries information.

## 5. Component inventory (each needs default/pressed/focused/disabled/loading/empty/error,
large-text, keyboard and RTL variants)

C-01 app bar · C-02 bottom nav · C-03 rail (tablet) · C-04 filter chips · C-05 segmented tabs ·
C-06 summary card · C-07 status pill · C-08 list row · C-09 timeline (stages, maintenance) ·
C-10 date-range picker · C-11 bus selector · C-12 route selector · C-13 stop selector ·
C-14 amount input (integer paise, no float) · C-15 quantity stepper · C-16 search field ·
C-17 empty state · C-18 error state (inline, actionable) · C-19 attachment gallery · C-20 bottom sheet ·
C-21 confirmation dialog (destructive vs reversible) · C-22 sticky action bar · C-23 chart ·
C-24 data table (sticky headers) · C-25 accessible seat tile (map + list alternative) ·
C-26 printer status chip · C-27 local/offline sync state · C-28 notification row ·
C-29 form field (label, hint, error, required) · C-30 wizard scaffold · C-31 numeric keypad sheet ·
C-32 skeleton loader.

Rules: destructive confirmation names the exact object; reversible actions use snackbar undo, not a
dialog; loading uses skeleton, never a blocking spinner over cached data; error states say what
failed and the next step.

## 6. Contrast testing plan

Targets: body ≥ 4.5:1, large text and UI boundaries ≥ 3:1, never encode meaning in colour alone.
Every token pair in §1 is checked against both backgrounds with a ratio calculator and recorded in a
contrast table; status pills additionally checked at 200% text scale; dark theme re-checked
independently. Result is a table of measured ratios committed with the theme file — **not run yet**
(no implementation).

## 7. Gate

| Gate clause | Status |
|---|---|
| Colour, typography, grid, spacing, icon, motion specs produced | §1–§4 |
| All listed component types covered | §5 (C-01…C-32) |
| Both themes, touch/keyboard/large text variants | §1, §5 |
| Required states (empty/error/loading) specified | §5 rules |
| Contrast testing plan | §6 |

Blueprint-only phase: no Compose token file exists yet, so contrast numbers are a plan, not a result.
