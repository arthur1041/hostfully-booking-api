package com.arthur.hostfully.infrastructure.persistence.mapper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.Address;
import com.arthur.hostfully.infrastructure.persistence.entity.AddressEmbeddable;

class AddressMapperTest {

  private AddressMapper mapper;

  @BeforeEach
  void setup() {
    mapper = new AddressMapper();
  }

  @Test
  void shouldReturnNullWhenAddressNull() {

    AddressEmbeddable result = mapper.toEmbeddable(null);

    assertNull(result);
  }

  @Test
  void shouldMapAddressToEmbeddable() {

    Address address =
        Address.create("123", "Apt 4", "Main Street", "New York", "NY", "10001", "USA");

    AddressEmbeddable result = mapper.toEmbeddable(address);

    assertNotNull(result);
    assertEquals("123", result.getHouseNumber());
    assertEquals("Apt 4", result.getAdditionalInfo());
    assertEquals("Main Street", result.getStreet());
    assertEquals("New York", result.getCity());
    assertEquals("NY", result.getState());
    assertEquals("10001", result.getPostalCode());
    assertEquals("USA", result.getCountry());
  }

  @Test
  void shouldReturnNullWhenEmbeddableNull() {

    Address result = mapper.toDomain(null);

    assertNull(result);
  }

  @Test
  void shouldMapEmbeddableToDomain() {

    AddressEmbeddable embeddable =
        new AddressEmbeddable("45", "Suite 10", "Broadway", "New York", "NY", "10002", "USA");

    Address result = mapper.toDomain(embeddable);

    assertNotNull(result);
    assertEquals("45", result.getHouseNumber());
    assertEquals("Suite 10", result.getAdditionalInfo());
    assertEquals("Broadway", result.getStreet());
    assertEquals("New York", result.getCity());
    assertEquals("NY", result.getState());
    assertEquals("10002", result.getPostalCode());
    assertEquals("USA", result.getCountry());
  }
}
