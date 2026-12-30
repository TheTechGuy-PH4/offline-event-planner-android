package com.motherland.eventplanner;

import static org.junit.Assert.*;

import android.app.Application;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import java.time.LocalDate;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = Application.class)
public class PlannerDatabaseTest {
  private PlannerDatabase db;
  private static final String PASSWORD = "Local fixture password 2031!";

  @Before
  public void setup() {
    db = new PlannerDatabase(RuntimeEnvironment.getApplication(), null);
  }

  @After
  public void close() {
    db.close();
  }

  private EventRecord event(String title) {
    return new EventRecord(0, title, LocalDate.of(2031, 5, 14), "Sample notes");
  }

  @Test
  public void registerAuthenticateAndCanonicalDuplicateHandling() {
    PlannerDatabase.User user = db.register(" Alex.River ", PASSWORD);
    assertNotNull(user);
    assertEquals("alex.river", user.username);
    assertNull(db.register("ALEX.RIVER", PASSWORD));
    assertEquals(user.id, db.authenticate("Alex.River", PASSWORD).id);
    assertNull(db.authenticate("Alex.River", "Wrong fixture password"));
    assertNull(db.authenticate("unknown", PASSWORD));
    assertNull(db.authenticate("' OR 1=1", PASSWORD));
  }

  @Test
  public void databaseDoesNotStoreThePlaintextPassword() {
    db.register("alex.river", PASSWORD);
    try (Cursor cursor =
        db.getReadableDatabase().rawQuery("SELECT password_hash FROM users", null)) {
      assertTrue(cursor.moveToFirst());
      assertNotEquals(PASSWORD, cursor.getString(0));
      assertTrue(cursor.getString(0).startsWith("pbkdf2-sha256$600000$"));
    }
  }

  @Test
  public void invalidRegistrationDoesNotInsertAnAccount() {
    assertThrows(IllegalArgumentException.class, () -> db.register("bad user", PASSWORD));
    assertThrows(IllegalArgumentException.class, () -> db.register("alex.river", "short"));
    try (Cursor cursor = db.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM users", null)) {
      assertTrue(cursor.moveToFirst());
      assertEquals(0, cursor.getInt(0));
    }
  }

  @Test
  public void duplicateEventNamesStillHaveIndependentIdsAndTargetedUpdates() {
    long owner = db.register("alex.river", PASSWORD).id;
    long first = db.add(owner, event("Team review")), second = db.add(owner, event("Team review"));
    assertNotEquals(first, second);
    assertTrue(db.update(owner, first, event("Updated review")));
    assertEquals("Team review", db.find(owner, second).title);
    assertEquals("Updated review", db.find(owner, first).title);
    assertTrue(db.delete(owner, first));
    assertFalse(db.delete(owner, first));
    assertEquals(1, db.list(owner).size());
    assertNotNull(db.find(owner, second));
  }

  @Test
  public void everyReadAndMutationIsScopedToItsOwner() {
    long first = db.register("alex.river", PASSWORD).id,
        second = db.register("sam.lake", PASSWORD).id;
    long id = db.add(first, event("Private review"));
    assertTrue(db.list(second).isEmpty());
    assertNull(db.find(second, id));
    assertFalse(db.update(second, id, event("Wrong account")));
    assertFalse(db.delete(second, id));
    assertEquals("Private review", db.find(first, id).title);
  }

  @Test
  public void missingEventsDoNotReportSuccessfulUpdatesOrDeletes() {
    long owner = db.register("alex.river", PASSWORD).id;
    assertFalse(db.update(owner, 9999, event("Missing")));
    assertFalse(db.delete(owner, 9999));
    assertNull(db.find(owner, 9999));
  }

  @Test
  public void foreignKeysPreventEventsWithoutAnAccount() {
    assertThrows(SQLiteConstraintException.class, () -> db.add(9999, event("Orphan")));
  }

  @Test
  public void dateOrderingAndLiteralTextSurviveStorage() {
    long owner = db.register("alex.river", PASSWORD).id;
    db.add(owner, new EventRecord(0, "Later", LocalDate.of(2031, 10, 2), "Notes"));
    db.add(
        owner,
        new EventRecord(
            0, "Team's review", LocalDate.of(2030, 12, 1), "<script>literal notes</script>"));
    List<EventRecord> events = db.list(owner);
    assertEquals("Team's review", events.get(0).title);
    assertEquals("<script>literal notes</script>", events.get(0).details);
    assertEquals("Later", events.get(1).title);
  }

  @Test
  public void anUnsupportedUpgradeDoesNotDropData() {
    long owner = db.register("alex.river", PASSWORD).id;
    db.add(owner, event("Keep this"));
    assertThrows(IllegalStateException.class, () -> db.onUpgrade(db.getWritableDatabase(), 1, 2));
    assertEquals(1, db.list(owner).size());
  }

  @Test
  public void storedRecordsSurviveClosingAndReopeningTheFile() {
    String name = "persistence-test.db";
    Application context = RuntimeEnvironment.getApplication();
    context.deleteDatabase(name);
    try (PlannerDatabase first = new PlannerDatabase(context, name)) {
      long owner = first.register("alex.river", PASSWORD).id;
      first.add(owner, event("Persisted review"));
    }
    try (PlannerDatabase second = new PlannerDatabase(context, name)) {
      long owner = second.authenticate("alex.river", PASSWORD).id;
      assertEquals("Persisted review", second.list(owner).get(0).title);
    } finally {
      context.deleteDatabase(name);
    }
  }
}
