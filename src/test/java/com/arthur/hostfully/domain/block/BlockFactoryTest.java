package com.arthur.hostfully.domain.block;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.property.Property;

class BlockFactoryTest {

  private BlockOverlapSpecification blockOverlapSpecification;
  private BlockBookingOverlapSpecification blockBookingOverlapSpecification;

  private BlockFactory factory;

  @BeforeEach
  void setup() {
    blockOverlapSpecification = mock(BlockOverlapSpecification.class);
    blockBookingOverlapSpecification = mock(BlockBookingOverlapSpecification.class);

    factory = new BlockFactory(blockOverlapSpecification, blockBookingOverlapSpecification);
  }

  private Property mockProperty() {
    Property property = mock(Property.class);
    when(property.getId()).thenReturn(1L);
    return property;
  }

  private DateRange validRange() {
    return DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(5));
  }

  @Test
  void shouldThrowWhenPropertyNull() {

    DateRange range = validRange();

    assertThrows(IllegalArgumentException.class, () -> factory.create(null, range, "Maintenance"));
  }

  @Test
  void shouldThrowWhenDateRangeNull() {

    Property property = mockProperty();

    assertThrows(IllegalArgumentException.class,
        () -> factory.create(property, null, "Maintenance"));
  }

  @Test
  void shouldThrowWhenReasonNull() {

    Property property = mockProperty();
    DateRange range = validRange();

    assertThrows(IllegalArgumentException.class, () -> factory.create(property, range, null));
  }

  @Test
  void shouldThrowWhenStartDateInPast() {

    Property property = mockProperty();

    DateRange range = DateRange.create(LocalDate.now().minusDays(1), LocalDate.now().plusDays(3));

    assertThrows(IllegalStateException.class, () -> factory.create(property, range, "Maintenance"));
  }

  @Test
  void shouldThrowWhenBlockOverlapExists() {

    Property property = mockProperty();
    DateRange range = validRange();

    when(blockOverlapSpecification.overlaps(any())).thenReturn(true);

    assertThrows(IllegalStateException.class, () -> factory.create(property, range, "Maintenance"));

    verify(blockOverlapSpecification).overlaps(any());
  }

  @Test
  void shouldThrowWhenBookingOverlapExists() {

    Property property = mockProperty();
    DateRange range = validRange();

    when(blockOverlapSpecification.overlaps(any())).thenReturn(false);

    when(blockBookingOverlapSpecification.overlaps(any())).thenReturn(true);

    assertThrows(IllegalStateException.class, () -> factory.create(property, range, "Maintenance"));

    verify(blockBookingOverlapSpecification).overlaps(any());
  }

  @Test
  void shouldCreateBlockSuccessfully() {

    Property property = mockProperty();
    DateRange range = validRange();

    when(blockOverlapSpecification.overlaps(any())).thenReturn(false);

    when(blockBookingOverlapSpecification.overlaps(any())).thenReturn(false);

    Block block = factory.create(property, range, "Maintenance");

    assertNotNull(block);
    assertEquals(property, block.getProperty());
    assertEquals(range, block.getDateRange());
    assertEquals("Maintenance", block.getReason());
    assertTrue(block.isActive());

    verify(blockOverlapSpecification).overlaps(any());
    verify(blockBookingOverlapSpecification).overlaps(any());
  }
}
