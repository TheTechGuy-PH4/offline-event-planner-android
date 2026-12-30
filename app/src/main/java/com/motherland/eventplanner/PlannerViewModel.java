package com.motherland.eventplanner;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class PlannerViewModel extends AndroidViewModel {
  enum Screen {
    LOGIN,
    REGISTER,
    EVENTS,
    CALENDAR,
    EDITOR
  }

  private final PlannerApplication app;
  private final Handler main = new Handler(Looper.getMainLooper());
  private final MutableLiveData<Integer> revision = new MutableLiveData<>(0);
  Screen screen = Screen.LOGIN;
  Screen returnScreen = Screen.EVENTS;
  String usernameDraft = "", titleDraft = "", notesDraft = "", message = "";
  LocalDate dateDraft = LocalDate.now(), selectedDate = LocalDate.now();
  YearMonth month = YearMonth.now();
  long editingId;
  volatile boolean busy;
  List<EventRecord> events = new ArrayList<>();
  private EventRecord original;

  public PlannerViewModel(@NonNull Application application) {
    super(application);
    app = (PlannerApplication) application;
    if (app.session != null) {
      screen = Screen.EVENTS;
      refresh();
    }
  }

  LiveData<Integer> changes() {
    return revision;
  }

  PlannerDatabase.User user() {
    return app.session;
  }

  private void notifyViews() {
    Integer value = revision.getValue();
    revision.setValue(value == null ? 1 : value + 1);
  }

  private <T> void run(Callable<T> work, Consumer<T> complete) {
    if (busy) return;
    busy = true;
    message = "";
    notifyViews();
    app.worker.execute(
        () -> {
          T value = null;
          Exception failure = null;
          try {
            value = work.call();
          } catch (Exception error) {
            failure = error;
          }
          T result = value;
          Exception error = failure;
          main.post(
              () -> {
                busy = false;
                if (error != null)
                  message =
                      error instanceof IllegalArgumentException
                          ? error.getMessage()
                          : "The request could not be completed. Check your events before trying"
                                + " again.";
                else complete.accept(result);
                notifyViews();
              });
        });
  }

  void authenticate(String username, String password, String repeated, boolean register) {
    if (busy) return;
    usernameDraft = username;
    if (register && !password.equals(repeated)) {
      message = "The passwords do not match.";
      notifyViews();
      return;
    }
    run(
        () ->
            register
                ? app.database().register(username, password)
                : app.database().authenticate(username, password),
        user -> {
          if (user == null) {
            message =
                register
                    ? "That username already exists. Sign in or choose another."
                    : "Invalid username or password.";
            return;
          }
          app.session = user;
          screen = Screen.EVENTS;
          events = new ArrayList<>();
          refreshAfterAuthentication();
        });
  }

  private void refreshAfterAuthentication() {
    main.post(this::refresh);
  }

  void refresh() {
    if (app.session == null) {
      screen = Screen.LOGIN;
      notifyViews();
      return;
    }
    long owner = app.session.id;
    run(() -> app.database().list(owner), loaded -> events = loaded);
  }

  void navigate(Screen destination) {
    if (busy) return;
    message = "";
    if (app.session == null && destination != Screen.LOGIN && destination != Screen.REGISTER)
      destination = Screen.LOGIN;
    screen = destination;
    notifyViews();
  }

  void newEvent() {
    if (busy || user() == null) return;
    returnScreen = screen == Screen.CALENDAR ? Screen.CALENDAR : Screen.EVENTS;
    editingId = 0;
    titleDraft = "";
    notesDraft = "";
    dateDraft = screen == Screen.CALENDAR ? selectedDate : LocalDate.now();
    original = new EventRecord(0, "New event", dateDraft, "");
    screen = Screen.EDITOR;
    message = "";
    notifyViews();
  }

  void editEvent(EventRecord event) {
    if (busy || user() == null) return;
    returnScreen = screen == Screen.CALENDAR ? Screen.CALENDAR : Screen.EVENTS;
    original = event;
    editingId = event.id;
    titleDraft = event.title;
    notesDraft = event.details;
    dateDraft = event.date;
    screen = Screen.EDITOR;
    message = "";
    notifyViews();
  }

  boolean dirty() {
    if (screen != Screen.EDITOR || original == null) return false;
    return !titleDraft.equals(editingId == 0 ? "" : original.title)
        || !notesDraft.equals(original.details)
        || !dateDraft.equals(original.date);
  }

  void cancelEditor() {
    if (!busy) {
      screen = returnScreen;
      message = "";
      notifyViews();
    }
  }

  void save() {
    if (busy || user() == null) return;
    final EventRecord value;
    try {
      value = new EventRecord(editingId, titleDraft, dateDraft, notesDraft);
    } catch (IllegalArgumentException invalid) {
      message = invalid.getMessage();
      notifyViews();
      return;
    }
    long owner = user().id;
    run(
        () -> {
          if (value.id == 0) app.database().add(owner, value);
          else if (!app.database().update(owner, value.id, value))
            throw new IllegalArgumentException("This event no longer exists in your account.");
          return app.database().list(owner);
        },
        loaded -> {
          events = loaded;
          selectedDate = value.date;
          month = YearMonth.from(value.date);
          screen = returnScreen;
          message = "Event saved.";
        });
  }

  void delete() {
    if (busy || user() == null || editingId == 0) return;
    long owner = user().id, id = editingId;
    run(
        () -> {
          if (!app.database().delete(owner, id))
            throw new IllegalArgumentException("This event no longer exists in your account.");
          return app.database().list(owner);
        },
        loaded -> {
          events = loaded;
          screen = returnScreen;
          message = "Event deleted.";
        });
  }

  void logout() {
    if (busy) return;
    app.session = null;
    events = new ArrayList<>();
    original = null;
    selectedDate = LocalDate.now();
    dateDraft = selectedDate;
    month = YearMonth.from(selectedDate);
    returnScreen = Screen.EVENTS;
    editingId = 0;
    titleDraft = "";
    notesDraft = "";
    usernameDraft = "";
    message = "";
    screen = Screen.LOGIN;
    notifyViews();
  }

  void moveMonth(int offset) {
    YearMonth next = month.plusMonths(offset);
    if (next.getYear() < 1900 || next.getYear() > 2100 || busy) return;
    month = next;
    selectedDate = next.atDay(Math.min(selectedDate.getDayOfMonth(), next.lengthOfMonth()));
    notifyViews();
  }

  void selectDate(LocalDate date) {
    selectedDate = date;
    notifyViews();
  }
}
