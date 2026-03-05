package com.arthur.hostfully.api.request;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CreateBlockRequest {

  @Schema(description = "ID of the property that will receive the block", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
  private Long propertyId;

  @Schema(description = "Start date of the block (yyyy-MM-dd)", example = "2025-12-20", requiredMode = Schema.RequiredMode.REQUIRED)
  private String startDate;

  @Schema(description = "End date of the block (yyyy-MM-dd)", example = "2025-12-25", requiredMode = Schema.RequiredMode.REQUIRED)
  private String endDate;

  @Schema(description = "Reason for the block", example = "Owner vacation")
  private String reason;

}