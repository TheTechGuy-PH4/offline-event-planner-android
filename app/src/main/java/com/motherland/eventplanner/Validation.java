package com.motherland.eventplanner;

import java.time.LocalDate;
import java.util.Locale;

final class Validation {
  private Validation() {}

  static String username(String value) {
    if (value == null || !value.trim().matches("[A-Za-z0-9_.-]{3,32}"))
      throw new IllegalArgumentException(
          "Use 3–32 letters, numbers, dots, underscores or hyphens for your username.");
    return value.trim().toLowerCase(Locale.ROOT);
  }

  static void newPassword(String password) {
    if (password == null
        || password.trim().isEmpty()
        || password.length() < 12
        || password.length() > 128)
      throw new IllegalArgumentException("Use a password with 12–128 characters.");
  }

  static String title(String value) {
    if (value == null || value.trim().isEmpty() || value.trim().length() > 80)
      throw new IllegalArgumentException("Enter an event title with 1–80 characters.");
    return value.trim();
  }

  static String details(String value) {
    if (value == null || value.length() > 2000)
      throw new IllegalArgumentException("Event notes can contain up to 2,000 characters.");
    return value.trim();
  }

  static LocalDate date(LocalDate value) {
    if (value == null || value.getYear() < 1900 || value.getYear() > 2100)
      throw new IllegalArgumentException("Choose a valid date between 1900 and 2100.");
    return value;
  }
}
