package com.arthur.hostfully.application.usecases.block;

import com.arthur.hostfully.application.dto.block.DeleteBlockInputDTO;
import com.arthur.hostfully.application.dto.block.DeleteBlockOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.domain.block.BlockGateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class DeleteBlockUseCase {

  private final BlockGateway blockGateway;

  public DeleteBlockOutputDTO execute(DeleteBlockInputDTO input) {

    log.info("Starting delete block operation. blockId={}, userId={}",
        input.getBlockId(),
        input.getUserId());

    if (!"OWNER".equalsIgnoreCase(input.getUserType())) {
      throw new UnauthorizedActionException("Only owners can delete blocks");
    }

    Block block = blockGateway.findById(input.getBlockId())
        .orElseThrow(() -> new EntityNotFoundException("Block not found"));

    if (!block.getProperty().getOwner().getId().equals(input.getUserId())) {
      throw new UnauthorizedActionException("Owner does not own this property");
    }

    blockGateway.deleteById(block.getId());

    log.info("Finished delete block operation. blockId={}",
        block.getId());

    return DeleteBlockOutputDTO.builder()
        .blockId(block.getId())
        .build();
  }
}
