package com.motherland.eventplanner;

import java.time.LocalDate;

final class EventRecord {
  final long id;
  final String title;
  final LocalDate date;
  final String details;

  EventRecord(long id, String title, LocalDate date, String details) {
    this.id = id;
    this.title = Validation.title(title);
    this.date = Validation.date(date);
    this.details = Validation.details(details);
  }
}
