package com.arthur.hostfully.infrastructure.persistence.mapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.Address;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.infrastructure.persistence.entity.AddressEmbeddable;
import com.arthur.hostfully.infrastructure.persistence.entity.OwnerEntity;

class OwnerMapperTest {

  private AddressMapper addressMapper;
  private OwnerMapper mapper;

  @BeforeEach
  void setup() {
    addressMapper = mock(AddressMapper.class);
    mapper = new OwnerMapper(addressMapper);
  }

  @Test
  void shouldReturnNullWhenOwnerNull() {

    OwnerEntity result = mapper.toEntity(null);

    assertNull(result);
  }

  @Test
  void shouldMapOwnerToEntity() {

    Owner owner = mock(Owner.class);
    Address address = mock(Address.class);
    AddressEmbeddable addressEmbeddable = mock(AddressEmbeddable.class);

    when(owner.getId()).thenReturn(1L);
    when(owner.getFirstName()).thenReturn("John");
    when(owner.getLastName()).thenReturn("Doe");
    when(owner.getEmail()).thenReturn("john@email.com");
    when(owner.getPhone()).thenReturn("123456");
    when(owner.getAddress()).thenReturn(address);

    when(addressMapper.toEmbeddable(address)).thenReturn(addressEmbeddable);

    OwnerEntity result = mapper.toEntity(owner);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals("John", result.getFirstName());
    assertEquals("Doe", result.getLastName());
    assertEquals("john@email.com", result.getEmail());
    assertEquals("123456", result.getPhone());

    verify(addressMapper).toEmbeddable(address);
  }

  @Test
  void shouldReturnNullWhenEntityNull() {

    Owner result = mapper.toDomain(null);

    assertNull(result);
  }

  @Test
  void shouldMapEntityToDomain() {

    OwnerEntity entity = mock(OwnerEntity.class);
    AddressEmbeddable addressEmbeddable = mock(AddressEmbeddable.class);
    Address address = mock(Address.class);

    when(entity.getId()).thenReturn(1L);
    when(entity.getFirstName()).thenReturn("Jane");
    when(entity.getLastName()).thenReturn("Doe");
    when(entity.getEmail()).thenReturn("jane@email.com");
    when(entity.getPhone()).thenReturn("999999");
    when(entity.getAddress()).thenReturn(addressEmbeddable);

    when(addressMapper.toDomain(addressEmbeddable)).thenReturn(address);

    Owner result = mapper.toDomain(entity);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals("Jane", result.getFirstName());
    assertEquals("Doe", result.getLastName());
    assertEquals("jane@email.com", result.getEmail());
    assertEquals("999999", result.getPhone());

    verify(addressMapper).toDomain(addressEmbeddable);
  }
}
