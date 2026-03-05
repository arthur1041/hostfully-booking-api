package com.arthur.hostfully.application.usecases.booking;

import java.time.LocalDate;

import com.arthur.hostfully.application.dto.booking.UpdateBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.UpdateBookingOutputDTO;
import com.arthur.hostfully.application.exception.BusinessRuleViolationException;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.guest.GuestGateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class UpdateBookingUseCase {

  private final BookingGateway bookingGateway;
  private final GuestGateway guestGateway;
  private final BlockGateway blockGateway;

  public UpdateBookingOutputDTO execute(UpdateBookingInputDTO input) {

    log.info(
        "Starting update booking operation. bookingId={}, userId={}, userType={}, startDate={}, endDate={}, guestId={}",
        input.getBookingId(),
        input.getUserId(),
        input.getUserType(),
        input.getStartDate(),
        input.getEndDate(),
        input.getGuestId());

    Booking booking = bookingGateway.findById(input.getBookingId())
        .orElseThrow(() -> new EntityNotFoundException("Booking not found"));

    boolean isGuest = "GUEST".equalsIgnoreCase(input.getUserType());
    boolean isOwner = "OWNER".equalsIgnoreCase(input.getUserType());

    boolean guestOwnsBooking = isGuest && booking.getGuest().getId().equals(input.getUserId());
    boolean ownerOwnsProperty = isOwner && booking.getProperty().getOwner().getId().equals(input.getUserId());

    if (!guestOwnsBooking && !ownerOwnsProperty) {
      throw new UnauthorizedActionException("User not authorized to update this booking");
    }

    if (booking.isCancelled() || booking.isCompleted()) {
      throw new BusinessRuleViolationException("Booking cannot be updated because it is cancelled or complete.");
    }

    if (input.getStartDate() == null &&
        input.getEndDate() == null &&
        input.getGuestId() == null) {

      throw new InvalidInputException("Nothing to update");
    }

    DateRange newRange = null;

    if (input.getStartDate() != null && input.getEndDate() != null) {

      newRange = DateRange.create(
          LocalDate.parse(input.getStartDate()),
          LocalDate.parse(input.getEndDate()));

      if (newRange.getStartDate().isBefore(LocalDate.now())) {
        throw new BusinessRuleViolationException("Booking cannot start in the past");
      }

      if (bookingGateway.existsOverlappingBookingExcludingId(
          booking.getProperty().getId(),
          booking.getId(),
          newRange)) {

        throw new BusinessRuleViolationException("Booking overlaps with existing booking");
      }

      if (blockGateway.existsOverlappingBlock(
          booking.getProperty().getId(),
          newRange)) {

        throw new BusinessRuleViolationException("Booking overlaps with an active block");
      }

      booking.updateDates(newRange);
    }

    if (input.getGuestId() != null &&
        !input.getGuestId().equals(booking.getGuest().getId())) {

      if (!isOwner) {
        throw new UnauthorizedActionException("Guest cannot change booking guest");
      }

      Guest newGuest = guestGateway.findById(input.getGuestId())
          .orElseThrow(() -> new EntityNotFoundException("Guest not found"));

      booking.updateGuest(newGuest);
    }

    Booking saved = bookingGateway.save(booking);

    log.info("Finished update booking operation. bookingId={}, propertyId={}, guestId={}, status={}",
        saved.getId(),
        saved.getProperty().getId(),
        saved.getGuest().getId(),
        saved.getStatus());

    return UpdateBookingOutputDTO.builder()
        .bookingId(saved.getId())
        .propertyId(saved.getProperty().getId())
        .guestId(saved.getGuest().getId())
        .startDate(saved.getDateRange().getStartDate())
        .endDate(saved.getDateRange().getEndDate())
        .status(saved.getStatus().name())
        .build();
  }
}