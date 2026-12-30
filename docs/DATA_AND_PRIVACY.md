# Local data and account behavior

The maintained application has its own Android application ID and SQLite database. It neither opens nor migrates the original course app's `EventTracker.db`. This permits side-by-side installation and avoids assigning the original ownerless events to an arbitrary account.

## Stored records

- Users have an integer ID, canonical username and salted password hash.
- Events have an integer ID, required owner ID, trimmed title, ISO calendar date and optional notes.
- The owner/date index supports chronological account reads. Foreign keys reject ownerless inserts.
- Edits and deletions include both event ID and owner ID in their predicates. Event titles are not identifiers.
- Dates have no time-of-day or timezone component. They represent the day selected in the app.

Passwords use the established Java `PBKDF2WithHmacSHA256` API with a fresh 16-byte random salt, 600,000 iterations and a 256-bit derived value. The encoded algorithm/iteration/salt/hash value is stored; the original password is not. Password hashing runs on the application worker, not the UI thread. The app does not claim to encrypt its SQLite event records or provide resistance to a compromised/rooted device.

The authenticated session exists in application memory. Activity recreation retains it, while a process restart requires another sign-in. Signing out clears the cached events, editor values and calendar focus. Saved database records remain. Password fields disable saved view state, and passwords are not placed in preferences or an Activity state bundle by application code.

The main app declares no internet, SMS, Android Calendar or other dangerous runtime permissions. It does not send messages or schedule alarms. Backup/transfer exclusions are configured, but those settings are not a substitute for device security or an independent security assessment.

This is an in-app local profile model, not Android OS user isolation or a remotely authenticated service. There is no password-recovery service, cloud sync, encrypted export, remote account revocation or automatic background lock. Clearing Android app storage or uninstalling the app removes its local data; the project does not perform that action automatically.

## Database versioning

The maintained schema starts at version 1 under its new app identity. Its upgrade handler refuses an unspecified future migration instead of dropping tables. A future schema change must supply and test an explicit migration. Tests verify that the current refusal path leaves existing records intact; they do not establish a migration from the legacy course schema.
