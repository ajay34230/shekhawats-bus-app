# BusFleet Pro — Shekhawat's Bus App

Offline-first native Android bus business manager (ticketing, fleet, trips, finance) for a private
operator in India. **Kotlin + Jetpack Compose**, no server, no LLM, no paid APIs in the core app.

## Status

| Phase | State |
|---|---|
| B00 Audit and scope | IN_PROGRESS — original reference sweep and gate pending — `docs/busfleet/B00-AUDIT.md` |
| B01–B27 Blueprint | Phase overview documents exist; full mandatory screen-contract coverage pending review |
| B28–B44 Blueprint | NOT_STARTED |
| D00–D48 Development | Core local-data and screen slice in progress; not yet verified |
| D49–D52 | LOCKED (future scope, needs owner approval) |

B01–B22 were written from their cards in earlier sessions. B23 was first derived from a summary while
the master TXT was unavailable, then rewritten against its card once it was re-attached; B24 was written
from its card directly. Per-task detail for every phase lives in the phase document's *Task IDs*
section.

Current state lives in `.busfleet_ai/` (`NOW.md`, `PHASES.tsv`, `TASKS.tsv`, `EVIDENCE.tsv`).
Requirements traceability lives in `requirements/`.

## Historical build evidence

The previous toolchain-probe APK compiled in a rootless Linux container:

```bash
. scripts/env.sh          # JDK 17, Android SDK 34, Gradle 8.9 from $HOME/toolchain
gradle :app:assembleDebug # BUILD SUCCESSFUL (4m27s on 2 vCPU / 4 GB)
# historical artifact: app/build/outputs/apk/debug/app-debug.apk
```

That build verified the toolchain only; the current feature build still needs CI. The
toolchain is reproducible and free: Temurin JDK 17, Android `platforms;android-34` +
`build-tools;34.0.0` + `platform-tools`, Gradle 8.9. No `sudo` required.

**Not verified:** the feature build has not been compiled or launched yet. Runtime, device,
backup/restore, and printer behaviour remain unverified. The current APK workflow runs unit
tests and assembles a debug APK, but a successful CI build is not release acceptance.

## Source of truth

The complete master is `requirements/spec/BusFleet_Pro_Freebuff_Complete_Master.txt` and its
133 extracted blocks are under `requirements/spec/blocks/`. Verify sizes and hashes with
`python3 scripts/verify-master-spec.py`. B00 is not complete until the reference requirements
and blueprint gates are reconciled.

## Layout

```
app/                     Android application module (core local workflows in progress)
requirements/            clause register, role matrix, open business questions, phase map
docs/busfleet/           per-phase audit and decision records
.busfleet_ai/            persistent execution state (NOW/TASKS/EVIDENCE/PHASES)
scripts/env.sh           build environment bootstrap (no root)
```
