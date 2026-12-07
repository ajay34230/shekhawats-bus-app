# B40 offline and future cloud boundary — draft

Sources: B40, D47, D48 cards and `rules/D_INVARIANTS.txt`. This is a design contract; no
sync adapter, backend or migration runner is implemented. D47–D48 are required **offline
preparation** after blueprint signoff. D49–D52 remain locked future deployment scope.

## Offline invariant

The installed app creates, reads, corrects, prints, reports and backs up local records in
airplane mode without server account, remote asset or network request. Local Room data is
authoritative on a single device for a trip. Other independent devices have separate data;
one writer per trip is the default. A future explicit, non-overlapping inventory allocation
or approved handover is required before multiple devices can issue on the same trip. Never
show combined live seat capacity or fleet balances from disconnected devices.

All persistent business records use stable UUIDs, a unique scoped receipt serial,
revision metadata and immutable snapshots for issued tickets, published fares, posted
journal lines and audits. Outbox preparation must be committed with the business mutation
in the same local transaction, so interruption cannot produce a ticket without its event
or duplicate revenue. Restoring a backup must validate organization and schema, unique
serials, event IDs and journal balance before changing current data; keep a rollback copy.
After restore, assign or reconcile the destination device identity and receipt series/counter
against the source and any still-active device; replayed events or subsequent issue must
not duplicate a serial or a journal posting.

## Versioned contract for D47

Define DTO mappings for organization, device, identity, master versions, trips, tickets,
financial events, attachments, backups and report definitions. An event envelope carries
`eventId`, `orgId`, `deviceId`, `deviceSequence`, `entityId`, `operation`, `baseRevision`,
`payloadVersion`, `occurredAt` and integrity checksum where appropriate. Document API schema
version compatibility, acknowledgement, pagination/cursor, batch limits, retry/backoff,
attachment hashes and clock-skew handling. Credentials and passenger data are excluded
unless needed and authorized. A fake server may exist only in tests; no production URL is
configured as a dependency of core use cases.

In offline-only mode, locally committed events remain in a durable `local` state, not a
fictional remote `pending` or `synced` state. A disabled/no-op adapter never acknowledges,
deletes or auto-retries them after restart. Storage policy must bound growth by retaining
business history and compacting only proven redundant transport metadata after a verified
backup; no outbox deletion that loses a required future migration event. The future
enabled adapter can move events to pending only upon an actual enrollment/sync attempt.

## Future adapter states and UX

| State | Future display and safe action |
|---|---|
| Local only | Default offline state; no fake `last synced` time or pending cloud count. Cloud menu hidden while feature disabled. |
| Pending | Count and event detail from durable queue; retry when connectivity and owner enrollment actually exist. |
| Synced | Timestamp only after authoritative acknowledgement; audit event ID/cursor. |
| Conflict | Compare versions, source and proposed resolution. Money, issued tickets, seat allocation and active trips require manual authorized review, never last-writer overwrite. |
| Error | Explain failed batch, backoff and safe retry without creating a second local business effect. |

The D48 offline/no-op adapter never fabricates acknowledgements. Applying a remote pull
and advancing its cursor must be one transaction; duplicate event IDs are idempotent.
Attachment transfer design records content hash, offset and resume token; an interrupted
upload cannot acknowledge the event until complete bytes match the expected hash.
Distinct corrections to posted finance use compensating events. A disputed seat/trip
cannot be sold again from an uncertain allocation. Offline role revocation cannot take
effect immediately on a disconnected device, so the limitation and next verification are
visible. Sync settings, enrollment and conflict UI are feature-flagged; owner web,
tracking and passenger booking screens are future designs with stale timestamps and
server-side access control when ever authorized, not live offline-app controls. B40
contracts still need explicit device enrollment, queue detail and manual retry, conflict
preview, migration dry-run preview, tenant administration, responsive owner web navigation,
live-tracking stale age and passenger booking/payment status. Their permissions and
empty/loading/error/denied states must be specified before the B40 gate.

## Planned acceptance, not executed

- Airplane-mode fresh/restart workflow passes without a server; no backend call on sale.
- Duplicate, reordered, replayed and partial batches do not duplicate a journal posting.
- Versioned OpenAPI and DTO contract tests cover organization/device/identity, masters,
  trips/tickets, finance, attachments/backups and reports; compatibility, batch limit and
  per-event acknowledgement are checked without making the installed app network-dependent.
- Interrupted pull retains old cursor or commits all matching records and new cursor.
- Interrupted attachment resumes at the verified offset, rejects hash mismatch and never
  marks the parent business event acknowledged early.
- Conflicting fare version, ticket, seat and cash event enters a review queue without
  silent overwrite; only authorized correction emits a new event.
- First local database import into an isolated test tenant supports dry run and actual
  rollback after failed import. Compare counts, integer-paise sums and trial balance;
  test stale master, seat collision, trip-writer handover and receipt-series replay.
- Multi-day offline restart retains local events without fake pending/synced states or
  unbounded unaccounted transport storage; restore keeps a safe next receipt serial.
- No UI claims a successful sync, live location or production backend from fake tests.

The exact OpenAPI schema, DTOs, local queue, adapter and tests remain D47–D48 work after
the blueprint gate. No cloud deployment is authorized by this draft.
If D47–D48 changes production code, downstream release work must rebuild, rerun regression
and regenerate the APK and checksum. This draft is not release evidence.
