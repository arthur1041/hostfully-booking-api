package com.arthur.hostfully.application.dto.booking;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DeleteBookingOutputDTO {

  private Long bookingId;

  private String message;

}