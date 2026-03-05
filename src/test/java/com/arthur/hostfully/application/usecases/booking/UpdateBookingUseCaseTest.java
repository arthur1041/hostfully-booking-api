package com.arthur.hostfully.application.usecases.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.booking.UpdateBookingInputDTO;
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
import com.arthur.hostfully.domain.guest.GuestGateway;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;

class UpdateBookingUseCaseTest {

  @Mock
  private BookingGateway bookingGateway;

  @Mock
  private GuestGateway guestGateway;

  @Mock
  private BlockGateway blockGateway;

  private UpdateBookingUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase = new UpdateBookingUseCase(bookingGateway, guestGateway, blockGateway);
  }

  private UpdateBookingInputDTO validInput() {
    LocalDate start = LocalDate.now().plusDays(2);
    LocalDate end = start.plusDays(3);

    return UpdateBookingInputDTO.builder().bookingId(1L).userId(10L).userType("GUEST")
        .startDate(start.toString()).endDate(end.toString()).build();
  }

  private Booking mockBooking() {

    Guest guest = mock(Guest.class);
    when(guest.getId()).thenReturn(10L);

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(20L);

    Property property = mock(Property.class);
    when(property.getOwner()).thenReturn(owner);
    when(property.getId()).thenReturn(100L);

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
  void shouldThrowWhenBookingNotFound() {

    UpdateBookingInputDTO input = validInput();

    when(bookingGateway.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenUserUnauthorized() {

    UpdateBookingInputDTO input = validInput();
    input.setUserId(999L);

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBookingCancelled() {

    UpdateBookingInputDTO input = validInput();

    Booking booking = mockBooking();
    when(booking.isCancelled()).thenReturn(true);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenNothingToUpdate() {

    UpdateBookingInputDTO input =
        UpdateBookingInputDTO.builder().bookingId(1L).userId(10L).userType("GUEST").build();

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(InvalidInputException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenDateInPast() {

    UpdateBookingInputDTO input = validInput();
    input.setStartDate(LocalDate.now().minusDays(1).toString());

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBookingOverlapExists() {

    UpdateBookingInputDTO input = validInput();

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(bookingGateway.existsOverlappingBookingExcludingId(any(), any(), any())).thenReturn(true);

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBlockOverlapExists() {

    UpdateBookingInputDTO input = validInput();

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(bookingGateway.existsOverlappingBookingExcludingId(any(), any(), any())).thenReturn(false);

    when(blockGateway.existsOverlappingBlock(any(), any())).thenReturn(true);

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldUpdateDatesSuccessfully() {

    UpdateBookingInputDTO input = validInput();

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(bookingGateway.existsOverlappingBookingExcludingId(any(), any(), any())).thenReturn(false);

    when(blockGateway.existsOverlappingBlock(any(), any())).thenReturn(false);

    when(bookingGateway.save(booking)).thenReturn(booking);

    useCase.execute(input);

    verify(booking).updateDates(any(DateRange.class));
  }

  @Test
  void shouldThrowWhenGuestTryingToChangeGuest() {

    UpdateBookingInputDTO input = validInput();
    input.setGuestId(99L);

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenNewGuestNotFound() {

    UpdateBookingInputDTO input = validInput();
    input.setUserType("OWNER");
    input.setUserId(20L);
    input.setGuestId(99L);

    Booking booking = mockBooking();

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(guestGateway.findById(99L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldUpdateGuestSuccessfully() {

    UpdateBookingInputDTO input = validInput();
    input.setUserType("OWNER");
    input.setUserId(20L);
    input.setGuestId(99L);

    Booking booking = mockBooking();
    Guest newGuest = mock(Guest.class);

    when(bookingGateway.findById(1L)).thenReturn(Optional.of(booking));

    when(guestGateway.findById(99L)).thenReturn(Optional.of(newGuest));

    when(bookingGateway.save(booking)).thenReturn(booking);

    useCase.execute(input);

    verify(booking).updateGuest(newGuest);
  }
}
