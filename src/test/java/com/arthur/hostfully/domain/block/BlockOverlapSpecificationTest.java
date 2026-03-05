package com.arthur.hostfully.domain.block;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.property.Property;

class BlockOverlapSpecificationTest {

  private BlockGateway blockGateway;
  private BlockOverlapSpecification specification;

  @BeforeEach
  void setup() {
    blockGateway = mock(BlockGateway.class);
    specification = new BlockOverlapSpecification(blockGateway);
  }

  @Test
  void shouldThrowWhenBlockNull() {

    assertThrows(
        IllegalArgumentException.class,
        () -> specification.overlaps(null));
  }

  @Test
  void shouldThrowWhenPropertyNull() {

    Block block = mock(Block.class);
    when(block.getProperty()).thenReturn(null);

    assertThrows(
        IllegalArgumentException.class,
        () -> specification.overlaps(block));
  }

  @Test
  void shouldThrowWhenPropertyIdNull() {

    Property property = mock(Property.class);
    when(property.getId()).thenReturn(null);

    Block block = mock(Block.class);
    when(block.getProperty()).thenReturn(property);

    assertThrows(
        IllegalArgumentException.class,
        () -> specification.overlaps(block));
  }

  @Test
  void shouldReturnTrueWhenOverlapExists() {

    Property property = mock(Property.class);
    when(property.getId()).thenReturn(1L);

    DateRange range = DateRange.create(
        LocalDate.now().plusDays(1),
        LocalDate.now().plusDays(3));

    Block block = mock(Block.class);
    when(block.getProperty()).thenReturn(property);
    when(block.getDateRange()).thenReturn(range);

    when(blockGateway.existsOverlappingBlock(1L, range)).thenReturn(true);

    boolean result = specification.overlaps(block);

    assertTrue(result);

    verify(blockGateway).existsOverlappingBlock(1L, range);
  }

  @Test
  void shouldReturnFalseWhenNoOverlapExists() {

    Property property = mock(Property.class);
    when(property.getId()).thenReturn(1L);

    DateRange range = DateRange.create(
        LocalDate.now().plusDays(1),
        LocalDate.now().plusDays(3));

    Block block = mock(Block.class);
    when(block.getProperty()).thenReturn(property);
    when(block.getDateRange()).thenReturn(range);

    when(blockGateway.existsOverlappingBlock(1L, range)).thenReturn(false);

    boolean result = specification.overlaps(block);

    assertFalse(result);

    verify(blockGateway).existsOverlappingBlock(1L, range);
  }
}