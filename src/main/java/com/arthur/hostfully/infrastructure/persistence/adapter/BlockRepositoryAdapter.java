package com.arthur.hostfully.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.block.BlockStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.infrastructure.persistence.mapper.BlockMapper;
import com.arthur.hostfully.infrastructure.persistence.repository.BlockJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BlockRepositoryAdapter implements BlockGateway {

  private final BlockJpaRepository blockJpaRepository;
  private final BlockMapper blockMapper;

  @Override
  public boolean existsOverlappingBlock(Long propertyId, DateRange dateRange) {

    if (propertyId == null) {
      throw new IllegalArgumentException("Property id cannot be null");
    }

    if (dateRange == null) {
      throw new IllegalArgumentException("DateRange cannot be null");
    }

    return blockJpaRepository
        .existsByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
            propertyId,
            BlockStatus.ACTIVE,
            dateRange.getEndDate(),
            dateRange.getStartDate());
  }

  @Override
  public List<Block> findBlocksByProperty(Long propertyId) {

    if (propertyId == null) {
      throw new IllegalArgumentException("Property id cannot be null");
    }

    return blockJpaRepository
        .findByPropertyId(propertyId)
        .stream()
        .map(blockMapper::toDomain)
        .toList();
  }

  @Override
  public Block save(Block block) {

    if (block == null) {
      throw new IllegalArgumentException("Block cannot be null");
    }

    var entity = blockMapper.toEntity(block);

    var saved = blockJpaRepository.save(entity);

    return blockMapper.toDomain(saved);
  }

  @Override
  public Optional<Block> findById(Long id) {

    if (id == null) {
      throw new IllegalArgumentException("Id cannot be null");
    }

    return blockJpaRepository
        .findById(id)
        .map(blockMapper::toDomain);
  }

  @Override
  public void deleteById(Long id) {

    if (id == null) {
      throw new IllegalArgumentException("Id cannot be null");
    }

    blockJpaRepository.deleteById(id);
  }

  @Override
  public boolean existsOverlappingBlockExcludingId(
      Long propertyId,
      Long blockId,
      DateRange dateRange) {

    if (propertyId == null) {
      throw new IllegalArgumentException("PropertyId cannot be null");
    }

    if (blockId == null) {
      throw new IllegalArgumentException("BlockId cannot be null");
    }

    if (dateRange == null) {
      throw new IllegalArgumentException("DateRange cannot be null");
    }

    return blockJpaRepository
        .existsOverlappingBlockExcludingId(
            propertyId,
            BlockStatus.ACTIVE,
            blockId,
            dateRange.getEndDate(),
            dateRange.getStartDate());
  }
}