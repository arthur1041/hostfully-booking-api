package com.arthur.hostfully.domain.booking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.property.Property;

class BookingOverlapSpecificationTest {

  private BookingGateway bookingGateway;
  private BookingOverlapSpecification specification;

  @BeforeEach
  void setup() {
    bookingGateway = mock(BookingGateway.class);
    specification = new BookingOverlapSpecification(bookingGateway);
  }

  @Test
  void shouldThrowWhenBookingNull() {
    assertThrows(IllegalArgumentException.class, () -> specification.overlaps(null));
  }

  @Test
  void shouldThrowWhenPropertyNull() {

    Booking booking = mock(Booking.class);
    when(booking.getProperty()).thenReturn(null);

    assertThrows(IllegalArgumentException.class, () -> specification.overlaps(booking));
  }

  @Test
  void shouldThrowWhenPropertyIdNull() {

    Property property = mock(Property.class);
    when(property.getId()).thenReturn(null);

    Booking booking = mock(Booking.class);
    when(booking.getProperty()).thenReturn(property);

    assertThrows(IllegalArgumentException.class, () -> specification.overlaps(booking));
  }

  @Test
  void shouldReturnTrueWhenOverlapExists() {

    Property property = mock(Property.class);
    when(property.getId()).thenReturn(1L);

    DateRange range = DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(3));

    Booking booking = mock(Booking.class);
    when(booking.getProperty()).thenReturn(property);
    when(booking.getDateRange()).thenReturn(range);

    when(bookingGateway.existsOverlappingBooking(1L, range)).thenReturn(true);

    boolean result = specification.overlaps(booking);

    assertTrue(result);

    verify(bookingGateway).existsOverlappingBooking(1L, range);
  }

  @Test
  void shouldReturnFalseWhenNoOverlapExists() {

    Property property = mock(Property.class);
    when(property.getId()).thenReturn(1L);

    DateRange range = DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(3));

    Booking booking = mock(Booking.class);
    when(booking.getProperty()).thenReturn(property);
    when(booking.getDateRange()).thenReturn(range);

    when(bookingGateway.existsOverlappingBooking(1L, range)).thenReturn(false);

    boolean result = specification.overlaps(booking);

    assertFalse(result);

    verify(bookingGateway).existsOverlappingBooking(1L, range);
  }
}
