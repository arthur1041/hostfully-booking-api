package com.arthur.hostfully.application.usecases.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.booking.ListBookingsInputDTO;
import com.arthur.hostfully.application.dto.booking.ListBookingsOutputDTO;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.booking.BookingStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;

class ListBookingsUseCaseTest {

  @Mock
  private BookingGateway bookingGateway;

  private ListBookingsUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase = new ListBookingsUseCase(bookingGateway);
  }

  private ListBookingsInputDTO guestInput() {
    return ListBookingsInputDTO.builder().userId(10L).userType("GUEST").build();
  }

  private ListBookingsInputDTO ownerInput() {
    return ListBookingsInputDTO.builder().userId(20L).userType("OWNER").build();
  }

  private Booking mockBooking() {

    Guest guest = mock(Guest.class);
    when(guest.getId()).thenReturn(10L);

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(20L);

    Property property = mock(Property.class);
    when(property.getId()).thenReturn(100L);
    when(property.getOwner()).thenReturn(owner);

    DateRange range = DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(5));

    Booking booking = mock(Booking.class);
    when(booking.getId()).thenReturn(1L);
    when(booking.getProperty()).thenReturn(property);
    when(booking.getGuest()).thenReturn(guest);
    when(booking.getDateRange()).thenReturn(range);
    when(booking.getStatus()).thenReturn(BookingStatus.CONFIRMED);

    return booking;
  }

  @Test
  void shouldListBookingsForGuest() {

    ListBookingsInputDTO input = guestInput();

    Booking booking = mockBooking();

    when(bookingGateway.findByGuestId(10L)).thenReturn(List.of(booking));

    List<ListBookingsOutputDTO> result = useCase.execute(input);

    assertEquals(1, result.size());
    assertEquals(1L, result.get(0).getBookingId());

    verify(bookingGateway).findByGuestId(10L);
  }

  @Test
  void shouldListBookingsForOwner() {

    ListBookingsInputDTO input = ownerInput();

    Booking booking = mockBooking();

    when(bookingGateway.findByOwnerId(20L)).thenReturn(List.of(booking));

    List<ListBookingsOutputDTO> result = useCase.execute(input);

    assertEquals(1, result.size());
    assertEquals(1L, result.get(0).getBookingId());

    verify(bookingGateway).findByOwnerId(20L);
  }

  @Test
  void shouldThrowWhenUserTypeInvalid() {

    ListBookingsInputDTO input =
        ListBookingsInputDTO.builder().userId(1L).userType("ADMIN").build();

    assertThrows(InvalidInputException.class, () -> useCase.execute(input));
  }
}
