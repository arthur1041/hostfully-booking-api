package com.arthur.hostfully.application.dto.block;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CreateBlockInputDTO {

  private Long propertyId;

  private Long ownerId;

  private String userType;

  private String startDate;

  private String endDate;

  private String reason;

}