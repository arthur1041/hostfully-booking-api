package com.arthur.hostfully.application.usecases.booking;

import java.time.LocalDate;

import com.arthur.hostfully.application.dto.booking.RebookBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.RebookBookingOutputDTO;
import com.arthur.hostfully.application.exception.BusinessRuleViolationException;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.common.DateRange;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class RebookBookingUseCase {

  private final BookingGateway bookingGateway;
  private final BlockGateway blockGateway;

  public RebookBookingOutputDTO execute(RebookBookingInputDTO input) {

    log.info("Starting rebook booking operation. bookingId={}, userId={}, userType={}, startDate={}, endDate={}",
        input.getBookingId(),
        input.getUserId(),
        input.getUserType(),
        input.getStartDate(),
        input.getEndDate());

    if (input.getStartDate() == null || input.getEndDate() == null) {
      throw new InvalidInputException("Start date and end date are required");
    }

    Booking booking = bookingGateway.findById(input.getBookingId())
        .orElseThrow(() -> new EntityNotFoundException("Booking not found"));

    boolean isGuest = "GUEST".equalsIgnoreCase(input.getUserType());
    boolean isOwner = "OWNER".equalsIgnoreCase(input.getUserType());

    boolean guestOwnsBooking = isGuest && booking.getGuest().getId().equals(input.getUserId());
    boolean ownerOwnsProperty = isOwner && booking.getProperty().getOwner().getId().equals(input.getUserId());

    if (!guestOwnsBooking && !ownerOwnsProperty) {
      throw new UnauthorizedActionException("User not authorized to rebook this booking");
    }

    if (!booking.isCancelled()) {
      throw new BusinessRuleViolationException("Only cancelled bookings can be rebooked");
    }

    DateRange newRange = DateRange.create(
        LocalDate.parse(input.getStartDate()),
        LocalDate.parse(input.getEndDate()));

    if (newRange.getStartDate().isBefore(LocalDate.now())) {
      throw new BusinessRuleViolationException("Booking cannot start in the past");
    }

    if (bookingGateway.existsOverlappingBooking(
        booking.getProperty().getId(),
        newRange)) {

      throw new BusinessRuleViolationException("Booking overlaps with existing booking");
    }

    if (blockGateway.existsOverlappingBlock(
        booking.getProperty().getId(),
        newRange)) {

      throw new BusinessRuleViolationException("Booking overlaps with an active block");
    }

    booking.rebook(newRange);

    Booking saved = bookingGateway.save(booking);

    log.info("Finished rebook booking operation. bookingId={}, propertyId={}, guestId={}, status={}",
        saved.getId(),
        saved.getProperty().getId(),
        saved.getGuest().getId(),
        saved.getStatus());

    return RebookBookingOutputDTO.builder()
        .bookingId(saved.getId())
        .propertyId(saved.getProperty().getId())
        .guestId(saved.getGuest().getId())
        .startDate(saved.getDateRange().getStartDate())
        .endDate(saved.getDateRange().getEndDate())
        .status(saved.getStatus().name())
        .build();
  }
}