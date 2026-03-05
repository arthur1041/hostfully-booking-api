package com.arthur.hostfully.api.mapper;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.api.request.CreateBookingRequest;
import com.arthur.hostfully.api.request.RebookBookingRequest;
import com.arthur.hostfully.api.request.UpdateBookingRequest;
import com.arthur.hostfully.application.dto.booking.CreateBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.CancelBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.DeleteBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.GetBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.ListBookingsOutputDTO;
import com.arthur.hostfully.application.dto.booking.RebookBookingOutputDTO;
import com.arthur.hostfully.application.dto.booking.UpdateBookingOutputDTO;

class BookingApiMapperTest {

  private BookingApiMapper mapper;

  @BeforeEach
  void setup() {
    mapper = new BookingApiMapper();
  }

  @Test
  void shouldMapCreateBookingInput() {

    CreateBookingRequest request = new CreateBookingRequest();
    request.setPropertyId(10L);
    request.setStartDate("2026-01-01");
    request.setEndDate("2026-01-05");

    var result = mapper.toInputDTO(request, 5L, "GUEST");

    assertEquals(10L, result.getPropertyId());
    assertEquals(5L, result.getGuestId());
    assertEquals("GUEST", result.getUserType());
    assertEquals("2026-01-01", result.getStartDate());
    assertEquals("2026-01-05", result.getEndDate());
  }

  @Test
  void shouldMapCreateBookingResponse() {

    var output = CreateBookingOutputDTO.builder().bookingId(1L).propertyId(2L).guestId(3L)
        .startDate(LocalDate.of(2026, 1, 1)).endDate(LocalDate.of(2026, 1, 5)).status("CONFIRMED")
        .build();

    var response = mapper.toResponse(output);

    assertEquals(1L, response.getBookingId());
    assertEquals(2L, response.getPropertyId());
    assertEquals(3L, response.getGuestId());
    assertEquals("2026-01-01", response.getStartDate());
  }

  @Test
  void shouldMapCancelBookingInput() {

    var result = mapper.toCancelInputDTO(1L, 2L, "GUEST");

    assertEquals(1L, result.getBookingId());
    assertEquals(2L, result.getUserId());
    assertEquals("GUEST", result.getUserType());
  }

  @Test
  void shouldMapCancelBookingResponse() {

    var output = CancelBookingOutputDTO.builder().bookingId(1L).status("CANCELLED").build();

    var response = mapper.toCancelResponse(output);

    assertEquals(1L, response.getBookingId());
    assertEquals("CANCELLED", response.getStatus());
  }

  @Test
  void shouldMapListBookingsInput() {

    var result = mapper.toListBookingsInputDTO(1L, "OWNER");

    assertEquals(1L, result.getUserId());
    assertEquals("OWNER", result.getUserType());
  }

  @Test
  void shouldMapListBookingsResponse() {

    var output = ListBookingsOutputDTO.builder().bookingId(1L).propertyId(2L).guestId(3L)
        .startDate(LocalDate.of(2026, 1, 1)).endDate(LocalDate.of(2026, 1, 2)).status("CONFIRMED")
        .build();

    var response = mapper.toListBookingsResponse(output);

    assertEquals(1L, response.getBookingId());
    assertEquals(2L, response.getPropertyId());
  }

  @Test
  void shouldMapGetBookingInput() {

    var result = mapper.toGetBookingInputDTO(1L, 2L, "OWNER");

    assertEquals(1L, result.getBookingId());
    assertEquals(2L, result.getUserId());
  }

  @Test
  void shouldMapGetBookingResponse() {

    var output = GetBookingOutputDTO.builder().bookingId(1L).propertyId(2L).guestId(3L)
        .startDate(LocalDate.of(2026, 1, 1)).endDate(LocalDate.of(2026, 1, 5)).status("CONFIRMED")
        .build();

    var response = mapper.toGetBookingResponse(output);

    assertEquals(1L, response.getBookingId());
    assertEquals("CONFIRMED", response.getStatus());
  }

  @Test
  void shouldMapUpdateBookingInput() {

    UpdateBookingRequest request = new UpdateBookingRequest();
    request.setStartDate("2026-01-02");
    request.setEndDate("2026-01-04");
    request.setGuestId(8L);

    var result = mapper.toUpdateBookingInputDTO(1L, 2L, "OWNER", request);

    assertEquals(1L, result.getBookingId());
    assertEquals(8L, result.getGuestId());
  }

  @Test
  void shouldMapUpdateBookingResponse() {

    var output = UpdateBookingOutputDTO.builder().bookingId(1L).propertyId(2L).guestId(3L)
        .startDate(LocalDate.of(2026, 1, 1)).endDate(LocalDate.of(2026, 1, 2)).status("CONFIRMED")
        .build();

    var response = mapper.toUpdateBookingResponse(output);

    assertEquals(1L, response.getBookingId());
  }

  @Test
  void shouldMapRebookInput() {

    RebookBookingRequest request = new RebookBookingRequest();
    request.setStartDate("2026-02-01");
    request.setEndDate("2026-02-05");

    var result = mapper.toRebookInputDTO(1L, 2L, "GUEST", request);

    assertEquals(1L, result.getBookingId());
  }

  @Test
  void shouldMapRebookResponse() {

    var output = RebookBookingOutputDTO.builder().bookingId(1L).propertyId(2L).guestId(3L)
        .startDate(LocalDate.of(2026, 2, 1)).endDate(LocalDate.of(2026, 2, 5)).status("CONFIRMED")
        .build();

    var response = mapper.toRebookBookingResponse(output);

    assertEquals(1L, response.getBookingId());
  }

  @Test
  void shouldMapDeleteInput() {

    var result = mapper.toDeleteBookingInputDTO(1L, 2L, "OWNER");

    assertEquals(1L, result.getBookingId());
    assertEquals(2L, result.getUserId());
  }

  @Test
  void shouldMapDeleteResponse() {

    var output = DeleteBookingOutputDTO.builder().bookingId(1L).message("deleted").build();

    var response = mapper.toDeleteBookingResponse(output);

    assertEquals(1L, response.getBookingId());
    assertEquals("deleted", response.getMessage());
  }
}
