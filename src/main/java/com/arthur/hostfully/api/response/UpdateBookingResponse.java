package com.arthur.hostfully.api.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UpdateBookingResponse {

  private Long bookingId;

  private Long propertyId;

  private Long guestId;

  private String startDate;

  private String endDate;

  private String status;

}
