package com.arthur.hostfully.application.dto.block;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DeleteBlockInputDTO {

  private Long blockId;
  private Long userId;
  private String userType;

}
