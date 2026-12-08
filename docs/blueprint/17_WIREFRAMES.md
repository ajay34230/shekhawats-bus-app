# Annotated wireframes — partial B42 draft

These are **static design diagrams**, not Android screenshots, a clickable prototype,
or implemented controls. The bus registration, route, names and ₹ values are synthetic
layout examples only. Current coverage is one distinct screen (`S-C-02`) in three
window/text variants. The other catalogued and proposed screens still need individual
wireframes and state variants before B42 signoff. All illustrations use the provisional
B02 navy/teal tokens; actual Compose contrast, font scaling and hardware layout are
not verified.

| Variant | Diagram | Intended viewport and structure |
|---|---|---|
| Compact portrait | [S-C-02 phone](wireframes/S-C-02-phone.svg) | 393 × 852 dp illustrative viewport; status/navigation insets, route context, search, two-column 74dp destination tiles, composition and 64dp sticky Issue |
| Expanded landscape | [S-C-02 tablet](wireframes/S-C-02-tablet.svg) | 960 × 640 dp illustrative viewport; route list and ticket composition are separate panes sharing one draft state; primary action adjacent to total |
| 200% text concept | [S-C-02 large text](wireframes/S-C-02-large-text.svg) | 393 × 852 dp; single-column 98dp tiles, scrollable quantity/payment below first viewport and fixed 68dp Issue; not a measured Android font-scale capture |

## Screen anatomy and interaction annotations

| Region | Contract link | Behavior represented; behavior still to implement |
|---|---|---|
| System area and Back | `C02-01` | Respect status/navigation and IME insets; predictive Back returns current trip or safe role root; dirty draft prompts before discard. Back target is at least 48dp even where the icon looks smaller. |
| Bus and route context | `C02-02…04`, `C02-24` | Active assigned trip and route snapshot; stage picker gated by permission; printer label reflects observed state only. Today's issued-ticket count is scoped to the trip's assigned conductor and business date, not a static example value. |
| Search and destination | `C02-05…07` | Search remains local; ordered stop tiles show the published segment fare and an explicit selected state. A missing fare disables the tile with a spoken reason. At large text, collapse to list instead of shrinking labels. |
| Quantities and extra fares | `C02-08…11` | Adult defaults to one; child and more fare categories appear only if configured. All steppers and chips need 48dp hit targets and keyboard alternatives. A saved fare snapshot determines each line. |
| Payment and amount | `C02-12…15` | Cash is selected only when permitted. UPI remains pending until independent evidence. Exact integer-paise total remains visible above Issue; no fabricated paid status. |
| Fixed primary action | `C02-16` | One Issue only/Issue & print action, 64dp minimum. Its enabled state requires valid trip, fare, capacity, permission and allocation; tablet keeps it in composition pane. It never hides under keyboard. |
| History, feedback and recovery | `C02-17…23` | Last ticket shortcut is shown in tablet header and requires an accessible compact location; inline commit failure, printer error, draft/save and selected result states remain to be drawn. |

The compact mock intentionally shows a clean prepared cash sale. The ₹60 fare and
daily count are synthetic layout examples and must not be hardcoded. In real use,
the total/Issue controls cannot
show a valid ready state until the draft has been calculated from local published fare.
The 200% diagram displays the first scroll viewport; payment and quantity stay in the
same scroll owner below it. The sticky action remains reachable. Tablet width is
restructured into two panes, not a scaled phone layout; multi-window compact width
must revert to the compact arrangement regardless of physical tablet size.

## Static visual review performed here

The three SVGs were rendered to PNG locally with Inkscape and visually inspected at
their intended viewboxes. The synthetic labels and amounts remain legible in these
static renders, the selected tile is labelled as well as outlined, and the primary
action is visible in each. This does **not** verify Android text scaling, TalkBack,
touch hitboxes, keyboard, dark theme, Hindi shaping, motion, split screen or actual
recomposition. The optional Impeccable binary launcher was not executed; native
Android structure and touch guidance were applied directly from reviewed references.

## Required variants and remaining coverage

- For `S-C-02`: draw and register missing-fare/disabled tile, stale trip, capacity,
  invalid payment, database rollback, issued result, printer unknown and dirty Back
  variants; review dark/system theme, Hindi long stop names, IME and RTL where relevant.
- Produce distinct annotated phone/tablet/large-text variants for the other 52
  catalogued IDs, adjudicated queue and optional screens. Small sheets and dialogs
  may reuse a documented template only when their fields, validation and actions are
  fully named. Do not count a module overview as a screen wireframe.
- Build a real Compose prototype only after screen/action/field contracts are stable;
  record task count, errors, real screenshots and user observations in
  `18_PROTOTYPE_REVIEW.md`. No such prototype or observation exists here.
