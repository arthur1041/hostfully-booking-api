package com.arthur.hostfully.domain.block;

import java.time.LocalDate;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.property.Property;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BlockFactory {
  private final BlockOverlapSpecification blockOverlapSpecification;
  private final BlockBookingOverlapSpecification blockBookingOverlapSpecification;

  public Block create(Property property, DateRange dateRange, String reason) {
    if (property == null) {
      throw new IllegalArgumentException("Property cannot be null");
    }

    if (dateRange == null) {
      throw new IllegalArgumentException("Date range cannot be null");
    }

    if (reason == null) {
      throw new IllegalArgumentException("Reason cannot be null");
    }

    if (dateRange.getStartDate().isBefore(LocalDate.now())) {
      throw new IllegalStateException("Block cannot start in the past");
    }

    Block block = Block.create(property, dateRange, reason);

    if (blockOverlapSpecification.overlaps(block)) {
      throw new IllegalStateException("Block overlaps with an existing block for the same property");
    }

    if (blockBookingOverlapSpecification.overlaps(block)) {
      throw new IllegalStateException("Block overlaps with an existing booking for the same property");
    }

    return block;
  }

}
