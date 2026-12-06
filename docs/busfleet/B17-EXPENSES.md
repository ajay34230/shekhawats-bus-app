# B17 — Expenses (D19)

`S-FIN-03`.

## List

Filters: category, date range, vendor, payment status, approval state. Summary by category above the
list. Quick add. Totals labelled as filtered.

## Form

Service date and payment date (separately — an expense can be incurred before it is paid), bus/route/
trip, category, quantity × rate, tax **only if configured**, total, vendor, paid by (business or person),
reimbursement flag, credit/due, attachments, reference, and allocations that must sum to the total.

## Categories

Add / edit / archive / reorder. Archiving a category hides it from new entries but keeps history.
Templates duplicate as a draft.

## Detail and lifecycle

Receipt/attachments, approve or reject (with reason), draft edit/delete, post, reverse, mark
reimbursement paid (creates a linked transaction), reminders for due expenses, share/export. Linked
records: fuel entry, work order, payroll — each shown with a link so a fuel cost or wage is **not
posted twice**.

## Double-post guard

Fuel (B22) and work orders (B24) create their expense automatically. The expense form warns when a
linked record already owns that cost, and the ledger refuses a second posting for the same source.

## Task IDs

B17-01 list + filters + category summary · B17-02 form + date separation · B17-03 allocations sum
validation · B17-04 category management · B17-05 approve/reject · B17-06 draft/post/reverse ·
B17-07 reimbursement paid + linked transaction · B17-08 linked-record guard · B17-09 attachments +
reminders + export.

## Gate

Fuel/expense never posted twice ✓ · split and outstanding shown ✓ · runtime **NOT RUN**.
