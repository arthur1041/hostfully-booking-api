package com.arthur.hostfully.infrastructure.persistence.adapter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.infrastructure.persistence.entity.PropertyEntity;
import com.arthur.hostfully.infrastructure.persistence.mapper.PropertyMapper;
import com.arthur.hostfully.infrastructure.persistence.repository.PropertyJpaRepository;

class PropertyRepositoryAdapterTest {

  private PropertyJpaRepository propertyJpaRepository;
  private PropertyMapper propertyMapper;

  private PropertyRepositoryAdapter adapter;

  @BeforeEach
  void setup() {
    propertyJpaRepository = mock(PropertyJpaRepository.class);
    propertyMapper = mock(PropertyMapper.class);

    adapter = new PropertyRepositoryAdapter(propertyJpaRepository, propertyMapper);
  }

  @Test
  void shouldThrowWhenIdNull() {

    assertThrows(IllegalArgumentException.class, () -> adapter.findById(null));
  }

  @Test
  void shouldReturnEmptyOptional() {

    when(propertyJpaRepository.findById(1L)).thenReturn(Optional.empty());

    Optional<Property> result = adapter.findById(1L);

    assertTrue(result.isEmpty());

    verify(propertyJpaRepository).findById(1L);
  }

  @Test
  void shouldReturnMappedProperty() {

    PropertyEntity entity = mock(PropertyEntity.class);
    Property domain = mock(Property.class);

    when(propertyJpaRepository.findById(1L)).thenReturn(Optional.of(entity));

    when(propertyMapper.toDomain(entity)).thenReturn(domain);

    Optional<Property> result = adapter.findById(1L);

    assertTrue(result.isPresent());

    verify(propertyMapper).toDomain(entity);
  }
}
