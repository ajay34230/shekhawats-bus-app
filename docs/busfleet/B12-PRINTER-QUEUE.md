# B12 — Printer settings and job queue (D14)

`S-C-05` printer profiles · `S-PRINT-01` has an A–H draft in
`docs/blueprint/screens/`; its distinct route remains proposed, not catalogued or
activated. Register its navigation, actions, fields and role scope before activation.

## Printer profiles

List shows paired / connected / disconnected. Scan and add, permission rationale before the OS dialog,
supported adapter and profile name, test print, width, density, logo, font size, default printer,
auto-print toggle, remove profile, diagnostics (last error, last successful print).

An adapter is listed only if it can actually be supported; no cutter, battery-level or "confirmed
delivery" capability is claimed for a device that does not report it (Q-06 names the real hardware).

## Job queue

Columns: job, ticket serial, time, status, attempts. Status vocabulary is deliberately honest:

`queued` → `sent` → `confirmed` (only with a supported device acknowledgement of physical
output; byte-write or transport success alone is not proof) · `unknown` (uncertain delivery)
· `failed` (explicit device error).

Rules:
- An `unknown` job is **never** auto-retried — that is how duplicate paper tickets are produced.
- A proven pre-send failure may be safely retried using the same job. After `unknown`,
  require an explicit, audited COPY reprint decision because a ticket may already be on
  paper. A known printed ticket is also reprinted as COPY with the same serial; neither
  path creates a sale.
- Only unsent (`queued`) jobs can be cancelled.

## Error handling

Paper out, disconnected, permission denied, no printer configured: present a distinct
error sheet naming the exact cause, the saved ticket serial, safe next action and
"Share PDF instead" when a recipient app exists. A permission sheet may route to the
Android permission request; disconnect allows reconnect, paper out allows operator
replacement, and no printer offers profile setup or Issue only. The sale is never rolled back because
printing failed, and never marked printed when it was not.

## Task IDs

B12-01 profile list/states · B12-02 scan/add + permission rationale · B12-03 profile settings +
test print · B12-04 default + auto-print · B12-05 queue with honest statuses · B12-06 manual retry vs
COPY reprint · B12-07 cancel unsent only · B12-08 error sheets + PDF fallback · B12-09 diagnostics.

## Gate

Adapter capability and error-sheet states are draft specifications. The physical test
matrix for the actual Q-06 hardware is **PENDING**; no printer is available here.
No capability, delivery confirmation or runtime gate has been verified. B12 **OPEN**.
