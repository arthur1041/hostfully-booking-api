package com.arthur.hostfully.application.usecases.booking;

import java.util.List;

import com.arthur.hostfully.application.dto.booking.ListBookingsInputDTO;
import com.arthur.hostfully.application.dto.booking.ListBookingsOutputDTO;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ListBookingsUseCase {

  private final BookingGateway bookingGateway;

  public List<ListBookingsOutputDTO> execute(ListBookingsInputDTO input) {

    log.info("Starting list bookings operation. userId={}, userType={}",
        input.getUserId(),
        input.getUserType());

    List<Booking> bookings;

    if ("GUEST".equalsIgnoreCase(input.getUserType())) {

      bookings = bookingGateway.findByGuestId(input.getUserId());

    } else if ("OWNER".equalsIgnoreCase(input.getUserType())) {

      bookings = bookingGateway.findByOwnerId(input.getUserId());

    } else {

      throw new InvalidInputException("Invalid user type");

    }

    log.info("Finished list bookings operation. userId={}, totalBookings={}",
        input.getUserId(),
        bookings.size());

    return bookings.stream()
        .map(this::toOutput)
        .toList();
  }

  private ListBookingsOutputDTO toOutput(Booking booking) {

    return ListBookingsOutputDTO.builder()
        .bookingId(booking.getId())
        .propertyId(booking.getProperty().getId())
        .guestId(booking.getGuest().getId())
        .startDate(booking.getDateRange().getStartDate())
        .endDate(booking.getDateRange().getEndDate())
        .status(booking.getStatus().name())
        .build();
  }
}