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

## Hindi-enabled core build, 2026-12-08

GitHub Actions [run 48130280136](https://github.com/ajay34230/shekhawats-bus-app/actions/runs/48130280136)
on commit `cb94c9c1ee4fe6db2ff11935a125b6ce9bd75577` passed the JVM unit tests and
`:app:assembleDebug`. Artifact `busfleet-core-debug-cb94c9c1ee4fe6db2ff11935a125b6ce9bd75577`
(ID `16200345464`, expires 2026-12-22) contains the Hindi-enabled debug app. APK
SHA-256: `e685b469d2c635c3c3fe512ca826c2e603cbe4d7fbae9482db253a3d6b0c7058`.
It has not been installed or checked on a phone or emulator.

## Room-backed reminder build, 2026-12-08

PR #23 CI run [48135593489](https://github.com/ajay34230/shekhawats-bus-app/actions/runs/48135593489)
passed `:app:testDebugUnitTest` and `:app:assembleDebug`. Room KSP generated schema
version 1; the debug artifact is `16202626532` (expires 2026-12-22). APK SHA-256:
`33c52fdb87596e5b182610766eb690e5e1f667a850fad957f4d6ed75e5b72923`. CI did not
install the app or verify legacy-data migration, reboot recovery, permission prompts,
notification timing, or device accessibility.
