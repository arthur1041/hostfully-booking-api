package com.arthur.hostfully.application.usecases.booking;

import com.arthur.hostfully.application.dto.booking.DeleteBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.DeleteBookingOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class DeleteBookingUseCase {

  private final BookingGateway bookingGateway;

  public DeleteBookingOutputDTO execute(DeleteBookingInputDTO input) {

    log.info("Starting delete booking operation. bookingId={}, userId={}, userType={}",
        input.getBookingId(),
        input.getUserId(),
        input.getUserType());

    Booking booking = bookingGateway.findById(input.getBookingId())
        .orElseThrow(() -> new EntityNotFoundException("Booking not found"));

    boolean isGuest = "GUEST".equalsIgnoreCase(input.getUserType());
    boolean isOwner = "OWNER".equalsIgnoreCase(input.getUserType());

    boolean guestOwnsBooking = isGuest && booking.getGuest().getId().equals(input.getUserId());

    boolean ownerOwnsProperty = isOwner && booking.getProperty().getOwner().getId().equals(input.getUserId());

    if (!guestOwnsBooking && !ownerOwnsProperty) {
      throw new UnauthorizedActionException("User not authorized to delete this booking");
    }

    bookingGateway.deleteById(booking.getId());

    log.info("Finished delete booking operation. bookingId={}",
        booking.getId());

    return DeleteBookingOutputDTO.builder()
        .bookingId(booking.getId())
        .message("Booking deleted successfully")
        .build();
  }
}
