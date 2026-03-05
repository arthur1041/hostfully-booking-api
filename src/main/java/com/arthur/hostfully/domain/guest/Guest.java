package com.arthur.hostfully.domain.guest;

import com.arthur.hostfully.domain.common.Address;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Guest {

  @EqualsAndHashCode.Include
  private final Long id;

  private final String firstName;

  private final String lastName;

  private final GuestGender gender;

  private final String phone;

  private final String email;

  private final Address address;

  private Guest(Long id, String firstName, String lastName, GuestGender gender, String phone, String email,
      Address address) {
    if (firstName == null || firstName.trim().isEmpty()) {
      throw new IllegalArgumentException("First name cannot be null or empty");
    }

    if (firstName.length() > 50) {
      throw new IllegalArgumentException("First name cannot be longer than 50 characters");
    }

    if (lastName == null || lastName.trim().isEmpty()) {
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
    this.gender = gender;
    this.phone = phone;
    this.email = email;
    this.address = address;
  }

  public static Guest create(String firstName, String lastName, GuestGender gender, String phone, String email,
      Address address) {
    return new Guest(null, firstName, lastName, gender, phone, email, address);
  }

  public static Guest restore(Long id, String firstName, String lastName, GuestGender gender, String phone,
      String email, Address address) {
    return new Guest(id, firstName, lastName, gender, phone, email, address);
  }

}
