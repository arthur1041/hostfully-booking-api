package com.arthur.hostfully.api.mapper;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.api.request.CreateBlockRequest;
import com.arthur.hostfully.api.request.UpdateBlockRequest;
import com.arthur.hostfully.api.response.CreateBlockResponse;
import com.arthur.hostfully.api.response.DeleteBlockResponse;
import com.arthur.hostfully.api.response.UpdateBlockResponse;
import com.arthur.hostfully.application.dto.block.CreateBlockInputDTO;
import com.arthur.hostfully.application.dto.block.CreateBlockOutputDTO;
import com.arthur.hostfully.application.dto.block.DeleteBlockInputDTO;
import com.arthur.hostfully.application.dto.block.DeleteBlockOutputDTO;
import com.arthur.hostfully.application.dto.block.UpdateBlockInputDTO;
import com.arthur.hostfully.application.dto.block.UpdateBlockOutputDTO;

@Component
public class BlockApiMapper {

  public CreateBlockInputDTO toInputDTO(
      CreateBlockRequest request,
      Long ownerId,
      String userType) {

    return CreateBlockInputDTO.builder()
        .propertyId(request.getPropertyId())
        .ownerId(ownerId)
        .userType(userType)
        .startDate(request.getStartDate())
        .endDate(request.getEndDate())
        .reason(request.getReason())
        .build();
  }

  public CreateBlockResponse toResponse(CreateBlockOutputDTO output) {

    return CreateBlockResponse.builder()
        .blockId(output.getBlockId())
        .propertyId(output.getPropertyId())
        .startDate(output.getStartDate())
        .endDate(output.getEndDate())
        .status(output.getStatus())
        .build();
  }

  public UpdateBlockInputDTO toUpdateInputDTO(
      Long id,
      Long userId,
      String userType,
      UpdateBlockRequest request) {

    return UpdateBlockInputDTO.builder()
        .blockId(id)
        .userId(userId)
        .userType(userType)
        .startDate(request.getStartDate())
        .endDate(request.getEndDate())
        .reason(request.getReason())
        .status(request.getStatus())
        .build();
  }

  public UpdateBlockResponse toUpdateResponse(UpdateBlockOutputDTO output) {

    return UpdateBlockResponse.builder()
        .blockId(output.getBlockId())
        .propertyId(output.getPropertyId())
        .startDate(output.getStartDate())
        .endDate(output.getEndDate())
        .reason(output.getReason())
        .status(output.getStatus())
        .build();
  }

  public DeleteBlockInputDTO toDeleteInputDTO(
      Long blockId,
      Long userId,
      String userType) {

    return DeleteBlockInputDTO.builder()
        .blockId(blockId)
        .userId(userId)
        .userType(userType)
        .build();
  }

  public DeleteBlockResponse toDeleteResponse(DeleteBlockOutputDTO output) {

    return DeleteBlockResponse.builder()
        .blockId(output.getBlockId())
        .message("Block deleted successfully")
        .build();
  }

}