package com.arthur.hostfully.application.dto.booking;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CancelBookingInputDTO {

  private Long bookingId;

  private Long userId;

  private String userType;

}
