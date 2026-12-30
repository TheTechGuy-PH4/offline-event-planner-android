package com.motherland.eventplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** SQLite access is owned by the application and invoked on its serial worker. */
final class PlannerDatabase extends SQLiteOpenHelper {
  static final String DATABASE_NAME = "offline_event_planner.db";

  static final class User {
    final long id;
    final String username;

    User(long id, String username) {
      this.id = id;
      this.username = username;
    }
  }

  PlannerDatabase(Context context) {
    this(context, DATABASE_NAME);
  }

  PlannerDatabase(Context context, String name) {
    super(context, name, null, 1);
  }

  @Override
  public void onConfigure(SQLiteDatabase db) {
    db.setForeignKeyConstraintsEnabled(true);
  }

  @Override
  public void onCreate(SQLiteDatabase db) {
    db.execSQL(
        "CREATE TABLE users (_id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE,"
            + " password_hash TEXT NOT NULL)");
    db.execSQL(
        "CREATE TABLE events (_id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL"
            + " REFERENCES users(_id) ON DELETE CASCADE, title TEXT NOT NULL"
            + " CHECK(length(trim(title)) BETWEEN 1 AND 80), event_date TEXT NOT NULL, details TEXT"
            + " NOT NULL DEFAULT '')");
    db.execSQL("CREATE INDEX events_by_owner_date ON events(user_id, event_date, _id)");
  }

  @Override
  public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    throw new IllegalStateException(
        "An explicit data migration is required; existing records were not dropped.");
  }

  User register(String username, String password) {
    String canonical = Validation.username(username);
    String encoded = PasswordHasher.hash(password);
    ContentValues values = new ContentValues();
    values.put("username", canonical);
    values.put("password_hash", encoded);
    try {
      return new User(getWritableDatabase().insertOrThrow("users", null, values), canonical);
    } catch (SQLiteConstraintException duplicate) {
      return null;
    }
  }

  User authenticate(String username, String password) {
    final String canonical;
    try {
      canonical = Validation.username(username);
    } catch (IllegalArgumentException invalid) {
      return null;
    }
    try (Cursor cursor =
        getReadableDatabase()
            .query(
                "users",
                new String[] {"_id", "password_hash"},
                "username=?",
                new String[] {canonical},
                null,
                null,
                null)) {
      if (!cursor.moveToFirst() || !PasswordHasher.verify(password, cursor.getString(1)))
        return null;
      return new User(cursor.getLong(0), canonical);
    }
  }

  List<EventRecord> list(long userId) {
    List<EventRecord> events = new ArrayList<>();
    try (Cursor cursor =
        getReadableDatabase()
            .query(
                "events",
                null,
                "user_id=?",
                new String[] {String.valueOf(userId)},
                null,
                null,
                "event_date ASC, _id ASC")) {
      while (cursor.moveToNext()) events.add(read(cursor));
    }
    return events;
  }

  EventRecord find(long userId, long eventId) {
    try (Cursor cursor =
        getReadableDatabase()
            .query("events", null, "user_id=? AND _id=?", ids(userId, eventId), null, null, null)) {
      return cursor.moveToFirst() ? read(cursor) : null;
    }
  }

  long add(long userId, EventRecord event) {
    ContentValues values = values(event);
    values.put("user_id", userId);
    return getWritableDatabase().insertOrThrow("events", null, values);
  }

  boolean update(long userId, long eventId, EventRecord event) {
    return getWritableDatabase()
            .update("events", values(event), "user_id=? AND _id=?", ids(userId, eventId))
        == 1;
  }

  boolean delete(long userId, long eventId) {
    return getWritableDatabase().delete("events", "user_id=? AND _id=?", ids(userId, eventId)) == 1;
  }

  private static String[] ids(long userId, long eventId) {
    return new String[] {String.valueOf(userId), String.valueOf(eventId)};
  }

  private static ContentValues values(EventRecord event) {
    ContentValues values = new ContentValues();
    values.put("title", event.title);
    values.put("event_date", event.date.toString());
    values.put("details", event.details);
    return values;
  }

  private static EventRecord read(Cursor cursor) {
    return new EventRecord(
        cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
        cursor.getString(cursor.getColumnIndexOrThrow("title")),
        LocalDate.parse(cursor.getString(cursor.getColumnIndexOrThrow("event_date"))),
        cursor.getString(cursor.getColumnIndexOrThrow("details")));
  }
}
