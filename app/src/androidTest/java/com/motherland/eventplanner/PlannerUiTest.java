package com.motherland.eventplanner;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.widget.DatePicker;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.IdlingRegistry;
import androidx.test.espresso.IdlingResource;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.YearMonth;
import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class PlannerUiTest {
  private static final String PASSWORD = "Local fixture password 2031!";
  private PlannerApplication app;
  private ActivityScenario<MainActivity> scenario;
  private BusyResource idler;
  private PlannerViewModel model;

  @Before
  public void setup() {
    app = ApplicationProvider.getApplicationContext();
    app.session = null;
    app.database().close();
    app.deleteDatabase(PlannerDatabase.DATABASE_NAME);
    scenario = ActivityScenario.launch(MainActivity.class);
    scenario.onActivity(
        activity -> {
          model = new ViewModelProvider(activity).get(PlannerViewModel.class);
          idler = new BusyResource(model);
        });
    IdlingRegistry.getInstance().register(idler);
  }

  @After
  public void close() {
    IdlingRegistry.getInstance().unregister(idler);
    scenario.onActivity(activity -> idler.close());
    scenario.close();
    app.session = null;
    app.database().close();
  }

  private void fill(int id, String value) {
    onView(withId(id)).perform(scrollTo(), replaceText(value), closeSoftKeyboard());
  }

  private void register(String username) {
    onView(withId(R.id.auth_switch)).perform(scrollTo(), click());
    fill(R.id.username, username);
    fill(R.id.password, PASSWORD);
    fill(R.id.confirm_password, PASSWORD);
    onView(withId(R.id.auth_primary)).perform(scrollTo(), click());
    onView(withId(R.id.add_event)).check(matches(isDisplayed()));
  }

  private void login(String username) {
    fill(R.id.username, username);
    fill(R.id.password, PASSWORD);
    onView(withId(R.id.auth_primary)).perform(scrollTo(), click());
    onView(withId(R.id.add_event)).check(matches(isDisplayed()));
  }

  private void chooseDate(int year, int month, int day) {
    onView(withId(R.id.event_date)).perform(scrollTo(), click());
    onView(isAssignableFrom(DatePicker.class))
        .perform(
            new ViewAction() {
              @Override
              public Matcher<View> getConstraints() {
                return isAssignableFrom(DatePicker.class);
              }

              @Override
              public String getDescription() {
                return "Choose an explicit date in the native date picker";
              }

              @Override
              public void perform(UiController ui, View view) {
                ((DatePicker) view).updateDate(year, month - 1, day);
                ui.loopMainThreadUntilIdle();
              }
            });
    onView(withId(android.R.id.button1)).perform(click());
  }

  private void add(String title) {
    onView(withId(R.id.add_event)).perform(click());
    fill(R.id.event_title, title);
    chooseDate(2031, 5, 14);
    fill(R.id.event_notes, "Fictional event for the automated workflow.");
    onView(withId(R.id.save_event)).perform(scrollTo(), click());
  }

  @Test
  public void registrationAndActualCreateEditDeleteFlow() {
    register("alex.river");
    add("Team review");
    onView(withText("Team review")).check(matches(isDisplayed()));
    onView(withContentDescription("Edit Team review")).perform(click());
    fill(R.id.event_title, "Updated review");
    onView(withId(R.id.save_event)).perform(scrollTo(), click());
    onView(withText("Updated review")).check(matches(isDisplayed()));
    onView(withText("Team review")).check(doesNotExist());
    onView(withContentDescription("Edit Updated review")).perform(click());
    onView(withId(R.id.delete_event)).perform(scrollTo(), click());
    onView(withText(R.string.delete_confirm)).perform(click());
    onView(withText("Updated review")).check(doesNotExist());
    onView(withText(R.string.empty_events)).check(matches(isDisplayed()));
  }

  @Test
  public void authenticationCannotBeBypassedAndSignOutHidesEvents() {
    onView(withId(R.id.calendar_tab)).check(doesNotExist());
    scenario.onActivity(activity -> model.navigate(PlannerViewModel.Screen.CALENDAR));
    onView(withId(R.id.auth_primary)).check(matches(isDisplayed()));
    register("alex.river");
    add("Private appointment");
    onView(withId(R.id.sign_out)).perform(click());
    onView(withId(R.id.auth_primary)).check(matches(isDisplayed()));
    onView(withText("Private appointment")).check(doesNotExist());
    fill(R.id.username, "alex.river");
    fill(R.id.password, "Wrong fixture password!");
    onView(withId(R.id.auth_primary)).perform(scrollTo(), click());
    onView(withId(R.id.status_message)).check(matches(withText("Invalid username or password.")));
  }

  @Test
  public void editorDraftSurvivesRecreationAndCancelRequestsConfirmation() {
    register("alex.river");
    onView(withId(R.id.add_event)).perform(click());
    fill(R.id.event_title, "Unsaved draft");
    fill(R.id.event_notes, "Keep this while rotating.");
    scenario.recreate();
    onView(withId(R.id.event_title)).check(matches(withText("Unsaved draft")));
    onView(withId(R.id.event_notes)).check(matches(withText("Keep this while rotating.")));
    onView(withId(R.id.cancel_editor)).perform(scrollTo(), click());
    onView(withText(R.string.discard_heading)).check(matches(isDisplayed()));
    onView(withText(R.string.discard)).perform(click());
    onView(withText(R.string.empty_events)).check(matches(isDisplayed()));
  }

  @Test
  public void passwordsAreNotRestoredWhenTheActivityIsRecreated() {
    fill(R.id.username, "alex.river");
    fill(R.id.password, PASSWORD);
    scenario.recreate();
    onView(withId(R.id.username)).check(matches(withText("alex.river")));
    onView(withId(R.id.password)).check(matches(withText("")));
  }

  @Test
  public void persistedRecordsAndAccountSeparationWorkThroughTheUi() {
    register("alex.river");
    add("Stored review");
    onView(withId(R.id.sign_out)).perform(click());
    register("sam.lake");
    scenario.onActivity(activity -> assertEquals(YearMonth.now(), model.month));
    onView(withText(R.string.empty_events)).check(matches(isDisplayed()));
    onView(withId(R.id.sign_out)).perform(click());
    login("alex.river");
    onView(withText("Stored review")).check(matches(isDisplayed()));
  }

  @Test
  public void realScreensShowExplicitFixtureDataAndCalendarSelection() throws Exception {
    PlannerDatabase.User user = app.database().register("alex.river", PASSWORD);
    app.database()
        .add(
            user.id,
            new EventRecord(
                0,
                "Design review",
                LocalDate.of(2031, 5, 14),
                "Review the prototype and capture next steps."));
    app.database()
        .add(
            user.id,
            new EventRecord(
                0,
                "Trail morning",
                LocalDate.of(2031, 5, 16),
                "A little time outdoors before the weekend."));
    app.database()
        .add(
            user.id,
            new EventRecord(
                0,
                "Project check-in",
                LocalDate.of(2031, 5, 22),
                "Bring the latest notes and sketches."));
    app.database()
        .add(
            user.id,
            new EventRecord(
                0,
                "Portfolio session",
                LocalDate.of(2031, 6, 3),
                "Update the project stories and screenshots."));
    screenshot("login");
    login("alex.river");
    onView(withText("Design review")).check(matches(isDisplayed()));
    screenshot("events");
    scenario.onActivity(
        activity -> {
          model.month = YearMonth.of(2031, 5);
          model.selectedDate = LocalDate.of(2031, 5, 14);
          model.navigate(PlannerViewModel.Screen.CALENDAR);
        });
    onView(withId(R.id.month_label)).check(matches(withText("May 2031")));
    onView(withTagValue(is("2031-05-16")))
        .perform(scrollTo())
        .check(matches(isCompletelyDisplayed()))
        .perform(click());
    onView(withId(R.id.selected_date)).check(matches(withText("May 16, 2031")));
    onView(withText("Trail morning")).perform(scrollTo()).check(matches(isDisplayed()));
    onView(withText("Design review")).check(doesNotExist());
    onView(isAssignableFrom(android.widget.ScrollView.class))
        .perform(
            new ViewAction() {
              @Override
              public Matcher<View> getConstraints() {
                return isAssignableFrom(android.widget.ScrollView.class);
              }

              @Override
              public String getDescription() {
                return "Show the calendar before capturing it";
              }

              @Override
              public void perform(UiController ui, View view) {
                ((android.widget.ScrollView) view).scrollTo(0, 0);
                ui.loopMainThreadUntilIdle();
              }
            });
    screenshot("calendar");
    onView(withId(R.id.add_event)).perform(scrollTo(), click());
    fill(R.id.event_title, "Weekend plans");
    fill(R.id.event_notes, "A fictional example captured from the running app.");
    onView(isAssignableFrom(android.widget.ScrollView.class))
        .perform(
            new ViewAction() {
              @Override
              public Matcher<View> getConstraints() {
                return isAssignableFrom(android.widget.ScrollView.class);
              }

              @Override
              public String getDescription() {
                return "Show the top of the editor before capturing it";
              }

              @Override
              public void perform(UiController ui, View view) {
                ((android.widget.ScrollView) view).scrollTo(0, 0);
                ui.loopMainThreadUntilIdle();
              }
            });
    screenshot("editor");
  }

  @Test
  public void blankEventsAreRejectedAndDeletionCanBeCancelled() {
    register("alex.river");
    onView(withId(R.id.add_event)).perform(click());
    onView(withId(R.id.save_event)).perform(scrollTo(), click());
    onView(withId(R.id.status_message))
        .check(matches(withText("Enter an event title with 1–80 characters.")));
    onView(withId(R.id.cancel_editor)).perform(scrollTo(), click());
    onView(withText(R.string.empty_events)).check(matches(isDisplayed()));
    add("Keep this event");
    onView(withContentDescription("Edit Keep this event")).perform(click());
    onView(withId(R.id.delete_event)).perform(scrollTo(), click());
    onView(withText(R.string.cancel)).perform(click());
    onView(withId(R.id.cancel_editor)).perform(scrollTo(), click());
    onView(withText("Keep this event")).check(matches(isDisplayed()));
  }

  private void screenshot(String name) throws Exception {
    onView(withText(R.string.app_name)).check(matches(isCompletelyDisplayed()));
    InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    // Gradle removes the APK before the next CI step. Shell-owned fixture captures survive
    // without adding storage permissions to the production app.
    String directory = "/sdcard/Download/event-planner-ci-screenshots";
    shellOutput("mkdir -p " + directory);
    shellOutput("screencap -p " + directory + "/" + name + ".png");
    byte[] encoded = shellOutput("cat " + directory + "/" + name + ".png");
    Bitmap bitmap = BitmapFactory.decodeByteArray(encoded, 0, encoded.length);
    assertNotNull("The running screen must produce a valid PNG: " + name, bitmap);
    bitmap.recycle();
  }

  private byte[] shellOutput(String command) throws Exception {
    try (InputStream input =
            new ParcelFileDescriptor.AutoCloseInputStream(
                InstrumentationRegistry.getInstrumentation()
                    .getUiAutomation()
                    .executeShellCommand(command));
        ByteArrayOutputStream output = new ByteArrayOutputStream()) {
      byte[] block = new byte[8192];
      int count;
      while ((count = input.read(block)) != -1) output.write(block, 0, count);
      return output.toByteArray();
    }
  }

  private static final class BusyResource implements IdlingResource {
    private final PlannerViewModel model;
    private ResourceCallback callback;
    private final Observer<Integer> observer;

    BusyResource(PlannerViewModel model) {
      this.model = model;
      observer =
          ignored -> {
            if (!model.busy && callback != null) callback.onTransitionToIdle();
          };
      model.changes().observeForever(observer);
    }

    @Override
    public String getName() {
      return "Planner database and password worker";
    }

    @Override
    public boolean isIdleNow() {
      return !model.busy;
    }

    @Override
    public void registerIdleTransitionCallback(ResourceCallback callback) {
      this.callback = callback;
    }

    void close() {
      model.changes().removeObserver(observer);
    }
  }
}
