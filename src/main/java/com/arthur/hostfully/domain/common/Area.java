package com.arthur.hostfully.domain.common;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class Area {

  private final int width;
  private final int length;
  private final AreaUnits unit;

  private Area(int width, int length, AreaUnits unit) {
    if (width <= 0 || length <= 0) {
      throw new IllegalArgumentException("Width and length must be positive integers");
    }
    if (unit == null) {
      throw new IllegalArgumentException("Unit cannot be null");
    }

    this.width = width;
    this.length = length;
    this.unit = unit;
  }

  public static Area create(int width, int length, AreaUnits unit) {
    return new Area(width, length, unit);
  }

  public double getArea() {
    return width * length;
  }

}