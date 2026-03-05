package com.arthur.hostfully.application.usecases.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.booking.CancelBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.CancelBookingOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.booking.BookingStatus;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;

class CancelBookingUseCaseTest {

  @Mock
  private BookingGateway bookingGateway;

  private CancelBookingUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase = new CancelBookingUseCase(bookingGateway);
  }

  private CancelBookingInputDTO guestInput() {
    return CancelBookingInputDTO.builder().bookingId(1L).userId(10L).userType("GUEST").build();
  }

  private CancelBookingInputDTO ownerInput() {
    return CancelBookingInputDTO.builder().bookingId(1L).userId(20L).userType("OWNER").build();
  }

  private Booking mockBooking(Long guestId, Long ownerId) {

    Guest guest = mock(Guest.class);
    when(guest.getId()).thenReturn(guestId);

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(ownerId);

    Property property = mock(Property.class);
    when(property.getOwner()).thenReturn(owner);

    Booking booking = mock(Booking.class);
    when(booking.getGuest()).thenReturn(guest);
    when(booking.getProperty()).thenReturn(property);
    when(booking.getId()).thenReturn(1L);
    when(booking.getStatus()).thenReturn(BookingStatus.CANCELLED);

    return booking;
  }

  @Test
  void shouldThrowWhenBookingNotFound() {

    when(bookingGateway.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(guestInput()));
  }

  @Test
  void shouldThrowWhenUserNotAuthorized() {

    Booking booking = mockBooking(10L, 20L);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    CancelBookingInputDTO input =
        CancelBookingInputDTO.builder().bookingId(1L).userId(999L).userType("GUEST").build();

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldCancelBookingWhenGuestOwnsBooking() {

    Booking booking = mockBooking(10L, 20L);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(bookingGateway.save(booking)).thenReturn(booking);

    CancelBookingOutputDTO result = useCase.execute(guestInput());

    assertEquals(1L, result.getBookingId());
    assertEquals("CANCELLED", result.getStatus());

    verify(booking).cancel();
    verify(bookingGateway).save(booking);
  }

  @Test
  void shouldCancelBookingWhenOwnerOwnsProperty() {

    Booking booking = mockBooking(10L, 20L);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(bookingGateway.save(booking)).thenReturn(booking);

    CancelBookingOutputDTO result = useCase.execute(ownerInput());

    assertEquals(1L, result.getBookingId());
    assertEquals("CANCELLED", result.getStatus());

    verify(booking).cancel();
    verify(bookingGateway).save(booking);
  }
}
