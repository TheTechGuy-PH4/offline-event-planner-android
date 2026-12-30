# Validation record

The maintained build separates three kinds of evidence:

1. JVM tests for event/account validation, password encoding and calendar arithmetic.
2. Robolectric database tests for the maintained SQLite APIs, owner predicates and persistence.
3. Instrumented tests running the actual app on an Android emulator, including registration, event CRUD, account separation, draft recreation and real screenshots.

CI also verifies the original archive/member hashes, runs Android lint and builds both the debug APK and its test APK. Declared minimum API 28 and compile/target API 36 are configuration values; the instrumented workflow is explicitly tested on API 35. This does not certify every Android version, screen size, physical device or accessibility configuration.

Exact tested commits, CI outcomes and screenshot hashes are recorded after the remote runs complete. The screenshots use fictional fixture accounts and events, not personal data or reconstructed historical course outputs. The original ZIP is preserved as evidence but its generated APK/build caches are not the maintained build inputs.

## Local build verification — 2026-12-30

The 23 JVM tests passed with zero failures or errors: 11 domain/calendar cases, two password-format cases and 10 Robolectric database cases. The app and instrumentation APKs compiled. Enabled lint checks reported no issues under the policy documented in [BUILD_TOOLCHAIN.md](BUILD_TOOLCHAIN.md). The original archive audit verified both repository files and all 674 ZIP members.

The local toolchain uses JDK 21.0.13.1, Gradle 8.13, AGP 8.13.2, platform 36 and Build Tools 35.0.0. Upstream Gradle deprecation notices remain visible; no Gradle 9 compatibility is claimed. Emulator checks and screenshots are recorded from GitHub Actions rather than fabricated locally.
