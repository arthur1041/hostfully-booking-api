package com.arthur.hostfully.application.usecases.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.booking.GetBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.GetBookingOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.domain.booking.BookingStatus;

class GetBookingUseCaseTest {

  @Mock
  private BookingGateway bookingGateway;

  private GetBookingUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase = new GetBookingUseCase(bookingGateway);
  }

  private GetBookingInputDTO baseInput() {
    return GetBookingInputDTO.builder().bookingId(1L).userId(10L).userType("GUEST").build();
  }

  private Booking mockBooking() {

    Guest guest = mock(Guest.class);
    when(guest.getId()).thenReturn(10L);

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(20L);

    Property property = mock(Property.class);
    when(property.getOwner()).thenReturn(owner);
    when(property.getId()).thenReturn(100L);

    DateRange range = DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(5));

    Booking booking = mock(Booking.class);
    when(booking.getId()).thenReturn(1L);
    when(booking.getGuest()).thenReturn(guest);
    when(booking.getProperty()).thenReturn(property);
    when(booking.getDateRange()).thenReturn(range);
    when(booking.getStatus()).thenReturn(BookingStatus.CONFIRMED);

    return booking;
  }

  @Test
  void shouldThrowWhenBookingNotFound() {

    GetBookingInputDTO input = baseInput();

    when(bookingGateway.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenUserNotAuthorized() {

    GetBookingInputDTO input = baseInput();
    input.setUserId(999L);

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldReturnBookingWhenGuestOwnsBooking() {

    GetBookingInputDTO input = baseInput();

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    GetBookingOutputDTO result = useCase.execute(input);

    assertNotNull(result);
    assertEquals(1L, result.getBookingId());
    assertEquals(100L, result.getPropertyId());
    assertEquals(10L, result.getGuestId());
  }

  @Test
  void shouldReturnBookingWhenOwnerOwnsProperty() {

    GetBookingInputDTO input = baseInput();
    input.setUserType("OWNER");
    input.setUserId(20L);

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    GetBookingOutputDTO result = useCase.execute(input);

    assertNotNull(result);
    assertEquals(1L, result.getBookingId());
  }
}
