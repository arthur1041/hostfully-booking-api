package com.arthur.hostfully.infrastructure.persistence.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.domain.property.PropertyGateway;
import com.arthur.hostfully.infrastructure.persistence.mapper.PropertyMapper;
import com.arthur.hostfully.infrastructure.persistence.repository.PropertyJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PropertyRepositoryAdapter implements PropertyGateway {

  private final PropertyJpaRepository propertyJpaRepository;
  private final PropertyMapper propertyMapper;

  @Override
  public Optional<Property> findById(Long id) {

    if (id == null) {
      throw new IllegalArgumentException("Property id cannot be null");
    }

    return propertyJpaRepository
        .findById(id)
        .map(propertyMapper::toDomain);
  }
}