package com.arthur.hostfully.application.dto.block;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UpdateBlockInputDTO {

  private Long blockId;

  private Long userId;

  private String userType;

  private String startDate;

  private String endDate;

  private String reason;

  private String status;

}