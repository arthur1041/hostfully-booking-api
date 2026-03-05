package com.arthur.hostfully.domain.guest;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.Address;

class GuestTest {

  private Address address() {
    return Address.create("123", null, "Main St", "NY", "NY", "12345", "USA");
  }

  private Guest validGuest() {
    return Guest.create("John", "Doe", GuestGender.MALE, "123456", "john@doe.com", address());
  }

  @Test
  void shouldCreateGuestSuccessfully() {

    Guest guest = validGuest();

    assertEquals("John", guest.getFirstName());
    assertEquals("Doe", guest.getLastName());
    assertEquals("john@doe.com", guest.getEmail());
  }

  @Test
  void shouldRestoreGuestSuccessfully() {

    Guest guest =
        Guest.restore(1L, "John", "Doe", GuestGender.MALE, "123456", "john@doe.com", address());

    assertEquals(1L, guest.getId());
  }

  @Test
  void shouldThrowWhenFirstNameNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create(null, "Doe", GuestGender.MALE, null, "john@doe.com", address()));
  }

  @Test
  void shouldThrowWhenFirstNameEmpty() {

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create(" ", "Doe", GuestGender.MALE, null, "john@doe.com", address()));
  }

  @Test
  void shouldThrowWhenFirstNameTooLong() {

    String longName = "A".repeat(51);

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create(longName, "Doe", GuestGender.MALE, null, "john@doe.com", address()));
  }

  @Test
  void shouldThrowWhenLastNameNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create("John", null, GuestGender.MALE, null, "john@doe.com", address()));
  }

  @Test
  void shouldThrowWhenLastNameEmpty() {

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create("John", " ", GuestGender.MALE, null, "john@doe.com", address()));
  }

  @Test
  void shouldThrowWhenLastNameTooLong() {

    String longName = "A".repeat(51);

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create("John", longName, GuestGender.MALE, null, "john@doe.com", address()));
  }

  @Test
  void shouldThrowWhenEmailNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create("John", "Doe", GuestGender.MALE, null, null, address()));
  }

  @Test
  void shouldThrowWhenEmailEmpty() {

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create("John", "Doe", GuestGender.MALE, null, " ", address()));
  }

  @Test
  void shouldThrowWhenEmailInvalid() {

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create("John", "Doe", GuestGender.MALE, null, "invalidEmail", address()));
  }

  @Test
  void shouldThrowWhenEmailTooLong() {

    String longEmail = "a".repeat(95) + "@a.com";

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create("John", "Doe", GuestGender.MALE, null, longEmail, address()));
  }

  @Test
  void shouldThrowWhenPhoneTooLong() {

    String longPhone = "1".repeat(21);

    assertThrows(IllegalArgumentException.class,
        () -> Guest.create("John", "Doe", GuestGender.MALE, longPhone, "john@doe.com", address()));
  }

  @Test
  void shouldRespectEqualsAndHashCode() {

    Guest g1 = Guest.restore(1L, "John", "Doe", GuestGender.MALE, "123", "john@doe.com", address());

    Guest g2 = Guest.restore(1L, "John", "Doe", GuestGender.MALE, "123", "john@doe.com", address());

    assertEquals(g1, g2);
    assertEquals(g1.hashCode(), g2.hashCode());
  }
}
