# Test and verification status

## Current APK checkpoint

- GitHub Actions run [48116705169](https://github.com/ajay34230/shekhawats-bus-app/actions/runs/48116705169) — PASS for commit `9a1a9bcd89a852637d491a61d68b4a2c82a2fc09`. It assembled `:app:assembleDebug`, generated an APK SHA-256 file and uploaded artifact `16192028562` (`busfleet-pro-debug-9a1a9bcd89a852637d491a61d68b4a2c82a2fc09`). This is a debug APK for the current core app, not a signed release or device-tested app.

## Run in the code pass

- `python3 scripts/check-local-schema.py` — PASS. Executes the SQLite DDL from the Android database helper in an in-memory database, then checks repeated route-stop occurrences, retained fare revisions, ticket name snapshots, single-reversal constraints and a two-step ticket reversal chain.
- `git diff --check` — PASS.

## Not run

- Kotlin/Android compile on the updated ticket-collection source — PENDING. The successful APK above predates the latest collection/dashboard accounting changes; rebuild the branch before treating those changes as build-verified.
- JUnit Money/DateTimes test sources — NOT RUN.
- Emulator/phone install, offline operation, restart/recovery, notifications, Bluetooth/USB/Wi-Fi printer or physical receipt checks — NOT RUN.
- Emulator/phone, restart/recovery, notifications, Bluetooth/USB/Wi-Fi printer or physical receipt checks — NOT RUN.

The schema script is a SQLite DDL check. It does not verify Kotlin compilation, Android integration, transaction behavior in the repository class, app UI or device behavior.
