package com.arthur.hostfully.domain.booking;

import java.util.List;
import java.util.Optional;
import com.arthur.hostfully.domain.common.DateRange;

public interface BookingGateway {

  boolean existsOverlappingBooking(Long propertyId, DateRange dateRange);

  public boolean existsOverlappingBookingExcludingId(Long propertyId, Long bookingId, DateRange dateRange);

  Booking save(Booking booking);

  Optional<Booking> findById(Long id);

  void deleteById(Long id);

  List<Booking> findBookingsByProperty(Long propertyId);

  List<Booking> findOverlappingBookings(Long propertyId, DateRange dateRange);

  List<Booking> findByGuestId(Long guestId);

  List<Booking> findByOwnerId(Long ownerId);
}
