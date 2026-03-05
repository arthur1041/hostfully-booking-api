package com.arthur.hostfully.infrastructure.persistence.mapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.domain.block.BlockStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.infrastructure.persistence.entity.BlockEntity;
import com.arthur.hostfully.infrastructure.persistence.entity.DateRangeEmbeddable;
import com.arthur.hostfully.infrastructure.persistence.entity.PropertyEntity;

class BlockMapperTest {

  private PropertyMapper propertyMapper;
  private DateRangeMapper dateRangeMapper;

  private BlockMapper mapper;

  @BeforeEach
  void setup() {

    propertyMapper = mock(PropertyMapper.class);
    dateRangeMapper = mock(DateRangeMapper.class);

    mapper = new BlockMapper(propertyMapper, dateRangeMapper);
  }

  @Test
  void shouldReturnNullWhenBlockNull() {

    BlockEntity result = mapper.toEntity(null);

    assertNull(result);
  }

  @Test
  void shouldMapBlockToEntity() {

    Block block = mock(Block.class);

    Property property = mock(Property.class);
    DateRange dateRange = mock(DateRange.class);

    PropertyEntity propertyEntity = mock(PropertyEntity.class);
    DateRangeEmbeddable rangeEmbeddable = mock(DateRangeEmbeddable.class);

    when(block.getId()).thenReturn(1L);
    when(block.getProperty()).thenReturn(property);
    when(block.getDateRange()).thenReturn(dateRange);
    when(block.getReason()).thenReturn("Maintenance");
    when(block.getStatus()).thenReturn(BlockStatus.ACTIVE);

    when(propertyMapper.toEntity(property)).thenReturn(propertyEntity);
    when(dateRangeMapper.toEmbeddable(dateRange)).thenReturn(rangeEmbeddable);

    BlockEntity result = mapper.toEntity(block);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals("Maintenance", result.getReason());
    assertEquals(BlockStatus.ACTIVE, result.getStatus());

    verify(propertyMapper).toEntity(property);
    verify(dateRangeMapper).toEmbeddable(dateRange);
  }

  @Test
  void shouldReturnNullWhenEntityNull() {

    Block result = mapper.toDomain(null);

    assertNull(result);
  }

  @Test
  void shouldMapEntityToDomain() {

    BlockEntity entity = mock(BlockEntity.class);

    PropertyEntity propertyEntity = mock(PropertyEntity.class);
    DateRangeEmbeddable rangeEmbeddable = mock(DateRangeEmbeddable.class);

    Property property = mock(Property.class);
    DateRange dateRange = mock(DateRange.class);

    when(entity.getId()).thenReturn(1L);
    when(entity.getProperty()).thenReturn(propertyEntity);
    when(entity.getDateRange()).thenReturn(rangeEmbeddable);
    when(entity.getReason()).thenReturn("Vacation");
    when(entity.getStatus()).thenReturn(BlockStatus.ACTIVE);

    when(propertyMapper.toDomain(propertyEntity)).thenReturn(property);
    when(dateRangeMapper.toDomain(rangeEmbeddable)).thenReturn(dateRange);

    Block result = mapper.toDomain(entity);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals("Vacation", result.getReason());
    assertEquals(BlockStatus.ACTIVE, result.getStatus());

    verify(propertyMapper).toDomain(propertyEntity);
    verify(dateRangeMapper).toDomain(rangeEmbeddable);
  }
}
