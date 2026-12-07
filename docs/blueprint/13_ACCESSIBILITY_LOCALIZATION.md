# B02/B41 accessibility and localization draft

Sources: `rules/B_VISUAL.txt`, original UI/UX prompt lines 52–58 and 170, B02/B41 cards.
This is a blueprint test plan, not a claim that Compose semantics, translations or device
layouts exist. Every enabled screen needs its own focus order and English/Hindi string map.

## Native interaction floor

- Android Material controls expose name, role, value/state, enabled status and a meaningful
  action. Icon-only controls need a spoken label. A status communicates through text and
  icon as well as color; unavailable fare and pending payment cannot look like success.
- All interactive targets are at least 48dp; the conductor's destination and issue
  targets are at least 64dp where content permits. Keyboard and switch navigation reach
  every action in a logical order with a visible focus indicator. Long-press and drag
  have a tap/keyboard alternative. Dialog and sheet focus enters the modal and returns
  to its trigger when dismissed.
- Screen reader announcements occur once after durable state changes, not after a tap
  that might fail. They never steal focus or announce a false paid/printed status.
  A chart has a table with the same filtered values and definitions.
- Text scales to 200% without clipped labels, fixed-height content or hidden sticky
  actions. Hindi uses a font with Devanagari coverage. Cash and fare values use tabular
  digits and localized spoken currency; do not rely on color or abbreviated glyphs.
- Respect system font scale, dark/light/system theme and animation scale. Reduced motion
  uses instant changes or a brief opacity transition. Avoid flashing, continuous motion
  and mandatory audio. System bars, cutouts, IME, gesture area and fold/hinge insets
  must not cover controls.

## Initial string inventory for POS (not complete)

| Key | English intent | Hindi intent | Dynamic value rule |
|---|---|---|---|
| `pos_title` | Issue ticket | टिकट जारी करें | Static title |
| `pos_boarding_stage` | Boarding stage | चढ़ने का स्टॉप | Append named stop and occurrence |
| `pos_destination_fare` | Destination | उतरने का स्टॉप | Append stop name and fare only when valid |
| `pos_adults` | Adults | वयस्क | Quantity with singular/plural behavior |
| `pos_children` | Children | बच्चे | Quantity with plural behavior |
| `pos_total_due` | Total fare | कुल किराया | Format integer paise as currency |
| `pos_issue_only` | Issue only | सिर्फ़ टिकट जारी करें | Distinguish print request |
| `pos_issue_print` | Issue & print | टिकट जारी और प्रिंट करें | Visible only for configured printer |
| `pos_payment_pending` | Payment pending | भुगतान लंबित | Never voice as paid |
| `pos_print_unknown` | Print status unknown | प्रिंट स्थिति अज्ञात | Explain safe COPY choice |
| `pos_missing_fare` | Fare unavailable for this segment | इस खंड का किराया उपलब्ध नहीं | Include boarding and destination names |
| `pos_retry` | Retry this request | इसी अनुरोध को फिर आज़माएँ | Same idempotency key |

These are draft translations requiring a Hindi reviewer and Android string resources.
Currency, bus registration, serial, route/stop names and dates are dynamic data; do not
translate identifiers or invent a fare. Hindi/English alias search must preserve source
names and avoid irreversible transliteration. Financial exports state their locale and
timezone; a translation must not change integer-paise arithmetic or report boundaries.

## Per-screen acceptance matrix

| Test ID | Configuration | Expected |
|---|---|---|
| A11Y-01 | Narrow phone portrait; 200% font; open POS and keyboard | Fare, destination, error and sticky Issue remain visible or scrollable; no clipping. |
| A11Y-02 | Landscape and split screen; rotate with unsaved POS draft | Draft and focus survive; window width changes structure without losing actions. |
| A11Y-03 | Tablet expanded width | Rail and two-pane content replace compact bottom navigation; no duplicated global controls. |
| A11Y-04 | TalkBack and keyboard/switch | Logical order, names/roles/states and denial reasons; every modal has a reachable exit and restores focus. |
| A11Y-05 | Light/dark/system and high text contrast | Measured text, icons, focus and chart pairs meet 4.5:1 normal / 3:1 large or essential nontext thresholds as applicable. |
| A11Y-06 | English/Hindi; long stop and business names | Wrapping, labels, plural quantities, currency speech and fallback glyphs remain understandable. |
| A11Y-07 | System animation scale off; reduced motion; app backgrounded mid-sale | No required animation, duplicate issue or phantom success. |
| A11Y-08 | Printer/pending payment/error status | Text and icon match actual stored state; TalkBack announces once only after effect. |

The current draft token file checks only nine foreground/background pairs, and no
Compose render, emulator or device was available. Per-screen translations and focus
maps remain to be completed before B02/B41 or final accessibility gates can pass.
