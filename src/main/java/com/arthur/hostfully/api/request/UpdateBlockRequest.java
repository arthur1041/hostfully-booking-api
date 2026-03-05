package com.arthur.hostfully.api.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UpdateBlockRequest {

  @Schema(description = "Updated start date of the block (yyyy-MM-dd)", example = "2025-12-21")
  private String startDate;

  @Schema(description = "Updated end date of the block (yyyy-MM-dd)", example = "2025-12-26")
  private String endDate;

  @Schema(description = "Updated reason for the block", example = "Maintenance scheduled")
  private String reason;

  @Schema(description = "Block status", example = "ACTIVE", allowableValues = { "ACTIVE", "INACTIVE" })
  private String status;

}