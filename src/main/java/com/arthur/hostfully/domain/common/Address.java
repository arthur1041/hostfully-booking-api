package com.arthur.hostfully.domain.common;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class Address {

  private final String houseNumber;

  private final String additionalInfo;

  private final String street;

  private final String city;

  private final String state;

  private final String postalCode;

  private final String country;

  private Address(String houseNumber, String additionalInfo, String street, String city, String state,
      String postalCode, String country) {
    if (postalCode == null) {
      throw new IllegalArgumentException("Postal code cannot be null");
    }

    if (country == null) {
      throw new IllegalArgumentException("Country cannot be null");
    }

    if (postalCode.length() > 20) {
      throw new IllegalArgumentException("Postal code cannot be longer than 20 characters");
    }

    if (country != null && country.length() > 100) {
      throw new IllegalArgumentException("Country cannot be longer than 100 characters");
    }

    if (additionalInfo != null && additionalInfo.length() > 100) {
      throw new IllegalArgumentException("Additional info cannot be longer than 100 characters");
    }

    if (street != null && street.length() > 100) {
      throw new IllegalArgumentException("Street cannot be longer than 100 characters");
    }

    if (city != null && city.length() > 100) {
      throw new IllegalArgumentException("City cannot be longer than 100 characters");
    }

    if (state != null && state.length() > 100) {
      throw new IllegalArgumentException("State cannot be longer than 100 characters");
    }

    if (houseNumber != null && houseNumber.length() > 20) {
      throw new IllegalArgumentException("House number cannot be longer than 20 characters");
    }

    this.houseNumber = houseNumber;
    this.additionalInfo = additionalInfo;
    this.street = street;
    this.city = city;
    this.state = state;
    this.postalCode = postalCode;
    this.country = country;
  }

  public static Address create(String houseNumber, String additionalInfo, String street, String city, String state,
      String postalCode, String country) {
    return new Address(houseNumber, additionalInfo, street, city, state, postalCode, country);
  }

 
}
