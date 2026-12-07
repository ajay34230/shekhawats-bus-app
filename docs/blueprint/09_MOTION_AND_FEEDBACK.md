# B02 / B41 motion and feedback draft

Sources: original UI/UX prompt line 69, B02 and B41 phase cards, and `rules/B_VISUAL.txt`.
Values are provisional targets for native Compose, not tested frame times. The platform
animation scale and the app's reduced-motion choice take precedence: instant state changes
are valid, and an optional opacity fade must finish within 80ms. No animation is required
for understanding a result. Entry eases out, exit eases in, and state changes use standard
Material easing. All interactive work stays off the UI thread.

| Event | Provisional motion | Data and accessible feedback |
|---|---|---|
| Page/back navigation | 180–240ms fade/shared axis, keyed by destination | Keep title and back semantics stable; restore focus/scroll on return. |
| Tab change | 120–180ms indicator | Selected label and `selected` semantics update immediately; preserve tab state. |
| Sheet open/close | 200–280ms rise/fade | Focus enters sheet and returns to trigger; no stacked modal surfaces. |
| Critical dialog | 150–200ms fade/0.98 scale | Name object, consequence, Cancel and confirm; screen reader focus contained. |
| Press, select and check | Press immediate; check 100–160ms | Disabled/loading state prevents double taps; selection has a text/semantic state. |
| Expand/collapse and list changes | 160–220ms, stable item keys | Focus remains on the acted item; accessible reorder buttons supplement drag. |
| Field error | Immediate text and outline; optional 120ms emphasis | Error summary links to first invalid field; no repeated shake. |
| Snackbar | ~150ms entrance; duration enough to read and activate | Actual saved/undo outcome only; one screen reader announcement. |
| Chart refresh | 200–350ms after a real data change | Display source totals and an equivalent table; no fake count or transient zero. |
| Real loading | Skeleton only for a real wait; static with reduced motion | Preserve cached content. Determinate progress only when measurable; otherwise labeled indeterminate with Cancel only if safe. No artificial delay. |

## Transaction and operation feedback

| Action | Feedback sequence | Failure/uncertain handling |
|---|---|---|
| Ticket issue | Press immediately disables duplicate submission; persist ticket/journal/print job atomically; show the saved serial, fare and payment state immediately; optional 120–180ms check/fade and short enabled haptic after commit. | Retry with same idempotency key after interruption; display unknown only when commit result cannot be established from local persistence. Print status is independent of ticket issuance. Keep the issue control and error visible. |
| Financial post / approval | Show exact amount, source and consequence before commit; announce saved status only after the transaction. | Validation names failing field. Rejected or failed posting leaves balances unchanged; posted corrections are linked reversals. |
| Refund | Preview eligible remainder, pending obligation and disbursement separately. Confirm each committed stage with actual status. | Never animate or label a pending refund as cash paid. Preserve original and audit trail. |
| Delete / archive | Name object and dependency impact; animate only after a valid result. Draft deletion and master archival have distinct copy. | Rejection explains linked history or role restriction; no apparent disappearance before durable result. |
| Save draft / retry | Immediate busy state, then saved revision and timestamp. Retry reuses idempotency key for a potentially committed operation. | On timeout, reconcile persisted state before offering a new operation; no fake green check. |
| Notification read / snooze | Update badge and row after local persistence; one polite announcement. | Dismissal and task completion remain separate; denial retains the row. |
| Search / filter | Inline query/filter state and applied chip count; no decorative loading for local queries. | No results offers Clear filters; Cancel restores previous applied set. Keyboard focus returns to query or trigger. |
| QR scan / permissions | Explain reason before Android prompt; show accepted, denied or unavailable state. | Denial gives manual lookup or ticket share fallback if authorized. Do not claim scan success before validation. |
| Print / export / future sync | Show queued, sent, confirmed only with adapter evidence, unknown, failed; export has real progress where measurable. Future sync hidden until enabled. | Uncertain print requires explicit COPY reprint decision. Export failure preserves source data and permits retry. No cloud spinner in offline-only mode. |

No confetti, bouncing money, flashing, parallax, continuous animation or mandatory POS audio.
Optional haptics for successful sale, selection and warning respect user/system settings;
never vibrate on every keystroke. Ticket sound is opt-in and never substitutes for visible
confirmation. Screen reader announcements occur once and do not steal focus. Every flow
must remain interruptible where safe. Test compact/expanded layouts, large text, system
animation scale off, keyboard, TalkBack and low-end device frame times before B02/B41 gates.
No Android UI or device measurement has been run for this document.
