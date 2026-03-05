package com.arthur.hostfully.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.infrastructure.persistence.entity.DateRangeEmbeddable;

@Component
public class DateRangeMapper {
  public DateRangeEmbeddable toEmbeddable(DateRange dateRange) {
    if (dateRange == null) {
      return null;
    }

    return new DateRangeEmbeddable(dateRange.getStartDate(), dateRange.getEndDate());
  }

  public DateRange toDomain(DateRangeEmbeddable embeddable) {
    if (embeddable == null) {
      return null;
    }

    return DateRange.create(embeddable.getStartDate(), embeddable.getEndDate());
  }
}
