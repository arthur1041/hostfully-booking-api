package com.arthur.hostfully.domain.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.property.Property;

class BookingFactoryTest {

  private BookingOverlapSpecification bookingOverlapSpecification;
  private BookingBlockOverlapSpecification bookingBlockOverlapSpecification;

  private BookingFactory factory;

  @BeforeEach
  void setup() {

    bookingOverlapSpecification = mock(BookingOverlapSpecification.class);
    bookingBlockOverlapSpecification = mock(BookingBlockOverlapSpecification.class);

    factory = new BookingFactory(bookingOverlapSpecification, bookingBlockOverlapSpecification);
  }

  private Property mockProperty() {
    Property property = mock(Property.class);
    when(property.getId()).thenReturn(1L);
    return property;
  }

  private Guest mockGuest() {
    return mock(Guest.class);
  }

  private DateRange validRange() {
    return DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(5));
  }

  @Test
  void shouldThrowWhenPropertyNull() {

    assertThrows(IllegalArgumentException.class,
        () -> factory.create(null, mockGuest(), validRange()));
  }

  @Test
  void shouldThrowWhenGuestNull() {

    assertThrows(IllegalArgumentException.class,
        () -> factory.create(mockProperty(), null, validRange()));
  }

  @Test
  void shouldThrowWhenDateRangeNull() {

    assertThrows(IllegalArgumentException.class,
        () -> factory.create(mockProperty(), mockGuest(), null));
  }

  @Test
  void shouldThrowWhenStartDateInPast() {

    DateRange range = DateRange.create(LocalDate.now().minusDays(1), LocalDate.now().plusDays(3));

    assertThrows(IllegalArgumentException.class,
        () -> factory.create(mockProperty(), mockGuest(), range));
  }

  @Test
  void shouldThrowWhenBookingOverlapExists() {

    when(bookingOverlapSpecification.overlaps(any())).thenReturn(true);

    assertThrows(IllegalStateException.class,
        () -> factory.create(mockProperty(), mockGuest(), validRange()));
  }

  @Test
  void shouldThrowWhenBlockOverlapExists() {

    when(bookingOverlapSpecification.overlaps(any())).thenReturn(false);

    when(bookingBlockOverlapSpecification.overlaps(any())).thenReturn(true);

    assertThrows(IllegalStateException.class,
        () -> factory.create(mockProperty(), mockGuest(), validRange()));
  }

  @Test
  void shouldCreateBookingSuccessfully() {

    when(bookingOverlapSpecification.overlaps(any())).thenReturn(false);

    when(bookingBlockOverlapSpecification.overlaps(any())).thenReturn(false);

    Booking booking = factory.create(mockProperty(), mockGuest(), validRange());

    assertNotNull(booking);
    assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
  }
}
