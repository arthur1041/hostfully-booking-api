package com.arthur.hostfully.domain.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.property.Property;

class BookingTest {

  private Property mockProperty() {
    return mock(Property.class);
  }

  private Guest mockGuest() {
    return mock(Guest.class);
  }

  private DateRange validRange() {
    return DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(5));
  }

  @Test
  void shouldCreateBookingSuccessfully() {

    Booking booking = Booking.create(mockProperty(), validRange(), mockGuest());

    assertNull(booking.getId());
    assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
  }

  @Test
  void shouldRestoreBookingSuccessfully() {

    Booking booking =
        Booking.restore(1L, mockProperty(), validRange(), mockGuest(), BookingStatus.CONFIRMED);

    assertEquals(1L, booking.getId());
    assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
  }

  @Test
  void shouldThrowWhenPropertyNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Booking.create(null, validRange(), mockGuest()));
  }

  @Test
  void shouldThrowWhenDateRangeNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Booking.create(mockProperty(), null, mockGuest()));
  }

  @Test
  void shouldThrowWhenGuestNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Booking.create(mockProperty(), validRange(), null));
  }

  @Test
  void shouldCancelBookingSuccessfully() {

    Booking booking = Booking.create(mockProperty(), validRange(), mockGuest());

    booking.cancel();

    assertTrue(booking.isCancelled());
  }

  @Test
  void shouldThrowWhenCancelAlreadyCancelled() {

    Booking booking =
        Booking.restore(1L, mockProperty(), validRange(), mockGuest(), BookingStatus.CANCELLED);

    assertThrows(IllegalStateException.class, booking::cancel);
  }

  @Test
  void shouldThrowWhenCancelCompletedBooking() {

    Booking booking =
        Booking.restore(1L, mockProperty(), validRange(), mockGuest(), BookingStatus.COMPLETED);

    assertThrows(IllegalStateException.class, booking::cancel);
  }

  @Test
  void shouldUpdateDatesSuccessfully() {

    Booking booking = Booking.create(mockProperty(), validRange(), mockGuest());

    DateRange newRange =
        DateRange.create(LocalDate.now().plusDays(10), LocalDate.now().plusDays(12));

    booking.updateDates(newRange);

    assertEquals(newRange, booking.getDateRange());
  }

  @Test
  void shouldThrowWhenUpdateDatesNull() {

    Booking booking = Booking.create(mockProperty(), validRange(), mockGuest());

    assertThrows(IllegalArgumentException.class, () -> booking.updateDates(null));
  }

  @Test
  void shouldThrowWhenUpdateDatesCancelled() {

    Booking booking =
        Booking.restore(1L, mockProperty(), validRange(), mockGuest(), BookingStatus.CANCELLED);

    assertThrows(IllegalStateException.class, () -> booking.updateDates(validRange()));
  }

  @Test
  void shouldThrowWhenUpdateDatesCompleted() {

    Booking booking =
        Booking.restore(1L, mockProperty(), validRange(), mockGuest(), BookingStatus.COMPLETED);

    assertThrows(IllegalStateException.class, () -> booking.updateDates(validRange()));
  }

  @Test
  void shouldRebookSuccessfully() {

    Booking booking =
        Booking.restore(1L, mockProperty(), validRange(), mockGuest(), BookingStatus.CANCELLED);

    DateRange newRange =
        DateRange.create(LocalDate.now().plusDays(10), LocalDate.now().plusDays(15));

    booking.rebook(newRange);

    assertEquals(newRange, booking.getDateRange());
    assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
  }

  @Test
  void shouldThrowWhenRebookNotCancelled() {

    Booking booking = Booking.create(mockProperty(), validRange(), mockGuest());

    assertThrows(IllegalStateException.class, () -> booking.rebook(validRange()));
  }

  @Test
  void shouldUpdateGuestSuccessfully() {

    Booking booking = Booking.create(mockProperty(), validRange(), mockGuest());

    Guest newGuest = mockGuest();

    booking.updateGuest(newGuest);

    assertEquals(newGuest, booking.getGuest());
  }

  @Test
  void shouldThrowWhenUpdateGuestNull() {

    Booking booking = Booking.create(mockProperty(), validRange(), mockGuest());

    assertThrows(IllegalArgumentException.class, () -> booking.updateGuest(null));
  }

  @Test
  void shouldThrowWhenUpdateGuestCancelled() {

    Booking booking =
        Booking.restore(1L, mockProperty(), validRange(), mockGuest(), BookingStatus.CANCELLED);

    assertThrows(IllegalStateException.class, () -> booking.updateGuest(mockGuest()));
  }

  @Test
  void shouldThrowWhenUpdateGuestCompleted() {

    Booking booking =
        Booking.restore(1L, mockProperty(), validRange(), mockGuest(), BookingStatus.COMPLETED);

    assertThrows(IllegalStateException.class, () -> booking.updateGuest(mockGuest()));
  }

  @Test
  void shouldThrowWhenRebookDateRangeNull() {

    Booking booking =
        Booking.restore(1L, mockProperty(), validRange(), mockGuest(), BookingStatus.CANCELLED);

    assertThrows(IllegalArgumentException.class, () -> booking.rebook(null));
  }
}
