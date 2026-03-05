package com.arthur.hostfully.infrastructure.persistence.entity;

import com.arthur.hostfully.domain.common.AreaUnits;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Embeddable
public class AreaEmbeddable {

  @Column(name = "width", nullable = false)
  private Integer width;

  @Column(name = "length", nullable = false)
  private Integer length;

  @Enumerated(EnumType.STRING)
  @Column(name = "unit", nullable = false)
  private AreaUnits unit;

}
