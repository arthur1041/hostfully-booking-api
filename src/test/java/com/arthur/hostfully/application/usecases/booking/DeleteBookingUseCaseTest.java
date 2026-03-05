package com.arthur.hostfully.application.usecases.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.booking.DeleteBookingInputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;

class DeleteBookingUseCaseTest {

  @Mock
  private BookingGateway bookingGateway;

  private DeleteBookingUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase = new DeleteBookingUseCase(bookingGateway);
  }

  private DeleteBookingInputDTO baseInput() {
    return DeleteBookingInputDTO.builder().bookingId(1L).userId(10L).userType("GUEST").build();
  }

  private Booking mockBooking() {

    Guest guest = mock(Guest.class);
    when(guest.getId()).thenReturn(10L);

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(20L);

    Property property = mock(Property.class);
    when(property.getOwner()).thenReturn(owner);

    Booking booking = mock(Booking.class);
    when(booking.getId()).thenReturn(1L);
    when(booking.getGuest()).thenReturn(guest);
    when(booking.getProperty()).thenReturn(property);

    return booking;
  }

  @Test
  void shouldThrowWhenBookingNotFound() {

    DeleteBookingInputDTO input = baseInput();

    when(bookingGateway.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenUserNotAuthorized() {

    DeleteBookingInputDTO input = baseInput();
    input.setUserId(999L);

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldDeleteBookingWhenGuestOwnsBooking() {

    DeleteBookingInputDTO input = baseInput();

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    useCase.execute(input);

    verify(bookingGateway).deleteById(1L);
  }

  @Test
  void shouldDeleteBookingWhenOwnerOwnsProperty() {

    DeleteBookingInputDTO input = baseInput();
    input.setUserType("OWNER");
    input.setUserId(20L);

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    useCase.execute(input);

    verify(bookingGateway).deleteById(1L);
  }
}
