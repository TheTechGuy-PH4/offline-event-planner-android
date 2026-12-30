# Validation record

The maintained build separates three kinds of evidence:

1. JVM tests for event/account validation, password encoding and calendar arithmetic.
2. Robolectric database tests for the maintained SQLite APIs, owner predicates and persistence.
3. Instrumented tests running the actual app on an Android emulator, including registration, event CRUD, account separation, draft recreation and real screenshots.

CI also verifies the original archive/member hashes, runs Android lint and builds both the debug APK and its test APK. Declared minimum API 28 and compile/target API 36 are configuration values; the instrumented workflow is explicitly tested on API 35. This does not certify every Android version, screen size, physical device or accessibility configuration.

Exact tested commits, CI outcomes and screenshot hashes are recorded after the remote runs complete. The screenshots use fictional fixture accounts and events, not personal data or reconstructed historical course outputs. The original ZIP is preserved as evidence but its generated APK/build caches are not the maintained build inputs.
