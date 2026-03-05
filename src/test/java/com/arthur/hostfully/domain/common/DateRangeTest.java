package com.arthur.hostfully.domain.common;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class DateRangeTest {

  @Test
  void shouldCreateDateRangeSuccessfully() {

    LocalDate start = LocalDate.now().plusDays(1);
    LocalDate end = start.plusDays(5);

    DateRange range = DateRange.create(start, end);

    assertEquals(start, range.getStartDate());
    assertEquals(end, range.getEndDate());
  }

  @Test
  void shouldCreateDateRangeFromStrings() {

    LocalDate start = LocalDate.now().plusDays(2);
    LocalDate end = start.plusDays(3);

    DateRange range = DateRange.create(start.toString(), end.toString());

    assertEquals(start, range.getStartDate());
    assertEquals(end, range.getEndDate());
  }

  @Test
  void shouldThrowWhenStartDateNull() {

    LocalDate end = LocalDate.now().plusDays(1);

    assertThrows(IllegalArgumentException.class, () -> DateRange.create(null, end));
  }

  @Test
  void shouldThrowWhenEndDateNull() {

    LocalDate start = LocalDate.now().plusDays(1);

    assertThrows(IllegalArgumentException.class, () -> DateRange.create(start, null));
  }

  @Test
  void shouldThrowWhenEndBeforeStart() {

    LocalDate start = LocalDate.now().plusDays(5);
    LocalDate end = start.minusDays(1);

    assertThrows(IllegalArgumentException.class, () -> DateRange.create(start, end));
  }

  @Test
  void shouldThrowWhenDatesAreEqual() {

    LocalDate date = LocalDate.now().plusDays(1);

    assertThrows(IllegalArgumentException.class, () -> DateRange.create(date, date));
  }

  @Test
  void shouldRespectEqualsAndHashCode() {

    LocalDate start = LocalDate.now().plusDays(1);
    LocalDate end = start.plusDays(4);

    DateRange r1 = DateRange.create(start, end);
    DateRange r2 = DateRange.create(start, end);

    assertEquals(r1, r2);
    assertEquals(r1.hashCode(), r2.hashCode());
  }
}
