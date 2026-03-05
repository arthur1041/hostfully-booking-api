package com.arthur.hostfully.application.dto.block;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreateBlockOutputDTO {

  private Long blockId;

  private Long propertyId;

  private String startDate;

  private String endDate;

  private String status;

}