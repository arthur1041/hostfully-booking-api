package com.arthur.hostfully.infrastructure.persistence.mapper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.common.Area;
import com.arthur.hostfully.domain.common.AreaUnits;
import com.arthur.hostfully.infrastructure.persistence.entity.AreaEmbeddable;

class AreaMapperTest {

  private AreaMapper mapper;

  @BeforeEach
  void setup() {
    mapper = new AreaMapper();
  }

  @Test
  void shouldReturnNullWhenAreaNull() {

    AreaEmbeddable result = mapper.toEmbeddable(null);

    assertNull(result);
  }

  @Test
  void shouldMapAreaToEmbeddable() {

    Area area = Area.create(10, 20, AreaUnits.SQUARE_METERS);

    AreaEmbeddable result = mapper.toEmbeddable(area);

    assertNotNull(result);
    assertEquals(10, result.getWidth());
    assertEquals(20, result.getLength());
    assertEquals(AreaUnits.SQUARE_METERS, result.getUnit());
  }

  @Test
  void shouldReturnNullWhenEmbeddableNull() {

    Area result = mapper.toDomain(null);

    assertNull(result);
  }

  @Test
  void shouldMapEmbeddableToDomain() {

    AreaEmbeddable embeddable = new AreaEmbeddable(15, 30, AreaUnits.SQUARE_METERS);

    Area result = mapper.toDomain(embeddable);

    assertNotNull(result);
    assertEquals(15, result.getWidth());
    assertEquals(30, result.getLength());
    assertEquals(AreaUnits.SQUARE_METERS, result.getUnit());
  }
}
