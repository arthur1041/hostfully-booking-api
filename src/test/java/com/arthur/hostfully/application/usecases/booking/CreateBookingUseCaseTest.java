package com.arthur.hostfully.application.usecases.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.booking.CreateBookingInputDTO;
import com.arthur.hostfully.application.dto.booking.CreateBookingOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingFactory;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.booking.BookingStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.guest.GuestGateway;
import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.domain.property.PropertyGateway;

class CreateBookingUseCaseTest {

  @Mock
  private BookingFactory bookingFactory;

  @Mock
  private BookingGateway bookingGateway;

  @Mock
  private PropertyGateway propertyGateway;

  @Mock
  private GuestGateway guestGateway;

  private CreateBookingUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase =
        new CreateBookingUseCase(bookingFactory, bookingGateway, propertyGateway, guestGateway);
  }

  private CreateBookingInputDTO validInput() {

    LocalDate start = LocalDate.now().plusDays(1);
    LocalDate end = start.plusDays(5);

    return CreateBookingInputDTO.builder().userType("GUEST").propertyId(1L).guestId(10L)
        .startDate(start.toString()).endDate(end.toString()).build();
  }

  @Test
  void shouldThrowWhenUserIsNotGuest() {

    CreateBookingInputDTO input = validInput();
    input.setUserType("OWNER");

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenPropertyNotFound() {

    CreateBookingInputDTO input = validInput();

    when(propertyGateway.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenGuestNotFound() {

    CreateBookingInputDTO input = validInput();

    Property property = mock(Property.class);

    when(propertyGateway.findById(1L)).thenReturn(Optional.of(property));

    when(guestGateway.findById(10L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldCreateBookingSuccessfully() {

    CreateBookingInputDTO input = validInput();

    Property property = mock(Property.class);
    Guest guest = mock(Guest.class);
    Booking booking = mock(Booking.class);

    DateRange range = DateRange.create(input.getStartDate(), input.getEndDate());

    when(propertyGateway.findById(1L)).thenReturn(Optional.of(property));

    when(guestGateway.findById(10L)).thenReturn(Optional.of(guest));

    when(bookingFactory.create(any(), any(), any())).thenReturn(booking);

    when(bookingGateway.save(booking)).thenReturn(booking);

    when(booking.getId()).thenReturn(100L);
    when(booking.getProperty()).thenReturn(property);
    when(booking.getGuest()).thenReturn(guest);
    when(booking.getDateRange()).thenReturn(range);
    when(booking.getStatus()).thenReturn(BookingStatus.CONFIRMED);

    CreateBookingOutputDTO result = useCase.execute(input);

    assertNotNull(result);

    verify(bookingFactory).create(eq(property), eq(guest), any(DateRange.class));
    verify(bookingGateway).save(booking);
  }

  @Test
  void shouldThrowWhenDatesAreNull() {

    CreateBookingInputDTO input = validInput();

    input.setStartDate(null);

    assertThrows(InvalidInputException.class, () -> useCase.execute(input));

    verifyNoInteractions(propertyGateway, guestGateway, bookingFactory, bookingGateway);
  }
}
