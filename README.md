# BusFleet Pro — Shekhawat's Bus App

Offline-first native Android bus business manager (ticketing, fleet, trips, finance) for a private
operator in India. **Kotlin + Jetpack Compose**, no server, no LLM, no paid APIs in the core app.

## Status

| Phase | State |
|---|---|
| B00 Audit and scope | VERIFIED WITH TRACKED DEBT — `docs/busfleet/B00-AUDIT.md` |
| B01–B27 Blueprint | VERIFIED_BLUEPRINT — one document per phase, B28 next |
| B28–B44 Blueprint | NOT_STARTED |
| D00–D48 Development | NOT_STARTED |
| D49–D52 | LOCKED (future scope, needs owner approval) |

B01–B22 were written from their cards in earlier sessions. B23 was first derived from a summary while
the master TXT was unavailable, then rewritten against its card once it was re-attached; B24 was written
from its card directly. Per-task detail for every phase lives in the phase document's *Task IDs*
section.

Current state lives in `.busfleet_ai/` (`NOW.md`, `PHASES.tsv`, `TASKS.tsv`, `EVIDENCE.tsv`).
Requirements traceability lives in `requirements/`.

## Verified build

The debug APK compiles in a rootless Linux container:

```bash
. scripts/env.sh          # JDK 17, Android SDK 34, Gradle 8.9 from $HOME/toolchain
gradle :app:assembleDebug # BUILD SUCCESSFUL (4m27s on 2 vCPU / 4 GB)
# artefact: app/build/outputs/apk/debug/app-debug.apk
```

Toolchain is reproducible and free: Temurin JDK 17, Android `platforms;android-34` +
`build-tools;34.0.0` + `platform-tools`, Gradle 8.9. No `sudo` required.

**Not verified:** the app has never been launched. This container has no `/dev/kvm` and no adb
device, so runtime, device and printer behaviour are unverified and recorded as BLOCKED in
`.busfleet_ai/EVIDENCE.tsv`. No APK here is production-ready.

## Source of truth

The binding specification is `BusFleet_Pro_Freebuff_Complete_Master.txt` (133 embedded blocks:
B00–B44 blueprint, D00–D48 development, D49–D52 locked). It is **not** committed in this repository
yet — see `requirements/README.md`. Phase cards are read in bounded slices by the line index, never
loaded whole.

## Layout

```
app/                     Android application module (toolchain probe only, no production UI yet)
app/                     Android application module (toolchain probe only, no production UI yet)
requirements/            clause register, role matrix, open business questions, phase map
docs/busfleet/           per-phase audit and decision records
.busfleet_ai/            persistent execution state (NOW/TASKS/EVIDENCE/PHASES)
scripts/env.sh           build environment bootstrap (no root)
```
