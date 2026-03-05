package com.arthur.hostfully.domain.owner;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.Address;

class OwnerTest {

  private Address address() {
    return Address.create("123", null, "Main St", "New York", "NY", "12345", "USA");
  }

  private Owner validOwner() {
    return Owner.create("John", "Doe", "john@doe.com", "123456", address());
  }

  @Test
  void shouldCreateOwnerSuccessfully() {

    Owner owner = validOwner();

    assertEquals("John", owner.getFirstName());
    assertEquals("Doe", owner.getLastName());
    assertEquals("john@doe.com", owner.getEmail());
  }

  @Test
  void shouldRestoreOwnerSuccessfully() {

    Owner owner = Owner.restore(1L, "John", "Doe", "john@doe.com", "123456", address());

    assertEquals(1L, owner.getId());
  }

  @Test
  void shouldThrowWhenFirstNameNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create(null, "Doe", "john@doe.com", null, address()));
  }

  @Test
  void shouldThrowWhenFirstNameBlank() {

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create(" ", "Doe", "john@doe.com", null, address()));
  }

  @Test
  void shouldThrowWhenFirstNameTooLong() {

    String longName = "A".repeat(51);

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create(longName, "Doe", "john@doe.com", null, address()));
  }

  @Test
  void shouldThrowWhenLastNameNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create("John", null, "john@doe.com", null, address()));
  }

  @Test
  void shouldThrowWhenLastNameBlank() {

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create("John", " ", "john@doe.com", null, address()));
  }

  @Test
  void shouldThrowWhenLastNameTooLong() {

    String longName = "A".repeat(51);

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create("John", longName, "john@doe.com", null, address()));
  }

  @Test
  void shouldThrowWhenEmailNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create("John", "Doe", null, null, address()));
  }

  @Test
  void shouldThrowWhenEmailBlank() {

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create("John", "Doe", " ", null, address()));
  }

  @Test
  void shouldThrowWhenEmailInvalid() {

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create("John", "Doe", "invalidEmail", null, address()));
  }

  @Test
  void shouldThrowWhenEmailTooLong() {

    String longEmail = "a".repeat(95) + "@a.com";

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create("John", "Doe", longEmail, null, address()));
  }

  @Test
  void shouldThrowWhenPhoneTooLong() {

    String longPhone = "1".repeat(21);

    assertThrows(IllegalArgumentException.class,
        () -> Owner.create("John", "Doe", "john@doe.com", longPhone, address()));
  }

  @Test
  void shouldRespectEqualsAndHashCode() {

    Owner o1 = Owner.restore(1L, "John", "Doe", "john@doe.com", "123", address());

    Owner o2 = Owner.restore(1L, "John", "Doe", "john@doe.com", "123", address());

    assertEquals(o1, o2);
    assertEquals(o1.hashCode(), o2.hashCode());
  }
}
