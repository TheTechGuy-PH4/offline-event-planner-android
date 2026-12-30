# Offline Event Planner for Android

A native **Java and SQLite Android app** for keeping personal events on one device. Create a local account, add events with a date and optional notes, browse the event-card grid, and select a calendar day to see its plans.

This maintains Phillip Hogan's undergraduate **CS360 — Mobile Architecture and Programming** project at Southern New Hampshire University. The original repository contained a ZIP and a short course reflection. The maintained edition exposes browsable source, completes event deletion and calendar integration, and repairs account and data-handling issues.

## App preview

Actual Android emulator captures with fictional local account and event data:

| Event grid | Connected calendar |
|---|---|
| <img src="docs/screenshots/events.png" alt="Saved fictional events shown as dated cards" width="320"> | <img src="docs/screenshots/calendar.png" alt="May 2031 calendar with saved-event counts and a selected day" width="320"> |

[Sign-in screen](docs/screenshots/login.png) · [Event editor](docs/screenshots/editor.png) · [Capture provenance](docs/screenshots/provenance.json)

## What the app does

- Creates and signs in to local, device-only accounts.
- Keeps each account's event queries and changes scoped to that account.
- Adds, edits and deletes events by a stable database ID; matching titles can coexist.
- Shows saved events in a responsive card grid and a Monday-first calendar.
- Marks calendar days that have events and shows the selected day's records.
- Keeps unsaved editor text through Activity recreation and asks before discarding it.

The app does not send SMS, synchronize with a cloud service, request Android Calendar access, or schedule background reminders. Those features were not implemented in the provided source and are not claimed here. Dates are calendar days, not appointment times or timezone-adjusted timestamps.

## Open and build

Use **JDK 21**, Android SDK platform **36**, SDK Build Tools **35.0.0**, and an Android 9/API 28 or newer device or emulator. The repository includes a Gradle **8.13** wrapper with its distribution checksum; Android Gradle Plugin is pinned to **8.13.2**.

In Android Studio:

1. Open the repository root, not `archive/coursework/`.
2. Select JDK 21 as the project's Gradle JDK and install the specified SDK packages.
3. Sync Gradle and run the `app` configuration on a device or emulator.
4. Create your own local account. There is no shared default login or preloaded personal data.

From a Linux/WSL terminal with a Linux Android SDK configured:

```bash
export ANDROID_HOME="/path/to/your/linux/android-sdk"
export JAVA_HOME="/path/to/your/jdk-21"
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug
```

On Windows, use `gradlew.bat` and a Windows Android SDK. A Windows SDK directory is not interchangeable with a Linux SDK inside WSL. Android Studio on Windows is a straightforward option for running the emulator.

The debug APK is built at `app/build/outputs/apk/debug/app-debug.apk`. With a connected test device:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Use the planner

| Screen or value | Meaning |
|---|---|
| Local account | A profile stored by this app on this device; it is not an online identity |
| Events | All saved events for the signed-in account, ordered by date and database ID |
| Event date | A whole calendar day, saved as `YYYY-MM-DD`; moving between timezones does not shift it |
| Notes | Optional text associated with that event, not a reminder instruction |
| Calendar dot/count | Number of this account's events on that day |
| Sign out | Clears the in-memory session and visible account data; saved events remain in SQLite |

Usernames are case-insensitive and use 3–32 letters, digits, dots, underscores or hyphens. New passwords require 12–128 characters and cannot be entirely whitespace. Titles require 1–80 trimmed characters, notes allow up to 2,000 characters, and dates range from 1900 through 2100. Past events are allowed.

Activity recreation retains the signed-in process session and editor draft. Password fields are not restored on recreation. A process restart requires signing in again. The app does not provide password recovery, data export, cross-device accounts or an automatic background lock.

## Verification

```bash
python3 scripts/audit_originals.py
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
./gradlew --no-daemon connectedDebugAndroidTest
```

Use a disposable Android emulator for instrumented checks: the tests reset this maintained app's local database and create fictional fixture records and capture files. The last command requires that emulator to be running. Tests cover validation, password storage, account separation, targeted event changes, persistence, calendar alignment, UI workflows and draft recreation. CI runs the instrumented workflows on an Android API 35 emulator and captures actual app screens. Exact outcomes and screenshot provenance are recorded in [validation](docs/VALIDATION.md).

## What is preserved

The original [`ET_FINAL.zip`](archive/coursework/ET_FINAL.zip) and README remain byte-for-byte in `archive/coursework/`. All **674 file members** inside the original ZIP are inventoried and verified, including source, resources, IDE configuration and historical generated output. The maintained build does not depend on the old generated files.

The maintained app uses the separate application ID **`com.motherland.eventplanner`**. It can be installed alongside the original `com.example.et_final` app and does not overwrite or automatically migrate its database. The original schema did not identify event owners and stored account passwords as text; assigning those events to accounts requires an explicit future migration decision.

## Architecture and audit record

| Component | Responsibility |
|---|---|
| `MainActivity` | Native Java views, account screens, editor, event grid and calendar |
| `PlannerViewModel` | Screen state, retained editor draft, account-aware actions and UI notifications |
| `PlannerApplication` | Process-memory session and a serial worker for database/password operations |
| `PlannerDatabase` | Parameterized SQLite queries, foreign keys and ID/owner-scoped mutations |
| Domain helpers | Date/title validation, Monday-first calendar cells and platform password hashing |

[Learning guide and book](docs/LEARNING_GUIDE.md) · [Audit findings](docs/AUDIT_FINDINGS.md) · [Class-to-maintained changes](docs/CLASS_TO_MAINTAINED_CHANGES.md) · [Data and privacy](docs/DATA_AND_PRIVACY.md) · [Engineering log](docs/ENGINEERING_LOG.md) · [Attribution](NOTICE.md)

This is a maintained educational portfolio app. Local profile separation is not Android OS user isolation or encrypted database storage. The app relies on Android's application sandbox, opts out of backup/transfer in its configuration, and makes no production-security or Play Store publication claim.
