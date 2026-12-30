package com.motherland.eventplanner;

import android.app.Application;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class PlannerApplication extends Application {
  private PlannerDatabase database;
  final ExecutorService worker = Executors.newSingleThreadExecutor();
  // Deliberately process-memory only: no password or authenticated session in preferences.
  PlannerDatabase.User session;

  PlannerDatabase database() {
    if (database == null) database = new PlannerDatabase(this);
    return database;
  }
}
