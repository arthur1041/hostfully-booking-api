package com.arthur.hostfully.application.dto.booking;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CreateBookingInputDTO {
  private Long propertyId;
  private Long guestId;
  private String userType;
  private String startDate;
  private String endDate;

}
