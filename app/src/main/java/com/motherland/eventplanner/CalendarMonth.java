package com.motherland.eventplanner;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class CalendarMonth {
  private CalendarMonth() {}

  /** Monday-first, six complete weeks, including null cells outside this month. */
  static List<LocalDate> cells(YearMonth month) {
    List<LocalDate> cells = new ArrayList<>(Collections.nCopies(42, null));
    int offset = month.atDay(1).getDayOfWeek().getValue() - 1;
    for (int day = 1; day <= month.lengthOfMonth(); day++)
      cells.set(offset + day - 1, month.atDay(day));
    return Collections.unmodifiableList(cells);
  }
}
