package com.arthur.hostfully.domain.owner;

import com.arthur.hostfully.domain.common.Address;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Owner {

  @EqualsAndHashCode.Include
  private final Long id;

  private final String firstName;
  private final String lastName;
  private final String email;
  private final String phone;
  private final Address address;

  private Owner(Long id, String firstName, String lastName,
      String email, String phone, Address address) {

    if (firstName == null || firstName.isBlank()) {
      throw new IllegalArgumentException("First name cannot be null or empty");
    }

    if (firstName.length() > 50) {
      throw new IllegalArgumentException("First name cannot be longer than 50 characters");
    }

    if (lastName == null || lastName.isBlank()) {
      throw new IllegalArgumentException("Last name cannot be null or empty");
    }

    if (lastName.length() > 50) {
      throw new IllegalArgumentException("Last name cannot be longer than 50 characters");
    }

    if (email == null || email.trim().isEmpty()) {
      throw new IllegalArgumentException("Email cannot be null or empty");
    }

    if (!email.contains("@")) {
      throw new IllegalArgumentException("Invalid email format");
    }

    if (email.length() > 100) {
      throw new IllegalArgumentException("Email cannot be longer than 100 characters");
    }

    if (phone != null && phone.length() > 20) {
      throw new IllegalArgumentException("Phone cannot be longer than 20 characters");
    }

    this.id = id;
    this.firstName = firstName;
    this.lastName = lastName;
    this.email = email;
    this.phone = phone;
    this.address = address;
  }

  public static Owner create(String firstName, String lastName,
      String email, String phone, Address address) {
    return new Owner(null, firstName, lastName, email, phone, address);
  }

  public static Owner restore(Long id, String firstName, String lastName,
      String email, String phone, Address address) {
    return new Owner(id, firstName, lastName, email, phone, address);
  }

}