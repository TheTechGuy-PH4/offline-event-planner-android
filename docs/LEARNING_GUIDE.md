# Learn from this project

## A Java reference that matches the app

**Murach's Android Programming, 2nd Edition**, Joel Murach, ISBN **978-1-890774-93-6**, is a useful companion for this Java and SQLite project. The publisher lists its publication date as December 2015. Use it for the underlying concepts; follow this repository's pinned toolchain and current Android documentation for setup, API changes and testing.

Publisher and contents: https://www.murach.com/shop/murach-s-android-programming-2nd-edition-detail

| Reading focus | Where it appears in this app | A practical exercise |
|---|---|---|
| Chapter 5: layouts and widgets | MainActivity.java, event cards, scrolling and calendar rows | Explain why single-line dates and two-line event counts must fit inside the same row |
| Chapter 6: handling input events | Button actions, text listeners, date selection and editor confirmation | Trace one tap on Save from the screen to the database and back |
| Chapter 13: SQLite records | PlannerDatabase.java, users, events and owner predicates | Create two same-name events, edit one by ID, then verify the other is unchanged |

You do not need this book to build or verify the repository. The code, setup instructions and executable checks are self-contained.

## Current Android references

- [LinearLayout](https://developer.android.com/reference/android/widget/LinearLayout): understand baseline alignment, gravity and child bounds. The maintained calendar disables baseline alignment in date rows because event-count cells span two lines.
- [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel): understand why editor state can survive Activity recreation. Compare that with process termination, which requires another sign-in in this app.
- [SQLite APIs](https://developer.android.com/training/data-storage/sqlite): review schemas, helpers, parameterized queries and cursor lifetime. Android recommends Room for higher-level database access; this educational maintenance edition retains SQLiteOpenHelper to keep its database work close to the course project.
- [Espresso](https://developer.android.com/training/testing/espresso): follow actual user interactions and assertions, including background-worker synchronization and the calendar cell visibility check.

## Suggested walkthrough

1. Read the [original audit](AUDIT_FINDINGS.md) and [class-to-maintained changes](CLASS_TO_MAINTAINED_CHANGES.md).
2. Trace registration through PlannerViewModel, the worker and PlannerDatabase. Identify the stored hash and the in-memory session.
3. Trace event creation, editing and deletion. Identify where the account ID and event ID enter each query.
4. Select a calendar date and explain how the grid count and selected-day event list use the same saved records.
5. Run the checks in [VALIDATION.md](VALIDATION.md), then read a test before changing the behavior it protects.
6. Sign out, use another account, recreate the Activity and restart the app. Explain which information persists and why.

This is an educational local-account application. Its account separation does not imply encrypted SQLite storage or Android OS user isolation; see [data and privacy](DATA_AND_PRIVACY.md).
