package com.arthur.hostfully.application.usecases.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.booking.RebookBookingInputDTO;
import com.arthur.hostfully.application.exception.BusinessRuleViolationException;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.booking.BookingStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;

class RebookBookingUseCaseTest {

  @Mock
  private BookingGateway bookingGateway;

  @Mock
  private BlockGateway blockGateway;

  private RebookBookingUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase = new RebookBookingUseCase(bookingGateway, blockGateway);
  }

  private RebookBookingInputDTO validInput() {

    LocalDate start = LocalDate.now().plusDays(2);
    LocalDate end = start.plusDays(3);

    return RebookBookingInputDTO.builder().bookingId(1L).userId(10L).userType("GUEST")
        .startDate(start.toString()).endDate(end.toString()).build();
  }

  private Booking mockBooking() {

    Guest guest = mock(Guest.class);
    when(guest.getId()).thenReturn(10L);

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(20L);

    Property property = mock(Property.class);
    when(property.getId()).thenReturn(100L);
    when(property.getOwner()).thenReturn(owner);

    DateRange range = DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(2));

    Booking booking = mock(Booking.class);

    when(booking.getId()).thenReturn(1L);
    when(booking.getGuest()).thenReturn(guest);
    when(booking.getProperty()).thenReturn(property);
    when(booking.getDateRange()).thenReturn(range);
    when(booking.getStatus()).thenReturn(BookingStatus.CONFIRMED);

    return booking;
  }

  @Test
  void shouldThrowWhenDatesNull() {

    RebookBookingInputDTO input =
        RebookBookingInputDTO.builder().bookingId(1L).userId(10L).userType("GUEST").build();

    assertThrows(InvalidInputException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBookingNotFound() {

    RebookBookingInputDTO input = validInput();

    when(bookingGateway.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenUserUnauthorized() {

    RebookBookingInputDTO input = validInput();
    input.setUserId(999L);

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBookingNotCancelled() {

    RebookBookingInputDTO input = validInput();

    Booking booking = mockBooking();
    when(booking.isCancelled()).thenReturn(false);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenDateInPast() {

    RebookBookingInputDTO input = validInput();
    input.setStartDate(LocalDate.now().minusDays(1).toString());

    Booking booking = mockBooking();
    when(booking.isCancelled()).thenReturn(true);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBookingOverlapExists() {

    RebookBookingInputDTO input = validInput();

    Booking booking = mockBooking();
    when(booking.isCancelled()).thenReturn(true);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(true);

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBlockOverlapExists() {

    RebookBookingInputDTO input = validInput();

    Booking booking = mockBooking();
    when(booking.isCancelled()).thenReturn(true);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(false);

    when(blockGateway.existsOverlappingBlock(any(), any())).thenReturn(true);

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldRebookSuccessfully() {

    RebookBookingInputDTO input = validInput();

    Booking booking = mockBooking();
    when(booking.isCancelled()).thenReturn(true);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(false);

    when(blockGateway.existsOverlappingBlock(any(), any())).thenReturn(false);

    when(bookingGateway.save(booking)).thenReturn(booking);

    useCase.execute(input);

    verify(booking).rebook(any(DateRange.class));
    verify(bookingGateway).save(booking);
  }
}
