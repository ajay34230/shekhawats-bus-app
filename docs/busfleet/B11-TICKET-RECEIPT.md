# B11 — Ticket receipt, digital ticket, QR (D13)

`S-TRIP-06` ticket detail · `S-TRIP-05` lookup · QR scan entry.

## Receipt content (immutable original)

Header: business name, logo if set, address. Body: serial, journey origin→destination, stage/time, bus
registration, conductor, issue time, business date, fare lines (category, quantity, unit, amount),
discount, total, payment status, passenger counts. Footer: configured footer text, fare version
reference, and a QR code.

**QR label is truthful:** it encodes a local ticket identifier and prints something like "local
verification only". The app must never claim a ticket is genuine or counterfeit from a scan alone.

## Sections

Receipt · Payment · Print history · Corrections. Corrections shows linked refund/cancellation records
(B13) — the original is never edited or deleted.

## Actions

Share as PDF/image, print/reprint (COPY), scan/lookup, cancel/refund when authorized (routes to B13).

## Print and paper

Preview at 58 mm, 80 mm and A4 widths; samples must include English + Hindi text, long stop names,
long business name and a wrapped footer. Column overflow must degrade gracefully (wrap, not truncate
amounts).

## Lookup and scan

Camera permission requested with a rationale; torch control if the device has one; manual serial entry
always available as the fallback. Unknown identifier shows "Not found in this device's records — not
locally verifiable", explicitly **not** "fake".

## Privacy

Passenger details are optional and off by default; nothing sensitive appears in notifications or on the
lock screen. Sharing sends only the receipt, never other tickets or business data.

## Task IDs

B11-01 receipt header/body/footer · B11-02 fare lines + totals + payment status · B11-03 QR encode +
verification wording · B11-04 sections + linked corrections · B11-05 share PDF/image · B11-06
print/reprint COPY · B11-07 58/80/A4 previews with Hindi and long text · B11-08 scan/lookup + unknown
state · B11-09 privacy rules.

## Gate

The receipt, privacy, lookup and print paths are draft contracts synthesized in
`docs/blueprint/12_TICKETING_PRINTING_UX.md`. Renderer, scanner, QR, share and
printer behavior have not been implemented or verified here. B11 **OPEN**;
physical printer checks require real hardware.
