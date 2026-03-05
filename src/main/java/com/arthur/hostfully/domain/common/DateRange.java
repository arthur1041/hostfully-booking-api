package com.arthur.hostfully.domain.common;

import java.time.LocalDate;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class DateRange {

  private final LocalDate startDate;

  private final LocalDate endDate;

  private DateRange(LocalDate startDate, LocalDate endDate) {
    if (startDate == null || endDate == null) {
      throw new IllegalArgumentException("Start date and end date cannot be null");
    }

    if (endDate.isBefore(startDate)) {
      throw new IllegalArgumentException("End date cannot be before start date");
    }

    if (endDate.isEqual(startDate)) {
      throw new IllegalArgumentException("Start date and end date cannot be the same");
    }

    this.startDate = startDate;
    this.endDate = endDate;
  }

  public static DateRange create(LocalDate startDate, LocalDate endDate) {
    return new DateRange(startDate, endDate);
  }

  public static DateRange create(String startDate, String endDate) {
    return new DateRange(LocalDate.parse(startDate), LocalDate.parse(endDate));
  }

}
