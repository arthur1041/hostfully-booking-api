package com.arthur.hostfully.infrastructure.exception;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Standard API error response")
public class ApiError {

  @Schema(example = "2026-03-04T21:30:10Z")
  private Instant timestamp;

  @Schema
  private int status;

  @Schema(example = "ERROR_CODE")
  private String error;

  @Schema(example = "Start date cannot be null")
  private String message;

  @Schema(example = "/bookings")
  private String path;

}
