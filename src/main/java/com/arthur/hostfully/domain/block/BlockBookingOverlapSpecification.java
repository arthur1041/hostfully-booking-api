package com.arthur.hostfully.domain.block;

import com.arthur.hostfully.domain.booking.BookingGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BlockBookingOverlapSpecification {
  private final BookingGateway bookingRepository;

  public boolean overlaps(Block block) {
    if (block == null) {
      throw new IllegalArgumentException("Block cannot be null");
    }

    if (block.getProperty() == null || block.getProperty().getId() == null) {
      throw new IllegalArgumentException("Block must be associated with a property");
    }

    return bookingRepository.existsOverlappingBooking(
        block.getProperty().getId(), block.getDateRange());
  }
}
