# Engineering development record

## 2026-12-30 — Audit and maintained edition

- Original main: `4109edac552781a513f8740670af7df7848daab0`.
- Preserved the original ZIP and README, with byte/hash verification of all 674 file members.
- Opened the source from the ZIP for review; generated caches and machine-specific SDK paths remain archived.
- Retained Java and SQLite while completing event deletion, event-bound editing and calendar integration.
- Repaired authentication gates, plaintext password storage, shared-account data and false-success update handling.
- Introduced a separate app identity/database rather than silently migrating the legacy ownerless records.
- Added retained screen/editor state and background database/password execution.
- Pinned the Android toolchain, generated a distribution-checksummed Gradle wrapper, and added JVM/database/emulator checks.
- Proposed name: `offline-event-planner-android`. Repository visibility stays private.
- Test results and actual emulator captures are recorded separately from historical coursework.

## CI infrastructure correction

- Run `52816314504` compiled both APKs, passed the JVM/database tests and lint, and verified the archive. Its emulator did not start: the runner had 6,485 MB free while the default virtual-device userdata allocation required 7,373 MB. No device tests or screenshots ran in that attempt.
- Limited the disposable emulator userdata partition to 2,048 MB and its boot wait to 300 seconds. Added a device logcat capture for subsequent test diagnostics. Application behavior and test assertions are unchanged by this infrastructure correction.
- An earlier CI attempt exposed the runner's newer-target advisory; the four documented version/target advisory detectors are excluded while functional lint checks remain fatal.

- Run 52819131336 confirmed that the current API 35 base image still required its 6 GiB userdata partition despite a smaller configured allocation. It again stopped before device tests. The workflow now explicitly allocates 6 GiB, removes unused NDK/CMake/.NET toolchains from the disposable Java-only CI runner, and requires at least 10 GiB free before emulator launch. No user workstation cleanup is performed.

## First actual device execution

- Run 52821003614 booted the API 35 emulator after cleanup left approximately 20 GiB free. All 23 JVM/database tests and lint passed; six of seven device workflows passed.
- The calendar capture case attempted to click a partly clipped day cell. Added an explicit scroll to the date before its actual Espresso click. Selected-date and selected-event assertions remain in place; no assertions were removed.
- The emulator action executes script lines in separate shells. Moved the storage check and the test/logcat sequence into explicit Bash scripts so shell state, traps and failure handling apply to each complete sequence.
- Inspected the locally compiled debug APK permission table: it requests only AndroidX's app-local signature-protected receiver permission, with no Internet, SMS, Calendar or dangerous runtime permission.

## Calendar layout correction

- Run 52822737750 again passed all JVM/database checks and six device workflows; the count-bearing day cell remained clipped even after scrolling.
- Inspection identified a real layout issue: baseline alignment in a horizontal calendar row displaced two-line event-count cells below the row bounds. Disabled baseline alignment for calendar rows so fixed-height date cells remain fully inside their rows.
- Retained the real scroll/click interaction and strengthened it with an explicit complete-visibility assertion. This supersedes the earlier assumption that the failure was only a test-navigation issue.

- After workspace recovery, repeated the local build against f64ecaa0: all 23 JVM tests, enabled lint checks, and both APK builds passed. A local Robolectric SDK download initially failed with the workspace proxy unset; restoring the workspace connection settings resolved it without changing application or test code.
- Added a Java/SQLite reading guide with verified publisher details and current Android documentation. The reference book is optional and is not a build dependency.

## Device test success and capture-export correction

- Run 52856498212 passed all 23 JVM/database tests, all seven real Android workflows, and lint. The calendar visibility regression passed after the layout repair.
- The overall workflow then failed because the capture exporter tried to use run-as after Gradle had uninstalled the tested APK. Header validation correctly rejected the resulting error text instead of accepting it as an image.
- Updated instrumented captures to use Android shell screencap in a shell-owned, fixture-only Downloads directory, decode each PNG during the test, and pull it after Gradle cleanup. The production app gains no storage or other permission. CI removes only that fixture-capture directory before each device run.

## Screenshot review and screen-focus polish

- Run 52858623476 passed the full pipeline, all 30 checks and four valid PNG exports. Its artifact SHA-256 is de449ce07cad0cb844c11f290549f581603246c3df7c7d36b122682fdc00da7c.
- Actual image review found stale keyboard/focus panning: the header could move partly off-screen when replacing a form with another screen. Gave the stable root container touch-mode focus and clear outgoing focus before replacing its children. Added a complete header-visibility assertion before every capture.
- Shortened the password hint to fit a phone-width input while retaining the same 12–128 character validation. No account, event or data-storage rules changed.
- The reviewed intermediate images are retained with the workflow artifact; final committed captures identify their own tested source and run.

## Verified maintained edition

- Tested source: a346714d67b045e1389d05087cf206332de11f98; workflow 52860404293 completed successfully.
- Verified the retained XML: 23 JVM/database tests and seven instrumented workflows passed with no failures, errors or skips.
- Reviewed all four native emulator captures and recorded their unmodified hashes, dimensions and source provenance.
- Preserved original archive/README blobs and all 674 inventoried ZIP members.
- Published the learning guide, build instructions, source audit, change record, captures and machine-readable validation evidence.
- Repository visibility remains private. Proposed name: offline-event-planner-android.
