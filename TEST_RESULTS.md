# Test and verification status

## Current APK checkpoint

- GitHub Actions run [48118135174](https://github.com/ajay34230/shekhawats-bus-app/actions/runs/48118135174) — PASS for commit `4eec2458ca30b2fbef18a031959a78b9c133b6c1`. It compiled and assembled `:app:assembleDebug`, generated an APK SHA-256 file and uploaded artifact `16192743046` (`busfleet-pro-debug-4eec2458ca30b2fbef18a031959a78b9c133b6c1`). This build includes the pending ticket collection and dashboard accounting correction. It is a debug APK, not a signed release or device-tested app.

## Run in the code pass

- `python3 scripts/check-local-schema.py` — PASS. Executes the SQLite DDL from the Android database helper in an in-memory database, then checks repeated route-stop occurrences, retained fare revisions, ticket name snapshots, single-reversal constraints and a two-step ticket reversal chain.
- `git diff --check` — PASS.

## Not run

- Local JUnit Money/DateTimes test sources — NOT RUN; Gradle is unavailable in the workspace.
- One small follow-up preserves the sale-time payment method during collection so financial reversal chains can restore the original ticket state. It is local and pending the next CI build.
- JUnit Money/DateTimes test sources — NOT RUN.
- Emulator/phone install, offline operation, restart/recovery, notifications, Bluetooth/USB/Wi-Fi printer or physical receipt checks — NOT RUN.
- Emulator/phone, restart/recovery, notifications, Bluetooth/USB/Wi-Fi printer or physical receipt checks — NOT RUN.

The schema script is a SQLite DDL check. It does not verify Kotlin compilation, Android integration, transaction behavior in the repository class, app UI or device behavior.
