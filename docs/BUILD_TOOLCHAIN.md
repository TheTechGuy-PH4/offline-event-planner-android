# Build and lint policy

The maintained edition pins AGP 8.13.2, Gradle 8.13, SDK platform 36 and Build Tools 35.0.0, with JDK 21 used for verification. It retains Java and the original declared minimum API 28. These are selected compatible versions, not a claim to use every dependency's newest release.

The Gradle Wrapper checks its distribution SHA-256. Android and test dependencies have explicit versions in `app/build.gradle`. The upstream [AGP compatibility table](https://developer.android.com/build/releases/agp-8-13-0-release-notes) documents the toolchain's SDK/Gradle/JDK requirements.

Android lint treats enabled warnings as errors. Four informational version/target-update detectors (`AndroidGradlePluginVersion`, `GradleDependency`, `NewerVersionAvailable`, `OldTargetApi`) are disabled because the build intentionally pins this tested set rather than automatically following new SDK/plugin/library releases. This is not a dependency vulnerability scan or a claim of zero known vulnerabilities. Any dependency upgrade requires repeating build, lint, unit/database and emulator checks.

The manifest's `tools:targetApi="33"` documents that the predictive-back opt-in attribute is intentionally ignored below API 33; AndroidX supplies the older back-dispatch path. The adaptive icon supplies a monochrome layer for API 33+, with its API scope documented; older launchers retain the color layers. The device workflow is explicitly API 35; broader physical-device and SDK coverage is not claimed.

The CI runner also has newer Android SDKs installed, so its `OldTargetApi` update advisory can differ from a machine with only SDK 36. This project intentionally targets API 36 under the documented AGP toolchain. It does not assert API 37 behavior or current Play Store target-policy compliance. That advisory is tracked here rather than hidden by a generated lint baseline.
