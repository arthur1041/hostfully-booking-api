package com.arthur.hostfully.application.dto.booking;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CancelBookingOutputDTO {

  private Long bookingId;

  private String status;

}
