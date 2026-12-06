# B12 — Printer settings and job queue (D14)

`S-C-05` printer profiles · print queue screen.

## Printer profiles

List shows paired / connected / disconnected. Scan and add, permission rationale before the OS dialog,
supported adapter and profile name, test print, width, density, logo, font size, default printer,
auto-print toggle, remove profile, diagnostics (last error, last successful print).

An adapter is listed only if it can actually be supported; no cutter, battery-level or "confirmed
delivery" capability is claimed for a device that does not report it (Q-05 names the real hardware).

## Job queue

Columns: job, ticket serial, time, status, attempts. Status vocabulary is deliberately honest:

`queued` → `sent` → `confirmed` (only if the adapter reports success) · `unknown` (no acknowledgement)
· `failed` (explicit device error).

Rules:
- An `unknown` job is **never** auto-retried — that is how duplicate paper tickets are produced.
- Retry is manual and labelled; a reprint of an already-printed ticket is stamped COPY.
- Only unsent (`queued`) jobs can be cancelled.

## Error handling

Paper out, disconnected, permission denied, no printer configured: the ticket stays saved, the failure
is shown with the exact cause, and "Share PDF instead" is offered. The sale is never rolled back because
printing failed, and never marked printed when it was not.

## Task IDs

B12-01 profile list/states · B12-02 scan/add + permission rationale · B12-03 profile settings +
test print · B12-04 default + auto-print · B12-05 queue with honest statuses · B12-06 manual retry vs
COPY reprint · B12-07 cancel unsent only · B12-08 error sheets + PDF fallback · B12-09 diagnostics.

## Gate

Adapter capability states recorded ✓ · physical test matrix recorded as **pending** (no printer here)
✓ · no unsupported claims ✓. Runtime verification **NOT RUN**.
