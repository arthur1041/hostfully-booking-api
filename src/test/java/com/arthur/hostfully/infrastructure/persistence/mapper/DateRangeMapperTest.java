package com.arthur.hostfully.infrastructure.persistence.mapper;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.infrastructure.persistence.entity.DateRangeEmbeddable;

class DateRangeMapperTest {

  private DateRangeMapper mapper;

  @BeforeEach
  void setup() {
    mapper = new DateRangeMapper();
  }

  @Test
  void shouldReturnNullWhenDateRangeNull() {

    DateRangeEmbeddable result = mapper.toEmbeddable(null);

    assertNull(result);
  }

  @Test
  void shouldMapDateRangeToEmbeddable() {

    LocalDate start = LocalDate.of(2026, 1, 1);
    LocalDate end = LocalDate.of(2026, 1, 10);

    DateRange dateRange = DateRange.create(start, end);

    DateRangeEmbeddable result = mapper.toEmbeddable(dateRange);

    assertNotNull(result);
    assertEquals(start, result.getStartDate());
    assertEquals(end, result.getEndDate());
  }

  @Test
  void shouldReturnNullWhenEmbeddableNull() {

    DateRange result = mapper.toDomain(null);

    assertNull(result);
  }

  @Test
  void shouldMapEmbeddableToDomain() {

    LocalDate start = LocalDate.of(2026, 2, 1);
    LocalDate end = LocalDate.of(2026, 2, 5);

    DateRangeEmbeddable embeddable = new DateRangeEmbeddable(start, end);

    DateRange result = mapper.toDomain(embeddable);

    assertNotNull(result);
    assertEquals(start, result.getStartDate());
    assertEquals(end, result.getEndDate());
  }
}
