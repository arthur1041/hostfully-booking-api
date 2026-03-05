package com.arthur.hostfully.application.dto.booking;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ListBookingsInputDTO {

  private Long userId;
  private String userType;

}