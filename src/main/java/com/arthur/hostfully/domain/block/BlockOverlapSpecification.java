package com.arthur.hostfully.domain.block;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BlockOverlapSpecification {

  private final BlockGateway blockRepository;

  public boolean overlaps(Block block) {
    if (block == null) {
      throw new IllegalArgumentException("Block cannot be null");
    }

    if (block.getProperty() == null || block.getProperty().getId() == null) {
      throw new IllegalArgumentException("Block must be associated with a property");
    }

    return blockRepository.existsOverlappingBlock(
        block.getProperty().getId(), block.getDateRange());
  }
}
