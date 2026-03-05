package com.arthur.hostfully.application.usecases.block;

import java.time.LocalDate;

import com.arthur.hostfully.application.dto.block.CreateBlockInputDTO;
import com.arthur.hostfully.application.dto.block.CreateBlockOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.domain.block.BlockFactory;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.domain.property.PropertyGateway;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class CreateBlockUseCase {

  private final BlockGateway blockGateway;
  private final PropertyGateway propertyGateway;
  private final BlockFactory blockFactory;

  public CreateBlockOutputDTO execute(CreateBlockInputDTO input) {
    log.info("Starting create block operation. propertyId={}, ownerId={}, startDate={}, endDate={}",
        input.getPropertyId(),
        input.getOwnerId(),
        input.getStartDate(),
        input.getEndDate());

    if (input.getStartDate() == null || input.getStartDate().isBlank()) {
      throw new InvalidInputException("Start date cannot be null");
    }

    if (input.getEndDate() == null || input.getEndDate().isBlank()) {
      throw new InvalidInputException("End date cannot be null");
    }

    if (!"OWNER".equalsIgnoreCase(input.getUserType())) {
      throw new UnauthorizedActionException("Only owners can create blocks");
    }

    Property property = propertyGateway.findById(input.getPropertyId())
        .orElseThrow(() -> new EntityNotFoundException("Property not found"));

    if (!property.getOwner().getId().equals(input.getOwnerId())) {
      throw new UnauthorizedActionException("Owner does not own this property");
    }

    LocalDate startDate = LocalDate.parse(input.getStartDate());
    LocalDate endDate = LocalDate.parse(input.getEndDate());

    DateRange dateRange = DateRange.create(startDate, endDate);

    Block block = blockFactory.create(
        property,
        dateRange,
        input.getReason());

    Block saved = blockGateway.save(block);

    log.info("Finished create block operation. blockId={}, propertyId={}",
        saved.getId(),
        saved.getProperty().getId());

    return CreateBlockOutputDTO.builder()
        .blockId(saved.getId())
        .propertyId(saved.getProperty().getId())
        .startDate(saved.getDateRange().getStartDate().toString())
        .endDate(saved.getDateRange().getEndDate().toString())
        .status(saved.getStatus().name())
        .build();
  }
}