# Downloading the current debug build

The workflow `.github/workflows/debug-apk.yml` runs on pushes to `main` and can be
started from GitHub's **Actions → Debug APK (toolchain probe) → Run workflow**.
Open a successful run and download its `busfleet-toolchain-probe-debug-<commit>`
artifact ZIP. It contains `app-debug.apk` and its SHA-256 checksum. GitHub retains
the artifact for 14 days; a failed run produces no successful APK artifact.

This APK is **only the current toolchain probe** (`MainActivity.kt`). It displays
the BusFleet Pro title, but does not implement ticketing, fleet management, accounts,
or other promised business workflows. It is debug signed by the build runner and
is not a release package. A successful CI compilation does not establish Android
runtime, offline, data-integrity or printer behavior. Do not distribute this as a
finished BusFleet Pro application.

First observed GitHub run: [run 47989936819](https://github.com/ajay34230/shekhawats-bus-app/actions/runs/47989936819)
on main commit `eea81b724c041ee3ebfa9fa40d089fa8fd80a160` completed successfully.
The uploaded artifact `busfleet-toolchain-probe-debug-eea81b724c041ee3ebfa9fa40d089fa8fd80a160`
has GitHub artifact ID `16135644085` and was listed at 9,025,793 ZIP bytes.
GitHub reports expiry at 2026-12-22 04:54 UTC. This confirms the debug build and
artifact upload, not installation or operation on a phone.

Build inputs: JDK 17, Android SDK API 34 / build-tools 34.0.0, Gradle 8.9 and the
versions in `build.gradle.kts` and `app/build.gradle.kts`. The workflow has read-only
repository permission, creates no release and uses no repository secrets.
