package com.arthur.hostfully.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.infrastructure.persistence.entity.PropertyEntity;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PropertyMapper {

  private final AreaMapper areaMapper;
  private final AddressMapper addressMapper;
  private final OwnerMapper ownerMapper;

  public PropertyEntity toEntity(Property property) {

    if (property == null) {
      return null;
    }

    return PropertyEntity.builder()
        .id(property.getId())
        .area(areaMapper.toEmbeddable(property.getArea()))
        .propertyType(property.getPropertyType())
        .description(property.getDescription())
        .address(addressMapper.toEmbeddable(property.getAddress()))
        .owner(ownerMapper.toEntity(property.getOwner()))
        .build();
  }

  public Property toDomain(PropertyEntity entity) {

    if (entity == null) {
      return null;
    }

    return Property.restore(
        entity.getId(),
        areaMapper.toDomain(entity.getArea()),
        entity.getPropertyType(),
        entity.getDescription(),
        addressMapper.toDomain(entity.getAddress()),
        ownerMapper.toDomain(entity.getOwner()));
  }
}