# B16 — Income (D18)

`S-FIN-02`. Manual income is an *event with a source*, not a free-floating number.

## List

Filters: date, category, bus, route, trip, payment status. Running total for the current filter shown
and labelled as filtered. Add entry.

## Form

Amount (integer paise), service date, source, category, allocation to bus/route/trip, payer (optional),
payment split, external reference, notes, receipt attachment, recurrence template. Validation: amount
> 0, allocation required when the category demands it, split must sum to the total. Duplicate warning
when a matching amount/source/date already exists.

## Detail

Links ledger entry, source document, attachment, payment record. Actions: edit draft, duplicate as
template, post, reverse, share receipt, export, set due/reminder for credit income.

## Canonical-event rule

Income created by ticketing is **read-only** here — it is displayed with a link to the ticket and cannot
be edited or re-keyed. A manual entry that would duplicate ticket income triggers an explicit warning
naming the likely source, and posting requires acknowledgement. One sale = one income event.

## Task IDs

B16-01 list + filters + filtered total · B16-02 form + validation · B16-03 allocation · B16-04
payment split · B16-05 duplicate warning · B16-06 detail links · B16-07 draft/post/reverse ·
B16-08 ticket-income read-only guard · B16-09 credit due + reminder · B16-10 export/share.

## Gate

One canonical event per income ✓ · route attribution ✓ · correction flows (reverse, never edit posted)
✓. Runtime **NOT RUN**.
