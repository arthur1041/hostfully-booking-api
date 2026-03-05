package com.arthur.hostfully.application.dto.booking;

import java.time.LocalDate;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RebookBookingOutputDTO {

  private Long bookingId;

  private Long propertyId;

  private Long guestId;

  private LocalDate startDate;

  private LocalDate endDate;

  private String status;

}
