package com.arthur.hostfully.domain.block;

import java.util.List;
import java.util.Optional;

import com.arthur.hostfully.domain.common.DateRange;

public interface BlockGateway {
  Block save(Block block);

  boolean existsOverlappingBlock(Long propertyId, DateRange dateRange);

  List<Block> findBlocksByProperty(Long propertyId);

  Optional<Block> findById(Long id);

  void deleteById(Long id);

  boolean existsOverlappingBlockExcludingId(
      Long propertyId,
      Long blockId,
      DateRange dateRange);

}
