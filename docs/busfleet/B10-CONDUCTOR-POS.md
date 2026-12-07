# B10 — Conductor POS (D11–12)

`S-C-02`. Full-screen, high-contrast, one-handed. Target: a routine sale in **≤ 3 taps** after setup.

## Layout

- **Top:** bus / route / direction, shift, current boarding stage, printer and battery indicators
  *only if the values are actually known*. Tapping the stage opens a controlled picker.
- **Middle:** destination search and 2–3 column large destination tiles sorted by route order, each
  showing stop name and adult fare. Favourites/recent appear only if valid for this route. A list
  alternative is available for long names or large font.
- **Bottom:** adult/child steppers (default 1 adult, editable quantity), "more fare types" sheet
  (luggage, concession, discount), payment chips (cash / UPI pending / credit / split — only those
  enabled), collapsible cash received and change.
- **Sticky:** total + primary action per the printer preference ("Issue & print" or "Issue only"),
  plus last-ticket shortcut and quick cash amount buttons.

## Money and safety rules

Integer paise end-to-end; no float, no rounding silently applied. Payment status is recorded as the
user states it — an unverified UPI stays *pending*, never "confirmed". Change is computed, never typed.
Confirmation dialogs appear only for unusual cases (high value, override), never for routine sales.

## Failure and repeat paths

| Situation | Behaviour |
|---|---|
| Double tap on issue | Single ticket; idempotent commit key |
| Missing fare for the segment | Inline message naming segment, sale blocked |
| Destination unavailable | Tile disabled with reason, not a toast |
| Save fails | Inline error + retry; no phantom serial shown |
| Print fails | Ticket saved, print status `failed`, share/PDF fallback offered (B12) |
| After issue | Serial, amount, passenger count, print status, reset per policy; destination kept only if opted in |
| Reprint | Separate action labelled COPY; never a new sale |
| Dirty selections | Clear-selection requires confirmation |

## Task IDs

B10-01 header + stage picker · B10-02 destination tiles + list alternative · B10-03 steppers +
fare-type sheet · B10-04 payment chips + cash/change · B10-05 sticky action + last ticket +
quick cash · B10-06 validation (missing fare, unavailable, double tap) · B10-07 post-issue state ·
B10-08 rotation + large text + group/child/free/split paths.

## Gate

The draft `docs/blueprint/screens/S-C-02.md` maps the common, group/child/free/split,
failed-save and adaptive paths. The ≤3-tap goal is not measured, every action and field
link still needs review, and runtime verification is **NOT RUN**. B10 is **NOT VERIFIED**.
