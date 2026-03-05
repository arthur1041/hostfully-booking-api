package com.arthur.hostfully.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.infrastructure.persistence.entity.GuestEntity;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GuestMapper {

  private final AddressMapper addressMapper;

  public GuestEntity toEntity(Guest guest) {

    if (guest == null) {
      return null;
    }

    return GuestEntity.builder()
        .id(guest.getId())
        .firstName(guest.getFirstName())
        .lastName(guest.getLastName())
        .gender(guest.getGender())
        .phone(guest.getPhone())
        .email(guest.getEmail())
        .address(addressMapper.toEmbeddable(guest.getAddress()))
        .build();
  }

  public Guest toDomain(GuestEntity entity) {

    if (entity == null) {
      return null;
    }

    return Guest.restore(
        entity.getId(),
        entity.getFirstName(),
        entity.getLastName(),
        entity.getGender(),
        entity.getPhone(),
        entity.getEmail(),
        addressMapper.toDomain(entity.getAddress()));
  }
}