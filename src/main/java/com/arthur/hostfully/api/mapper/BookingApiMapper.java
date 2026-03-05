package com.arthur.hostfully.api.mapper;

import org.springframework.stereotype.Component;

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
import com.arthur.hostfully.application.dto.booking.CancelBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.CancelBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.CreateBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.CreateBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.DeleteBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.DeleteBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.GetBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.GetBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.ListBookingsInputDTO;
import com.arthur.hostfully.application.dto.booking.ListBookingsOutputDTO;
import com.arthur.hostfully.application.dto.booking.RebookBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.RebookBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.UpdateBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.UpdateBookingOutputDTO;

@Component
public class BookingApiMapper {

  public CreateBookingInputDTO toInputDTO(CreateBookingRequest request, Long guestId, String userType) {

    return CreateBookingInputDTO.builder()
        .propertyId(request.getPropertyId())
        .guestId(guestId)
        .userType(userType)
        .startDate(request.getStartDate())
        .endDate(request.getEndDate())
        .build();

  }

  public CreateBookingResponse toResponse(CreateBookingOutputDTO output) {

    return CreateBookingResponse.builder()
        .bookingId(output.getBookingId())
        .propertyId(output.getPropertyId())
        .guestId(output.getGuestId())
        .startDate(output.getStartDate().toString())
        .endDate(output.getEndDate().toString())
        .status(output.getStatus())
        .build();
  }

  public CancelBookingInputDTO toCancelInputDTO(
      Long bookingId,
      Long userId,
      String userType) {

    return CancelBookingInputDTO.builder()
        .bookingId(bookingId)
        .userId(userId)
        .userType(userType)
        .build();
  }

  public CancelBookingResponse toCancelResponse(CancelBookingOutputDTO output) {

    return CancelBookingResponse.builder()
        .bookingId(output.getBookingId())
        .status(output.getStatus())
        .build();
  }

  public ListBookingsInputDTO toListBookingsInputDTO(Long userId, String userType) {

    return ListBookingsInputDTO.builder()
        .userId(userId)
        .userType(userType)
        .build();

  }

  public ListBookingsResponse toListBookingsResponse(ListBookingsOutputDTO output) {

    return ListBookingsResponse.builder()
        .bookingId(output.getBookingId())
        .propertyId(output.getPropertyId())
        .guestId(output.getGuestId())
        .startDate(output.getStartDate().toString())
        .endDate(output.getEndDate().toString())
        .status(output.getStatus())
        .build();

  }

  public GetBookingInputDTO toGetBookingInputDTO(
      Long bookingId,
      Long userId,
      String userType) {

    return GetBookingInputDTO.builder()
        .bookingId(bookingId)
        .userId(userId)
        .userType(userType)
        .build();

  }

  public GetBookingResponse toGetBookingResponse(GetBookingOutputDTO output) {

    return GetBookingResponse.builder()
        .bookingId(output.getBookingId())
        .propertyId(output.getPropertyId())
        .guestId(output.getGuestId())
        .startDate(output.getStartDate().toString())
        .endDate(output.getEndDate().toString())
        .status(output.getStatus())
        .build();

  }

  public UpdateBookingInputDTO toUpdateBookingInputDTO(
      Long bookingId,
      Long userId,
      String userType,
      UpdateBookingRequest request) {

    return UpdateBookingInputDTO.builder()
        .bookingId(bookingId)
        .userId(userId)
        .userType(userType)
        .startDate(request.getStartDate())
        .endDate(request.getEndDate())
        .guestId(request.getGuestId())
        .build();
  }

  public UpdateBookingResponse toUpdateBookingResponse(UpdateBookingOutputDTO output) {

    return UpdateBookingResponse.builder()
        .bookingId(output.getBookingId())
        .propertyId(output.getPropertyId())
        .guestId(output.getGuestId())
        .startDate(output.getStartDate().toString())
        .endDate(output.getEndDate().toString())
        .status(output.getStatus())
        .build();

  }

  public RebookBookingInputDTO toRebookInputDTO(
      Long bookingId,
      Long userId,
      String userType,
      RebookBookingRequest request) {

    return RebookBookingInputDTO.builder()
        .bookingId(bookingId)
        .userId(userId)
        .userType(userType)
        .startDate(request.getStartDate())
        .endDate(request.getEndDate())
        .build();
  }

  public RebookBookingResponse toRebookBookingResponse(RebookBookingOutputDTO output) {

    return RebookBookingResponse.builder()
        .bookingId(output.getBookingId())
        .propertyId(output.getPropertyId())
        .guestId(output.getGuestId())
        .startDate(output.getStartDate().toString())
        .endDate(output.getEndDate().toString())
        .status(output.getStatus())
        .build();
  }

  public DeleteBookingInputDTO toDeleteBookingInputDTO(
      Long bookingId,
      Long userId,
      String userType) {

    return DeleteBookingInputDTO.builder()
        .bookingId(bookingId)
        .userId(userId)
        .userType(userType)
        .build();
  }

  public DeleteBookingResponse toDeleteBookingResponse(DeleteBookingOutputDTO output) {

    return DeleteBookingResponse.builder()
        .bookingId(output.getBookingId())
        .message(output.getMessage())
        .build();
  }
}