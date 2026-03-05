package com.arthur.hostfully.domain.block;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.property.Property;

class BlockTest {

  private Property mockProperty() {
    return mock(Property.class);
  }

  private DateRange validRange() {
    return DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(5));
  }

  @Test
  void shouldCreateBlockSuccessfully() {

    Property property = mockProperty();
    DateRange range = validRange();

    Block block = Block.create(property, range, "Maintenance");

    assertNull(block.getId());
    assertEquals(property, block.getProperty());
    assertEquals(range, block.getDateRange());
    assertEquals("Maintenance", block.getReason());
    assertTrue(block.isActive());
  }

  @Test
  void shouldRestoreBlockSuccessfully() {

    Property property = mockProperty();
    DateRange range = validRange();

    Block block = Block.restore(1L, property, range, "Test", BlockStatus.INACTIVE);

    assertEquals(1L, block.getId());
    assertEquals(property, block.getProperty());
    assertEquals(range, block.getDateRange());
    assertEquals("Test", block.getReason());
    assertTrue(block.isInactive());
  }

  @Test
  void shouldThrowWhenPropertyNull() {

    DateRange range = validRange();

    assertThrows(IllegalArgumentException.class,
        () -> Block.restore(1L, null, range, null, BlockStatus.ACTIVE));
  }

  @Test
  void shouldThrowWhenDateRangeNull() {

    Property property = mockProperty();

    assertThrows(IllegalArgumentException.class,
        () -> Block.restore(1L, property, null, null, BlockStatus.ACTIVE));
  }

  @Test
  void shouldThrowWhenReasonTooLong() {

    Property property = mockProperty();
    DateRange range = validRange();

    String longReason = "a".repeat(256);

    assertThrows(IllegalArgumentException.class,
        () -> Block.restore(1L, property, range, longReason, BlockStatus.ACTIVE));
  }

  @Test
  void shouldDeactivateSuccessfully() {

    Block block = Block.create(mockProperty(), validRange(), null);

    block.deactivate();

    assertTrue(block.isInactive());
  }

  @Test
  void shouldThrowWhenDeactivateExpiredBlock() {

    Block block = Block.restore(1L, mockProperty(), validRange(), null, BlockStatus.EXPIRED);

    assertThrows(IllegalStateException.class, block::deactivate);
  }

  @Test
  void shouldThrowWhenDeactivateAlreadyInactive() {

    Block block = Block.restore(1L, mockProperty(), validRange(), null, BlockStatus.INACTIVE);

    assertThrows(IllegalStateException.class, block::deactivate);
  }

  @Test
  void shouldActivateSuccessfully() {

    Block block = Block.restore(1L, mockProperty(), validRange(), null, BlockStatus.INACTIVE);

    block.activate();

    assertTrue(block.isActive());
  }

  @Test
  void shouldThrowWhenActivateExpiredBlock() {

    Block block = Block.restore(1L, mockProperty(), validRange(), null, BlockStatus.EXPIRED);

    assertThrows(IllegalStateException.class, block::activate);
  }

  @Test
  void shouldUpdateDatesSuccessfully() {

    Block block = Block.create(mockProperty(), validRange(), null);

    DateRange newRange =
        DateRange.create(LocalDate.now().plusDays(10), LocalDate.now().plusDays(15));

    block.updateDates(newRange);

    assertEquals(newRange, block.getDateRange());
  }

  @Test
  void shouldThrowWhenUpdateDatesNull() {

    Block block = Block.create(mockProperty(), validRange(), null);

    assertThrows(IllegalArgumentException.class, () -> block.updateDates(null));
  }

  @Test
  void shouldThrowWhenUpdateDatesExpiredBlock() {

    Block block = Block.restore(1L, mockProperty(), validRange(), null, BlockStatus.EXPIRED);

    DateRange newRange = validRange();

    assertThrows(IllegalStateException.class, () -> block.updateDates(newRange));
  }

  @Test
  void shouldUpdateReasonSuccessfully() {

    Block block = Block.create(mockProperty(), validRange(), null);

    block.updateReason("New reason");

    assertEquals("New reason", block.getReason());
  }

  @Test
  void shouldThrowWhenReasonTooLongOnUpdate() {

    Block block = Block.create(mockProperty(), validRange(), null);

    String longReason = "a".repeat(256);

    assertThrows(IllegalArgumentException.class, () -> block.updateReason(longReason));
  }

}
