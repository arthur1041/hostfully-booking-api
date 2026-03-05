package com.arthur.hostfully.domain.common;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AddressTest {

  private Address validAddress() {
    return Address.create("123", "Apt 10", "Main Street", "New York", "NY", "12345", "USA");
  }

  @Test
  void shouldCreateAddressSuccessfully() {

    Address address = validAddress();

    assertEquals("123", address.getHouseNumber());
    assertEquals("Apt 10", address.getAdditionalInfo());
    assertEquals("Main Street", address.getStreet());
    assertEquals("New York", address.getCity());
    assertEquals("NY", address.getState());
    assertEquals("12345", address.getPostalCode());
    assertEquals("USA", address.getCountry());
  }

  @Test
  void shouldThrowWhenPostalCodeNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Address.create("1", null, null, null, null, null, "USA"));
  }

  @Test
  void shouldThrowWhenCountryNull() {

    assertThrows(IllegalArgumentException.class,
        () -> Address.create("1", null, null, null, null, "12345", null));
  }

  @Test
  void shouldThrowWhenPostalCodeTooLong() {

    String longPostal = "1".repeat(21);

    assertThrows(IllegalArgumentException.class,
        () -> Address.create("1", null, null, null, null, longPostal, "USA"));
  }

  @Test
  void shouldThrowWhenCountryTooLong() {

    String longCountry = "A".repeat(101);

    assertThrows(IllegalArgumentException.class,
        () -> Address.create("1", null, null, null, null, "12345", longCountry));
  }

  @Test
  void shouldThrowWhenAdditionalInfoTooLong() {

    String longValue = "A".repeat(101);

    assertThrows(IllegalArgumentException.class,
        () -> Address.create("1", longValue, null, null, null, "12345", "USA"));
  }

  @Test
  void shouldThrowWhenStreetTooLong() {

    String longValue = "A".repeat(101);

    assertThrows(IllegalArgumentException.class,
        () -> Address.create("1", null, longValue, null, null, "12345", "USA"));
  }

  @Test
  void shouldThrowWhenCityTooLong() {

    String longValue = "A".repeat(101);

    assertThrows(IllegalArgumentException.class,
        () -> Address.create("1", null, null, longValue, null, "12345", "USA"));
  }

  @Test
  void shouldThrowWhenStateTooLong() {

    String longValue = "A".repeat(101);

    assertThrows(IllegalArgumentException.class,
        () -> Address.create("1", null, null, null, longValue, "12345", "USA"));
  }

  @Test
  void shouldThrowWhenHouseNumberTooLong() {

    String longValue = "1".repeat(21);

    assertThrows(IllegalArgumentException.class,
        () -> Address.create(longValue, null, null, null, null, "12345", "USA"));
  }

  @Test
  void shouldRespectEqualsAndHashCode() {

    Address a1 = validAddress();
    Address a2 = validAddress();

    assertEquals(a1, a2);
    assertEquals(a1.hashCode(), a2.hashCode());
  }
}
