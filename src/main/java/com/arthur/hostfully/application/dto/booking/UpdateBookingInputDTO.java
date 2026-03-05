package com.arthur.hostfully.application.dto.booking;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UpdateBookingInputDTO {

  private Long bookingId;
  private Long userId;
  private String userType;

  private String startDate;
  private String endDate;
  private Long guestId;

}
