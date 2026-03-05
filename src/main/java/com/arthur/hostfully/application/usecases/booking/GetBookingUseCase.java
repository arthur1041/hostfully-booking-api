package com.arthur.hostfully.application.usecases.booking;

import com.arthur.hostfully.application.dto.booking.GetBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.GetBookingOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class GetBookingUseCase {

  private final BookingGateway bookingGateway;

  public GetBookingOutputDTO execute(GetBookingInputDTO input) {

    log.info("Starting get booking operation. bookingId={}, userId={}, userType={}",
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
      throw new UnauthorizedActionException("User not authorized to access this booking");
    }

    log.info("Finished get booking operation. bookingId={}, propertyId={}, guestId={}",
        booking.getId(),
        booking.getProperty().getId(),
        booking.getGuest().getId());

    return GetBookingOutputDTO.builder()
        .bookingId(booking.getId())
        .propertyId(booking.getProperty().getId())
        .guestId(booking.getGuest().getId())
        .startDate(booking.getDateRange().getStartDate())
        .endDate(booking.getDateRange().getEndDate())
        .status(booking.getStatus().name())
        .build();
  }
}