package com.arthur.hostfully.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.infrastructure.persistence.entity.BlockEntity;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BlockMapper {

  private final PropertyMapper propertyMapper;
  private final DateRangeMapper dateRangeMapper;

  public BlockEntity toEntity(Block block) {

    if (block == null) {
      return null;
    }

    return BlockEntity.builder()
        .id(block.getId())
        .property(propertyMapper.toEntity(block.getProperty()))
        .dateRange(dateRangeMapper.toEmbeddable(block.getDateRange()))
        .reason(block.getReason())
        .status(block.getStatus())
        .build();
  }

  public Block toDomain(BlockEntity entity) {

    if (entity == null) {
      return null;
    }

    return Block.restore(
        entity.getId(),
        propertyMapper.toDomain(entity.getProperty()),
        dateRangeMapper.toDomain(entity.getDateRange()),
        entity.getReason(),
        entity.getStatus());
  }
}