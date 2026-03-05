package com.arthur.hostfully.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.common.Area;
import com.arthur.hostfully.infrastructure.persistence.entity.AreaEmbeddable;

@Component
public class AreaMapper {

  public AreaEmbeddable toEmbeddable(Area area) {

    if (area == null) {
      return null;
    }

    return new AreaEmbeddable(
        area.getWidth(),
        area.getLength(),
        area.getUnit());
  }

  public Area toDomain(AreaEmbeddable embeddable) {

    if (embeddable == null) {
      return null;
    }

    return Area.create(
        embeddable.getWidth(),
        embeddable.getLength(),
        embeddable.getUnit());
  }
}