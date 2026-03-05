package com.arthur.hostfully.application.dto.booking;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DeleteBookingInputDTO {

  private Long bookingId;

  private Long userId;

  private String userType;

}