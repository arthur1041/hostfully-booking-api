package com.arthur.hostfully.domain.booking;

import com.arthur.hostfully.domain.property.Property;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BookingOverlapSpecification {

  private final BookingGateway bookingRepository;

  public boolean overlaps(Booking booking) {
    if (booking == null) {
      throw new IllegalArgumentException("Booking cannot be null");
    }

    Property property = booking.getProperty();

    if (property == null || property.getId() == null) {
      throw new IllegalArgumentException("Booking must be associated with a property");
    }

    return bookingRepository.existsOverlappingBooking(
        booking.getProperty().getId(), booking.getDateRange());
  }
}
