package com.arthur.hostfully.infrastructure.persistence.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.guest.GuestGateway;
import com.arthur.hostfully.infrastructure.persistence.mapper.GuestMapper;
import com.arthur.hostfully.infrastructure.persistence.repository.GuestJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GuestRepositoryAdapter implements GuestGateway {

  private final GuestJpaRepository guestJpaRepository;
  private final GuestMapper guestMapper;

  @Override
  public Optional<Guest> findById(Long id) {

    if (id == null) {
      throw new IllegalArgumentException("Guest id cannot be null");
    }

    return guestJpaRepository
        .findById(id)
        .map(guestMapper::toDomain);
  }
}