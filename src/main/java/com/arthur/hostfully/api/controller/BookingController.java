package com.arthur.hostfully.api.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.arthur.hostfully.api.mapper.BookingApiMapper;
import com.arthur.hostfully.api.request.CreateBookingRequest;
import com.arthur.hostfully.api.request.RebookBookingRequest;
import com.arthur.hostfully.api.request.UpdateBookingRequest;
import com.arthur.hostfully.api.response.CancelBookingResponse;
import com.arthur.hostfully.api.response.CreateBookingResponse;
import com.arthur.hostfully.api.response.DeleteBookingResponse;
import com.arthur.hostfully.api.response.GetBookingResponse;
import com.arthur.hostfully.api.response.ListBookingsResponse;
import com.arthur.hostfully.api.response.RebookBookingResponse;
import com.arthur.hostfully.api.response.UpdateBookingResponse;
import com.arthur.hostfully.application.dto.booking.*;
import com.arthur.hostfully.application.usecases.booking.*;
import com.arthur.hostfully.infrastructure.exception.ApiError;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

@Tag(name = "Bookings", description = "Operations related to property bookings")
@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

  private final CreateBookingUseCase createBookingUseCase;
  private final CancelBookingUseCase cancelBookingUseCase;
  private final ListBookingsUseCase listBookingsUseCase;
  private final GetBookingUseCase getBookingUseCase;
  private final UpdateBookingUseCase updateBookingUseCase;
  private final RebookBookingUseCase rebookBookingUseCase;
  private final DeleteBookingUseCase deleteBookingUseCase;
  private final BookingApiMapper bookingApiMapper;

  @Operation(summary = "Create a booking", description = "Creates a booking for a property within a given date range")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Booking created successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "403", description = "Only guests can create bookings", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "404", description = "Guest or property not found", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "409", description = "Booking overlaps with existing booking or block", content = @Content(schema = @Schema(implementation = ApiError.class)))
  })
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<CreateBookingResponse> createBooking(

      @Parameter(description = "User type performing the request (GUEST)", example = "GUEST", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId,

      @RequestBody CreateBookingRequest request) {

    CreateBookingInputDTO input = bookingApiMapper.toInputDTO(request, userId, userType);

    CreateBookingOutputDTO output = createBookingUseCase.execute(input);

    CreateBookingResponse response = bookingApiMapper.toResponse(output);

    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Cancel a booking", description = "Cancels an existing booking")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Booking cancelled successfully"),
      @ApiResponse(responseCode = "403", description = "User not authorized", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content(schema = @Schema(implementation = ApiError.class)))
  })
  @PatchMapping("/{id}/cancel")
  public ResponseEntity<CancelBookingResponse> cancelBooking(

      @Parameter(description = "Booking ID", example = "1", required = true) @PathVariable Long id,

      @Parameter(description = "User type performing the request (GUEST or OWNER)", example = "GUEST", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId) {

    CancelBookingInputDTO input = bookingApiMapper.toCancelInputDTO(id, userId, userType);

    CancelBookingOutputDTO output = cancelBookingUseCase.execute(input);

    CancelBookingResponse response = bookingApiMapper.toCancelResponse(output);

    return ResponseEntity.ok(response);
  }

  @Operation(summary = "List bookings", description = "Lists bookings associated with the authenticated user")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Bookings retrieved successfully")
  })
  @GetMapping
  public ResponseEntity<List<ListBookingsResponse>> listBookings(

      @Parameter(description = "User type performing the request (GUEST or OWNER)", example = "OWNER", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId) {

    ListBookingsInputDTO input = bookingApiMapper.toListBookingsInputDTO(userId, userType);

    List<ListBookingsOutputDTO> output = listBookingsUseCase.execute(input);

    List<ListBookingsResponse> response = output.stream()
        .map(bookingApiMapper::toListBookingsResponse)
        .toList();

    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Get booking by ID", description = "Retrieves details of a specific booking")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Booking retrieved successfully"),
      @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content(schema = @Schema(implementation = ApiError.class)))
  })
  @GetMapping("/{id}")
  public ResponseEntity<GetBookingResponse> getBooking(

      @Parameter(description = "Booking ID", example = "1", required = true) @PathVariable Long id,

      @Parameter(description = "User type performing the request", example = "OWNER", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId) {

    GetBookingInputDTO input = bookingApiMapper.toGetBookingInputDTO(id, userId, userType);

    GetBookingOutputDTO output = getBookingUseCase.execute(input);

    GetBookingResponse response = bookingApiMapper.toGetBookingResponse(output);

    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Update a booking", description = "Updates booking dates or guest information")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Booking updated successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "403", description = "User not authorized", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "404", description = "Booking or guest not found", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "409", description = "Booking overlaps with existing booking or block", content = @Content(schema = @Schema(implementation = ApiError.class)))
  })
  @PatchMapping("/{id}")
  public ResponseEntity<UpdateBookingResponse> updateBooking(

      @Parameter(description = "Booking ID", example = "1", required = true) @PathVariable Long id,

      @Parameter(description = "User type performing the request", example = "OWNER", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId,

      @RequestBody UpdateBookingRequest request) {

    UpdateBookingInputDTO input = bookingApiMapper.toUpdateBookingInputDTO(id, userId, userType, request);

    UpdateBookingOutputDTO output = updateBookingUseCase.execute(input);

    UpdateBookingResponse response = bookingApiMapper.toUpdateBookingResponse(output);

    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Rebook a booking", description = "Rebooks a previously cancelled booking with new dates")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Booking rebooked successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "403", description = "User not authorized", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "409", description = "Booking overlaps with existing booking or block", content = @Content(schema = @Schema(implementation = ApiError.class)))
  })
  @PostMapping("/{id}/rebook")
  public ResponseEntity<RebookBookingResponse> rebookBooking(

      @Parameter(description = "Booking ID", example = "1", required = true) @PathVariable Long id,

      @Parameter(description = "User type performing the request", example = "GUEST", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId,

      @RequestBody RebookBookingRequest request) {

    RebookBookingInputDTO input = bookingApiMapper.toRebookInputDTO(
        id,
        userId,
        userType,
        request);

    RebookBookingOutputDTO output = rebookBookingUseCase.execute(input);

    RebookBookingResponse response = bookingApiMapper.toRebookBookingResponse(output);

    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Delete a booking", description = "Deletes a booking from the system")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Booking deleted successfully"),
      @ApiResponse(responseCode = "403", description = "User not authorized", content = @Content(schema = @Schema(implementation = ApiError.class))),
      @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content(schema = @Schema(implementation = ApiError.class)))
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<DeleteBookingResponse> deleteBooking(

      @Parameter(description = "Booking ID", example = "1", required = true) @PathVariable Long id,

      @Parameter(description = "User type performing the request", example = "OWNER", required = true) @RequestHeader("X-User-Type") String userType,

      @Parameter(description = "ID of the authenticated user", example = "1", required = true) @RequestHeader("X-User-Id") Long userId) {

    DeleteBookingInputDTO input = bookingApiMapper.toDeleteBookingInputDTO(id, userId, userType);

    DeleteBookingOutputDTO output = deleteBookingUseCase.execute(input);

    DeleteBookingResponse response = bookingApiMapper.toDeleteBookingResponse(output);

    return ResponseEntity.ok(response);
  }

}