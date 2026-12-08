# Test and verification status

## Run in this code-first pass

- `python3 scripts/check-local-schema.py` — PASS. Executes the SQLite DDL from the Android database helper in an in-memory database, then checks repeated route-stop occurrences, retained fare revisions, ticket name snapshots, single-reversal constraints and a two-step ticket reversal chain.
- `git diff --check` — PASS.

## Not run

- Kotlin/Android compile — NOT RUN. `gradle :app:compileDebugKotlin --no-daemon` could not start because `gradle` is not on PATH (E-086). No toolchain installation/probe was repeated.
- JUnit Money/DateTimes test sources — NOT RUN.
- APK build/package — DEFERRED per owner direction.
- Emulator/phone, restart/recovery, notifications, Bluetooth/USB/Wi-Fi printer or physical receipt checks — NOT RUN.

The schema script is a SQLite DDL check. It does not verify Kotlin compilation, Android integration, transaction behavior in the repository class, app UI or device behavior.
