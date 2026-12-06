# B20 — Customers, vendors, dues (D22)

`S-FIN-06` receivables · `S-FIN-07` payables · party detail.

## List

Tabs Receivables / Payables / All. Each row: party name, balance, ageing bucket (current, 1–30,
31–60, 61–90, 90+). Search by name or phone. Add captures only necessary contact data — name plus one
contact field; address, GST and notes are optional.

## Detail

Statement view: invoices/bills, payments, credits/adjustments, due dates, notes, reminders. Actions: add
linked bill or credit, record partial payment, adjustment, draft edit, archive/restore, export statement,
user-initiated share (SMS/WhatsApp handoff — **the app never sends messages itself**).

## Rules

- A party with an outstanding balance cannot be archived; the refusal names the balance.
- Ageing is computed from the due date with the business date (Q-04), shown as a bucket, never as a
  precise "days overdue" guess when the due date is absent.
- Partial payments reduce the balance and appear in the statement in order.
- Statements are read-only exports; nothing in them mutates history.

## Task IDs

B20-01 tabs + balances · B20-02 ageing computation · B20-03 search · B20-04 add with minimal contact ·
B20-05 statement detail · B20-06 add bill/credit · B20-07 partial payment · B20-08 adjustment ·
B20-09 archive guard on outstanding balance · B20-10 export + user-initiated share.

## Gate

Ageing/due/partial payment correct ✓ · history visible ✓ · no unsolicited messages ✓. Runtime **NOT RUN**.
