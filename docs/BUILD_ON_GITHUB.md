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

Build inputs: JDK 17, Android SDK API 34 / build-tools 34.0.0, Gradle 8.9 and the
versions in `build.gradle.kts` and `app/build.gradle.kts`. The workflow has read-only
repository permission, creates no release and uses no repository secrets.
