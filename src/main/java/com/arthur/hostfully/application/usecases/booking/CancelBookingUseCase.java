package com.arthur.hostfully.application.usecases.booking;

import com.arthur.hostfully.application.dto.booking.CancelBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.CancelBookingOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class CancelBookingUseCase {

  private final BookingGateway bookingGateway;

  public CancelBookingOutputDTO execute(CancelBookingInputDTO input) {

    log.info("Starting cancel booking operation. bookingId={}, userId={}, userType={}",
        input.getBookingId(),
        input.getUserId(),
        input.getUserType());

    Booking booking = bookingGateway.findById(input.getBookingId())
        .orElseThrow(() -> new EntityNotFoundException("Booking not found"));

    boolean isGuest = "GUEST".equalsIgnoreCase(input.getUserType());

    boolean isOwner = "OWNER".equalsIgnoreCase(input.getUserType());

    boolean guestOwnsBooking = isGuest &&
        booking.getGuest().getId().equals(input.getUserId());

    boolean ownerOwnsProperty = isOwner &&
        booking.getProperty().getOwner().getId().equals(input.getUserId());

    if (!guestOwnsBooking && !ownerOwnsProperty) {
      throw new UnauthorizedActionException("User not authorized to cancel this booking");
    }

    booking.cancel();

    Booking saved = bookingGateway.save(booking);

    log.info("Finished cancel booking operation. bookingId={}, status={}",
        saved.getId(),
        saved.getStatus());

    return CancelBookingOutputDTO.builder()
        .bookingId(saved.getId())
        .status(saved.getStatus().name())
        .build();
  }
}
