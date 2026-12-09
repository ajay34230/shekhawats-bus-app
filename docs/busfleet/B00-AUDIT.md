# B00 — Audit and scope (D00–02)

Status: **VERIFIED_SPEC** — B00-01…B00-06 gates met for scope inventory and source comparison.
The 228-line semantic sweep is dispositioned with open issues; this does not approve blueprint content or pass B44.
Phase gate (owner + planned destination + unknowns): **passed at scope level** (E-318).

## 1. What existed before this session

| Item | Finding | Evidence |
|---|---|---|
| Workspace | Empty except `.git`; 2 commits (`925fca4`, `e6322b1`); no remote | E-010 |
| App source | None. No prior BusFleet implementation to inspect or reuse | E-010 |
| Repo `ajay34230/shekhawats-bus-app` | Branch `main`, tip `e71ff2d` "Initial commit", one file: `README.md` (41 bytes) | E-008 |
| `.busfleet_ai/` state | Absent → initialized from the supplied templates | this commit |

Because no existing implementation was found, there is no "verified development status" to resume;
the project starts at B00 as the spec requires.

## 2. Environment audit (actual, not assumed)

| Capability | Result |
|---|---|
| CPU / RAM / disk | 2 vCPU, 4 GB RAM, 8 GB `/workspace` |
| `sudo` | **Blocked** — "no new privileges" flag set; no system package installs (E-002) |
| Network | Google Android repository reachable (HTTP 200) (E-003) |
| JDK | Installed without root: Temurin **17.0.21.1** in `$HOME/toolchain` (E-004) |
| Android SDK | Installed without root: `platform-tools`, `platforms;android-34`, `build-tools;34.0.0`, 418 MB (E-005) |
| Gradle | **8.9** distribution, no daemon (E-006) |
| Native build | `gradle :app:assembleDebug` → **BUILD SUCCESSFUL in 4m 27s**, APK produced (E-007) |
| Emulator / device | **Unavailable** — no `/dev/kvm`, no adb device (E-009) |
| Node / Python / git | v24.22.1 / 3.12.3 / 2.43.0 |

Reproduce the build with `scripts/env.sh` then `gradle :app:assembleDebug`.

## 3. Platform decision (owner-visible)

- Target platform stays **native Android, Kotlin + Jetpack Compose**, as the spec requires. No web
  substitution has been made anywhere in this repository.
- Native compilation is **VERIFIED**. Device/emulator **runtime** verification is **BLOCKED** in this
  container (no KVM). Per CONTROLLER that records as a runtime-verification blocker — not as a
  passing gate, and never as "production-ready".
- Consequence: every D-phase needs a matching runtime/manual test plan for an authorized phone or PC
  build runner; APKs from here are compile-verified candidates only.

## 4. Scope decisions recorded (not reductions)

| Decision | Rationale |
|---|---|
| One authoritative device per trip until real sync exists | CONTROLLER hard invariants; no invented live multi-device data |
| Single company in UI, org id in schema | D_SCOPE initial scope; keeps D49–D52 reachable |
| Optional modules (reserved seats, passes, parcel/charter, depot/agent, payroll, GST, tracking) feature-flagged **off** | Spec requires no dead controls; enabling needs owner approval |
| Walk-up anonymous fares by default | D_SCOPE privacy rule; no passenger PII without purpose |
| Tax, fare, printer, payroll, depreciation rules left unconfigured | See `requirements/OPEN_QUESTIONS.md` (14 flagged unknowns) |

## 5. Screen-count estimate → blueprint destinations

Owner ≈ **61** screens, conductor **12**, optional modules **5** → **≈78 screens**, traced one-to-one
to B03–B44 (navigation B01, tokens B02, setup B03, dashboard B04, fleet B05, stops/routes B06, fares
B07, timetable/dispatch B08, shift/trip B09, POS B10, receipt/QR B11, printer B12, finance B13+).
The final count is confirmed per phase card, not by this estimate.

## 6. Deliverables this phase

- `requirements/REQUIREMENTS.tsv` — clause register (85 rows: ID, area, atomic requirement, source
  pointer, owner role, blueprint destination, status).
- `requirements/ROLE_MATRIX.md` — 6 roles × capability matrix with enforcement layer and constraints.
- `requirements/OPEN_QUESTIONS.md` — 14 flagged unknown business rules.
- `requirements/PHASE_MAP.tsv` — B00–B44 / D00–D48 / locked D49–D52 with source line ranges.
- `.busfleet_ai/{NOW.md,PHASES.tsv,TASKS.tsv,EVIDENCE.tsv}` — persistent state.
- Build skeleton (`settings.gradle.kts`, `build.gradle.kts`, `app/…`, `scripts/env.sh`) — toolchain
  proof only; the probe composable in `MainActivity.kt` is **not** a production screen.

## 7. Open items / next

1. **B00-05**: complete; all 228 substantive original-prompt lines compared and residuals retained in requirements/SEMANTIC_REVIEW.tsv (E-317).
2. **B00-06**: scope gate passed (E-318). Next is B01 information-architecture reconciliation: distinct screen inventory, role reachability, optional flags and A–H contracts.
3. Not done and not claimed: runtime/device, printer, or production financial acceptance; B44 remains blocked.
