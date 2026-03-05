package com.arthur.hostfully.domain.common;

public enum AreaUnits {

  SQUARE_METERS(1.0),
  SQUARE_FEET(0.092903),
  ACRES(4046.8564224),
  HECTARES(10000.0);

  private final double toSquareMetersFactor;

  AreaUnits(double factor) {
    this.toSquareMetersFactor = factor;
  }

  public double toSquareMeters(double value) {
    return value * toSquareMetersFactor;
  }
}