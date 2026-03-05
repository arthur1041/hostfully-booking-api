package com.arthur.hostfully.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.infrastructure.persistence.entity.OwnerEntity;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OwnerMapper {

  private final AddressMapper addressMapper;

  public OwnerEntity toEntity(Owner owner) {

    if (owner == null) {
      return null;
    }

    return OwnerEntity.builder()
        .id(owner.getId())
        .firstName(owner.getFirstName())
        .lastName(owner.getLastName())
        .email(owner.getEmail())
        .phone(owner.getPhone())
        .address(addressMapper.toEmbeddable(owner.getAddress()))
        .build();
  }

  public Owner toDomain(OwnerEntity entity) {

    if (entity == null) {
      return null;
    }

    return Owner.restore(
        entity.getId(),
        entity.getFirstName(),
        entity.getLastName(),
        entity.getEmail(),
        entity.getPhone(),
        addressMapper.toDomain(entity.getAddress()));
  }
}