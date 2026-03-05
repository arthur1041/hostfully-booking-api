package com.arthur.hostfully.domain.booking;

import java.time.LocalDate;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.property.Property;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BookingFactory {

  private final BookingOverlapSpecification bookingOverlapSpecification;

  private final BookingBlockOverlapSpecification bookingBlockOverlapSpecification;

  public Booking create(
      Property property, Guest guest, DateRange dateRange) {

    if (property == null) {
      throw new IllegalArgumentException("Property cannot be null");
    }

    if (guest == null) {
      throw new IllegalArgumentException("Guest cannot be null");
    }

    if (dateRange == null) {
      throw new IllegalArgumentException("Date range cannot be null");
    }

    if (dateRange.getStartDate().isBefore(LocalDate.now())) {
      throw new IllegalArgumentException("Bookings cannot start in the past");
    }

    Booking booking = Booking.create(property, dateRange, guest);

    if (bookingOverlapSpecification.overlaps(booking)) {
      throw new IllegalStateException("Booking overlaps with an existing booking for the same property");
    }

    if (bookingBlockOverlapSpecification.overlaps(booking)) {
      throw new IllegalStateException("Booking overlaps with an existing booking block for the same property");
    }

    return booking;
  }

}
