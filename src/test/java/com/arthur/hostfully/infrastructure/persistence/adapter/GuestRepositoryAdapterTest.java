package com.arthur.hostfully.infrastructure.persistence.adapter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.infrastructure.persistence.entity.GuestEntity;
import com.arthur.hostfully.infrastructure.persistence.mapper.GuestMapper;
import com.arthur.hostfully.infrastructure.persistence.repository.GuestJpaRepository;

class GuestRepositoryAdapterTest {

  private GuestJpaRepository guestJpaRepository;
  private GuestMapper guestMapper;

  private GuestRepositoryAdapter adapter;

  @BeforeEach
  void setup() {
    guestJpaRepository = mock(GuestJpaRepository.class);
    guestMapper = mock(GuestMapper.class);

    adapter = new GuestRepositoryAdapter(guestJpaRepository, guestMapper);
  }

  @Test
  void shouldThrowWhenIdNull() {

    assertThrows(IllegalArgumentException.class, () -> adapter.findById(null));
  }

  @Test
  void shouldReturnEmptyOptional() {

    when(guestJpaRepository.findById(1L)).thenReturn(Optional.empty());

    Optional<Guest> result = adapter.findById(1L);

    assertTrue(result.isEmpty());

    verify(guestJpaRepository).findById(1L);
  }

  @Test
  void shouldReturnMappedGuest() {

    GuestEntity entity = mock(GuestEntity.class);
    Guest domain = mock(Guest.class);

    when(guestJpaRepository.findById(1L)).thenReturn(Optional.of(entity));

    when(guestMapper.toDomain(entity)).thenReturn(domain);

    Optional<Guest> result = adapter.findById(1L);

    assertTrue(result.isPresent());

    verify(guestMapper).toDomain(entity);
  }
}
