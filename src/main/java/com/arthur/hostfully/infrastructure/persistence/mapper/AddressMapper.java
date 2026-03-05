package com.arthur.hostfully.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.common.Address;
import com.arthur.hostfully.infrastructure.persistence.entity.AddressEmbeddable;

@Component
public class AddressMapper {

  public AddressEmbeddable toEmbeddable(Address address) {

    if (address == null) {
      return null;
    }

    return new AddressEmbeddable(
        address.getHouseNumber(),
        address.getAdditionalInfo(),
        address.getStreet(),
        address.getCity(),
        address.getState(),
        address.getPostalCode(),
        address.getCountry());
  }

  public Address toDomain(AddressEmbeddable embeddable) {

    if (embeddable == null) {
      return null;
    }

    return Address.create(
        embeddable.getHouseNumber(),
        embeddable.getAdditionalInfo(),
        embeddable.getStreet(),
        embeddable.getCity(),
        embeddable.getState(),
        embeddable.getPostalCode(),
        embeddable.getCountry());
  }
}
