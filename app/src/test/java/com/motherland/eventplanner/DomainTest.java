package com.motherland.eventplanner;

import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.List;
import org.junit.Test;

public class DomainTest {
  @Test
  public void usernameIsCanonicalButDoesNotAcceptBlankOrPunctuationInjection() {
    assertEquals("alex.river", Validation.username(" Alex.River "));
    for (String value : new String[] {null, "", "ab", "has space", "' OR 1=1", "x".repeat(33)})
      assertThrows(IllegalArgumentException.class, () -> Validation.username(value));
  }

  @Test
  public void usernameAcceptsItsDocumentedLengthBoundaries() {
    assertEquals("abc", Validation.username("ABC"));
    assertEquals(32, Validation.username("a".repeat(32)).length());
  }

  @Test
  public void newPasswordsHaveExplicitBounds() {
    for (String value : new String[] {null, "", " ".repeat(12), "x".repeat(11), "x".repeat(129)})
      assertThrows(IllegalArgumentException.class, () -> Validation.newPassword(value));
    Validation.newPassword("x".repeat(12));
    Validation.newPassword("x".repeat(128));
  }

  @Test
  public void eventTitleIsRequiredTrimmedAndBounded() {
    assertEquals("Review", new EventRecord(0, " Review ", LocalDate.of(2031, 5, 14), "").title);
    for (String value : new String[] {null, "", "  ", "x".repeat(81)})
      assertThrows(
          IllegalArgumentException.class, () -> new EventRecord(0, value, LocalDate.now(), ""));
    assertEquals(80, new EventRecord(0, "x".repeat(80), LocalDate.now(), "").title.length());
  }

  @Test
  public void eventNotesAreOptionalButBounded() {
    assertEquals("", new EventRecord(0, "Review", LocalDate.now(), "").details);
    assertEquals(
        2000, new EventRecord(0, "Review", LocalDate.now(), "x".repeat(2000)).details.length());
    assertThrows(
        IllegalArgumentException.class,
        () -> new EventRecord(0, "Review", LocalDate.now(), "x".repeat(2001)));
    assertThrows(
        IllegalArgumentException.class, () -> new EventRecord(0, "Review", LocalDate.now(), null));
  }

  @Test
  public void datesRemainDateOnlyAndMayRepresentPastEvents() {
    assertEquals(LocalDate.of(1900, 1, 1), Validation.date(LocalDate.of(1900, 1, 1)));
    assertEquals(LocalDate.of(2100, 12, 31), Validation.date(LocalDate.of(2100, 12, 31)));
    assertThrows(IllegalArgumentException.class, () -> Validation.date(null));
    assertThrows(IllegalArgumentException.class, () -> Validation.date(LocalDate.of(2101, 1, 1)));
    assertThrows(IllegalArgumentException.class, () -> Validation.date(LocalDate.of(1899, 12, 31)));
  }

  @Test
  public void mondayStartHasNoLeadingBlank() {
    assertEquals(LocalDate.of(2024, 1, 1), CalendarMonth.cells(YearMonth.of(2024, 1)).get(0));
  }

  @Test
  public void sundayStartOccupiesTheLastWeekdayColumn() {
    assertNull(CalendarMonth.cells(YearMonth.of(2024, 9)).get(5));
    assertEquals(LocalDate.of(2024, 9, 1), CalendarMonth.cells(YearMonth.of(2024, 9)).get(6));
  }

  @Test
  public void leapDayExistsOnlyInALeapYear() {
    assertTrue(CalendarMonth.cells(YearMonth.of(2024, 2)).contains(LocalDate.of(2024, 2, 29)));
    assertEquals(
        28, CalendarMonth.cells(YearMonth.of(2023, 2)).stream().filter(d -> d != null).count());
  }

  @Test
  public void everySupportedMonthHasExactlyOneCellPerDayAndSixCompleteWeeks() {
    for (int year = 1900; year <= 2100; year++)
      for (int month = 1; month <= 12; month++) {
        YearMonth ym = YearMonth.of(year, month);
        List<LocalDate> cells = CalendarMonth.cells(ym);
        assertEquals(42, cells.size());
        HashSet<LocalDate> dates = new HashSet<>();
        for (int index = 0; index < cells.size(); index++)
          if (cells.get(index) != null) {
            assertEquals(index % 7, cells.get(index).getDayOfWeek().getValue() - 1);
            assertEquals(ym, YearMonth.from(cells.get(index)));
            assertTrue(dates.add(cells.get(index)));
          }
        assertEquals(ym.lengthOfMonth(), dates.size());
      }
  }

  @Test
  public void calendarCellsCannotBeMutatedByCallers() {
    assertThrows(
        UnsupportedOperationException.class,
        () -> CalendarMonth.cells(YearMonth.of(2031, 1)).clear());
  }
}
