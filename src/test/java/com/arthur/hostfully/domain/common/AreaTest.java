package com.arthur.hostfully.domain.common;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AreaTest {

  @Test
  void shouldCreateAreaSuccessfully() {

    Area area = Area.create(10, 20, AreaUnits.SQUARE_METERS);

    assertEquals(10, area.getWidth());
    assertEquals(20, area.getLength());
    assertEquals(AreaUnits.SQUARE_METERS, area.getUnit());
  }

  @Test
  void shouldThrowWhenWidthNotPositive() {

    assertThrows(IllegalArgumentException.class, () -> Area.create(0, 10, AreaUnits.SQUARE_METERS));
  }

  @Test
  void shouldThrowWhenLengthNotPositive() {

    assertThrows(IllegalArgumentException.class, () -> Area.create(10, 0, AreaUnits.SQUARE_METERS));
  }

  @Test
  void shouldThrowWhenUnitNull() {

    assertThrows(IllegalArgumentException.class, () -> Area.create(10, 10, null));
  }

  @Test
  void shouldCalculateAreaCorrectly() {

    Area area = Area.create(5, 4, AreaUnits.SQUARE_METERS);

    assertEquals(20.0, area.getArea());
  }

  @Test
  void shouldRespectEqualsAndHashCode() {

    Area a1 = Area.create(5, 4, AreaUnits.SQUARE_METERS);
    Area a2 = Area.create(5, 4, AreaUnits.SQUARE_METERS);

    assertEquals(a1, a2);
    assertEquals(a1.hashCode(), a2.hashCode());
  }
}
