# From course submission to maintained Android app

| Area | Original packaged work | Maintained edition |
|---|---|---|
| Repository | ZIP plus reflection | Browsable Android project plus the unchanged ZIP |
| Language/storage | Java, Android views, SQLiteOpenHelper | Java, native/Material views, lifecycle ViewModel, SQLiteOpenHelper |
| App identity | `com.example.et_final` | `com.motherland.eventplanner`, installed separately |
| Accounts | Text passwords and bypassable navigation | Salted password hashes, guarded navigation and process-memory sessions |
| Event ownership | One shared event table | Per-account ownership checked in every repository read/mutation |
| Create/edit/delete | Quick-add, name-based update, incomplete form, no delete | Validated complete form, ID-based update and confirmed deletion |
| Calendar | Unlinked month view and toast | Monday-first grid, date counts and selected-day records |
| Dates | Free text or absent on quick-added events | Date picker and validated date-only values |
| Activity recreation | Draft/session behavior not established by tests | ViewModel-retained draft; password fields deliberately not restored |
| Build | AGP 7.2.2, Gradle 7.3.3, compile/target API 32 | AGP 8.13.2, Gradle 8.13, compile/target API 36; declared minimum remains API 28 |
| Verification | Generated addition assertion and package-name example | Domain, database and real emulator workflow checks |

The maintained version deliberately does not import the original global event table or copy its plaintext account records. No assignment grade, historical user outcome, original runtime reproduction or Play Store release is asserted. The original project remains available for direct comparison.
