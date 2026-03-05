package com.arthur.hostfully.application.dto.booking;

import java.time.LocalDate;
import com.arthur.hostfully.domain.booking.Booking;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreateBookingOutputDTO {
  Long bookingId;
  Long propertyId;
  Long guestId;
  LocalDate startDate;
  LocalDate endDate;
  String status;

  public static CreateBookingOutputDTO from(Booking booking) {
    return CreateBookingOutputDTO.builder()
        .bookingId(booking.getId())
        .propertyId(booking.getProperty().getId())
        .guestId(booking.getGuest().getId())
        .startDate(booking.getDateRange().getStartDate())
        .endDate(booking.getDateRange().getEndDate())
        .status(booking.getStatus().name())
        .build();
  }
}
