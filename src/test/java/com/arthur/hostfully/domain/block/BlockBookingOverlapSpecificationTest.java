package com.arthur.hostfully.domain.block;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.property.Property;

class BlockBookingOverlapSpecificationTest {

  private BookingGateway bookingGateway;
  private BlockBookingOverlapSpecification specification;

  @BeforeEach
  void setup() {
    bookingGateway = mock(BookingGateway.class);
    specification = new BlockBookingOverlapSpecification(bookingGateway);
  }

  private Block validBlock() {
    Property property = mock(Property.class);
    when(property.getId()).thenReturn(1L);

    DateRange range = DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(3));

    return Block.restore(1L, property, range, null, BlockStatus.ACTIVE);
  }

  @Test
  void shouldThrowWhenBlockNull() {

    assertThrows(IllegalArgumentException.class, () -> specification.overlaps(null));
  }

  @Test
  void shouldThrowWhenPropertyNull() {

    Block block = mock(Block.class);

    when(block.getProperty()).thenReturn(null);

    assertThrows(IllegalArgumentException.class, () -> specification.overlaps(block));
  }

  @Test
  void shouldThrowWhenPropertyIdNull() {

    Property property = mock(Property.class);
    when(property.getId()).thenReturn(null);

    DateRange range = DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(3));

    Block block = Block.restore(1L, property, range, null, BlockStatus.ACTIVE);

    assertThrows(IllegalArgumentException.class, () -> specification.overlaps(block));
  }

  @Test
  void shouldReturnTrueWhenOverlapExists() {

    Block block = validBlock();

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(true);

    boolean result = specification.overlaps(block);

    assertTrue(result);

    verify(bookingGateway).existsOverlappingBooking(eq(1L), eq(block.getDateRange()));
  }

  @Test
  void shouldReturnFalseWhenNoOverlapExists() {

    Block block = validBlock();

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(false);

    boolean result = specification.overlaps(block);

    assertFalse(result);

    verify(bookingGateway).existsOverlappingBooking(eq(1L), eq(block.getDateRange()));
  }
}
