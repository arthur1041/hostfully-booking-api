package com.arthur.hostfully.application.usecases.booking;

import com.arthur.hostfully.application.dto.booking.CreateBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.CreateBookingOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingFactory;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.guest.GuestGateway;
import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.domain.property.PropertyGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class CreateBookingUseCase {

  private final BookingFactory bookingFactory;
  private final BookingGateway bookingGateway;
  private final PropertyGateway propertyGateway;
  private final GuestGateway guestGateway;

  public CreateBookingOutputDTO execute(CreateBookingInputDTO input) {

    log.info("Starting create booking operation. propertyId={}, guestId={}, startDate={}, endDate={}",
        input.getPropertyId(),
        input.getGuestId(),
        input.getStartDate(),
        input.getEndDate());

    if (input.getStartDate() == null || input.getEndDate() == null) {
      throw new InvalidInputException("Start date and end date are required");
    }
    
    if (!"GUEST".equalsIgnoreCase(input.getUserType())) {
      throw new UnauthorizedActionException("Only guests can create bookings");
    }

    Property property = propertyGateway.findById(input.getPropertyId())
        .orElseThrow(() -> new EntityNotFoundException("Property not found"));

    Guest guest = guestGateway.findById(input.getGuestId())
        .orElseThrow(() -> new EntityNotFoundException("Guest not found"));

    DateRange dateRange = DateRange.create(input.getStartDate(), input.getEndDate());

    Booking booking = bookingFactory.create(property, guest, dateRange);

    Booking savedBooking = bookingGateway.save(booking);

    log.info("Finished create booking operation. bookingId={}, propertyId={}, guestId={}",
        savedBooking.getId(),
        savedBooking.getProperty().getId(),
        savedBooking.getGuest().getId());

    return CreateBookingOutputDTO.from(savedBooking);
  }
}
