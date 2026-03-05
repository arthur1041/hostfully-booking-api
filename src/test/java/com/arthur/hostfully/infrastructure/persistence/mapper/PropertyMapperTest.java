package com.arthur.hostfully.infrastructure.persistence.mapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.Address;
import com.arthur.hostfully.domain.common.Area;
import com.arthur.hostfully.domain.common.AreaUnits;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.domain.property.PropertyType;
import com.arthur.hostfully.infrastructure.persistence.entity.AddressEmbeddable;
import com.arthur.hostfully.infrastructure.persistence.entity.AreaEmbeddable;
import com.arthur.hostfully.infrastructure.persistence.entity.OwnerEntity;
import com.arthur.hostfully.infrastructure.persistence.entity.PropertyEntity;

class PropertyMapperTest {

  private AreaMapper areaMapper;
  private AddressMapper addressMapper;
  private OwnerMapper ownerMapper;

  private PropertyMapper mapper;

  @BeforeEach
  void setup() {

    areaMapper = mock(AreaMapper.class);
    addressMapper = mock(AddressMapper.class);
    ownerMapper = mock(OwnerMapper.class);

    mapper = new PropertyMapper(areaMapper, addressMapper, ownerMapper);
  }

  @Test
  void shouldReturnNullWhenPropertyNull() {

    PropertyEntity result = mapper.toEntity(null);

    assertNull(result);
  }

  @Test
  void shouldMapPropertyToEntity() {

    Property property = mock(Property.class);

    Area area = Area.create(10, 20, AreaUnits.SQUARE_METERS);
    Address address = mock(Address.class);
    Owner owner = mock(Owner.class);

    AreaEmbeddable areaEmbeddable = mock(AreaEmbeddable.class);
    AddressEmbeddable addressEmbeddable = mock(AddressEmbeddable.class);
    OwnerEntity ownerEntity = mock(OwnerEntity.class);

    when(property.getId()).thenReturn(1L);
    when(property.getArea()).thenReturn(area);
    when(property.getPropertyType()).thenReturn(PropertyType.APARTMENT);
    when(property.getDescription()).thenReturn("Nice property");
    when(property.getAddress()).thenReturn(address);
    when(property.getOwner()).thenReturn(owner);

    when(areaMapper.toEmbeddable(area)).thenReturn(areaEmbeddable);
    when(addressMapper.toEmbeddable(address)).thenReturn(addressEmbeddable);
    when(ownerMapper.toEntity(owner)).thenReturn(ownerEntity);

    PropertyEntity result = mapper.toEntity(property);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals(PropertyType.APARTMENT, result.getPropertyType());
    assertEquals("Nice property", result.getDescription());

    verify(areaMapper).toEmbeddable(area);
    verify(addressMapper).toEmbeddable(address);
    verify(ownerMapper).toEntity(owner);
  }

  @Test
  void shouldReturnNullWhenEntityNull() {

    Property result = mapper.toDomain(null);

    assertNull(result);
  }

  @Test
  void shouldMapEntityToDomain() {

    PropertyEntity entity = mock(PropertyEntity.class);

    AreaEmbeddable areaEmbeddable = mock(AreaEmbeddable.class);
    AddressEmbeddable addressEmbeddable = mock(AddressEmbeddable.class);
    OwnerEntity ownerEntity = mock(OwnerEntity.class);

    Area area = Area.create(10, 20, AreaUnits.SQUARE_METERS);
    Address address = mock(Address.class);
    Owner owner = mock(Owner.class);

    when(entity.getId()).thenReturn(1L);
    when(entity.getArea()).thenReturn(areaEmbeddable);
    when(entity.getPropertyType()).thenReturn(PropertyType.HOUSE);
    when(entity.getDescription()).thenReturn("House description");
    when(entity.getAddress()).thenReturn(addressEmbeddable);
    when(entity.getOwner()).thenReturn(ownerEntity);

    when(areaMapper.toDomain(areaEmbeddable)).thenReturn(area);
    when(addressMapper.toDomain(addressEmbeddable)).thenReturn(address);
    when(ownerMapper.toDomain(ownerEntity)).thenReturn(owner);

    Property result = mapper.toDomain(entity);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals(PropertyType.HOUSE, result.getPropertyType());
    assertEquals("House description", result.getDescription());

    verify(areaMapper).toDomain(areaEmbeddable);
    verify(addressMapper).toDomain(addressEmbeddable);
    verify(ownerMapper).toDomain(ownerEntity);
  }
}
