# Building the current debug app

The workflow `.github/workflows/debug-apk.yml` runs on pushes to `main` and `feature/**`
and can be started from GitHub Actions. It runs JVM unit tests and assembles the
debug APK.
Open a successful run and download its `busfleet-core-debug-<commit>`
artifact ZIP. It contains `app-debug.apk` and its SHA-256 checksum. GitHub retains
the artifact for 14 days; a failed run produces no successful APK artifact.

The current core build implements local fleet, stops, routes, fare rows, income,
expenses, cashbook, financial record corrections, dashboard totals and due-date
reminders. Ticket issuance, print dispatch, scheduled notifications, advanced reports,
online sync, and other later modules remain incomplete or placeholders. The APK is
debug signed and is not a release package. CI compilation and JVM tests do not establish
installation, Android runtime behavior, backup/restore, or physical printer behavior.

The earlier toolchain-probe build is historical and is not a product build.

## Core app APK, 2026-12-08

The core feature branch build [run 48125696524](https://github.com/ajay34230/shekhawats-bus-app/actions/runs/48125696524)
passed `:app:testDebugUnitTest` and `:app:assembleDebug` and uploaded artifact
`busfleet-core-debug-8d9c6289bad713b37e9ca12cc2a50aa18880da53` (artifact ID
`16197184230`, expires 2026-12-22). The APK SHA-256 is
`703966c3cd81cb03d9d094e3a9daf4f1c7c7cae4215f3bed66b1119d836ad1a7`.
The build was not installed or launched on a phone or emulator.

Build inputs: JDK 17, Android SDK API 34 / build-tools 34.0.0, Gradle 8.9 and the
versions in `build.gradle.kts` and `app/build.gradle.kts`. The workflow has read-only
repository permission, creates no release and uses no repository secrets.
