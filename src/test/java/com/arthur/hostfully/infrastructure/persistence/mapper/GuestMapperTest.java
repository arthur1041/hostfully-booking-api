package com.arthur.hostfully.infrastructure.persistence.mapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.Address;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.guest.GuestGender;
import com.arthur.hostfully.infrastructure.persistence.entity.AddressEmbeddable;
import com.arthur.hostfully.infrastructure.persistence.entity.GuestEntity;

class GuestMapperTest {

  private AddressMapper addressMapper;
  private GuestMapper mapper;

  @BeforeEach
  void setup() {
    addressMapper = mock(AddressMapper.class);
    mapper = new GuestMapper(addressMapper);
  }

  @Test
  void shouldReturnNullWhenGuestNull() {

    GuestEntity result = mapper.toEntity(null);

    assertNull(result);
  }

  @Test
  void shouldMapGuestToEntity() {

    Guest guest = mock(Guest.class);
    Address address = mock(Address.class);
    AddressEmbeddable addressEmbeddable = mock(AddressEmbeddable.class);

    when(guest.getId()).thenReturn(1L);
    when(guest.getFirstName()).thenReturn("John");
    when(guest.getLastName()).thenReturn("Doe");
    when(guest.getGender()).thenReturn(GuestGender.MALE);
    when(guest.getPhone()).thenReturn("999999");
    when(guest.getEmail()).thenReturn("john@email.com");
    when(guest.getAddress()).thenReturn(address);

    when(addressMapper.toEmbeddable(address)).thenReturn(addressEmbeddable);

    GuestEntity result = mapper.toEntity(guest);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals("John", result.getFirstName());
    assertEquals("Doe", result.getLastName());
    assertEquals(GuestGender.MALE, result.getGender());
    assertEquals("999999", result.getPhone());
    assertEquals("john@email.com", result.getEmail());

    verify(addressMapper).toEmbeddable(address);
  }

  @Test
  void shouldReturnNullWhenEntityNull() {

    Guest result = mapper.toDomain(null);

    assertNull(result);
  }

  @Test
  void shouldMapEntityToDomain() {

    GuestEntity entity = mock(GuestEntity.class);
    AddressEmbeddable addressEmbeddable = mock(AddressEmbeddable.class);
    Address address = mock(Address.class);

    when(entity.getId()).thenReturn(1L);
    when(entity.getFirstName()).thenReturn("Jane");
    when(entity.getLastName()).thenReturn("Doe");
    when(entity.getGender()).thenReturn(GuestGender.FEMALE);
    when(entity.getPhone()).thenReturn("888888");
    when(entity.getEmail()).thenReturn("jane@email.com");
    when(entity.getAddress()).thenReturn(addressEmbeddable);

    when(addressMapper.toDomain(addressEmbeddable)).thenReturn(address);

    Guest result = mapper.toDomain(entity);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals("Jane", result.getFirstName());
    assertEquals("Doe", result.getLastName());
    assertEquals(GuestGender.FEMALE, result.getGender());
    assertEquals("888888", result.getPhone());
    assertEquals("jane@email.com", result.getEmail());

    verify(addressMapper).toDomain(addressEmbeddable);
  }
}
