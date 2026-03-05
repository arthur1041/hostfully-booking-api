package com.arthur.hostfully.api.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.arthur.hostfully.api.mapper.BlockApiMapper;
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
import com.arthur.hostfully.application.usecases.block.CreateBlockUseCase;
import com.arthur.hostfully.application.usecases.block.DeleteBlockUseCase;
import com.arthur.hostfully.application.usecases.block.UpdateBlockUseCase;
import com.arthur.hostfully.infrastructure.exception.ApiError;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@Tag(name = "Blocks", description = "Operations related to property availability blocks")
@RestController
@RequestMapping("/blocks")
@RequiredArgsConstructor
public class BlockController {

  private final CreateBlockUseCase createBlockUseCase;
  private final UpdateBlockUseCase updateBlockUseCase;
  private final DeleteBlockUseCase deleteBlockUseCase;
  private final BlockApiMapper blockApiMapper;

  @Operation(summary = "Create a block", description = "Creates a block that prevents bookings in a specific date range for a property")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Block created successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "403", description = "User not authorized", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "404", description = "Property not found", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "409", description = "Block overlaps with existing block or booking", content = @Content(schema = @Schema(implementation = ApiError.class)))
  })
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<CreateBlockResponse> createBlock(

      @Parameter(description = "User type performing the request (OWNER)", example = "OWNER", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId,

      @RequestBody CreateBlockRequest request) {

    CreateBlockInputDTO input = blockApiMapper.toInputDTO(request, userId, userType);

    CreateBlockOutputDTO output = createBlockUseCase.execute(input);

    CreateBlockResponse response = blockApiMapper.toResponse(output);

    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Update a block", description = "Updates block dates, reason, or status")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Block updated successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "403", description = "User not authorized", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "404", description = "Block not found", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "409", description = "Block overlaps with existing block or booking", content = @Content(schema = @Schema(implementation = ApiError.class)))
  })
  @PatchMapping("/{id}")
  public ResponseEntity<UpdateBlockResponse> updateBlock(

      @Parameter(description = "Block ID", example = "1", required = true) @PathVariable Long id,

      @Parameter(description = "User type performing the request (OWNER)", example = "OWNER", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId,

      @RequestBody UpdateBlockRequest request) {

    UpdateBlockInputDTO input = blockApiMapper.toUpdateInputDTO(id, userId, userType, request);

    UpdateBlockOutputDTO output = updateBlockUseCase.execute(input);

    UpdateBlockResponse response = blockApiMapper.toUpdateResponse(output);

    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Delete a block", description = "Deletes a block from the system")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Block deleted successfully"),
      @ApiResponse(responseCode = "403", description = "User not authorized", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "404", description = "Block not found", content = @Content(schema = @Schema(implementation = ApiError.class)))
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<DeleteBlockResponse> deleteBlock(

      @Parameter(description = "Block ID", example = "1", required = true) @PathVariable Long id,

      @Parameter(description = "User type performing the request (OWNER)", example = "OWNER", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId) {

    DeleteBlockInputDTO input = blockApiMapper.toDeleteInputDTO(
        id,
        userId,
        userType);

    DeleteBlockOutputDTO output = deleteBlockUseCase.execute(input);

    DeleteBlockResponse response = blockApiMapper.toDeleteResponse(output);

    return ResponseEntity.ok(response);
  }

}