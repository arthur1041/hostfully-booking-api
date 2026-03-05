package com.arthur.hostfully.application.usecases.block;

import java.time.LocalDate;

import com.arthur.hostfully.application.dto.block.UpdateBlockInputDTO;
import com.arthur.hostfully.application.dto.block.UpdateBlockOutputDTO;
import com.arthur.hostfully.application.exception.BusinessRuleViolationException;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.block.BlockStatus;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.common.DateRange;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class UpdateBlockUseCase {

  private final BlockGateway blockGateway;
  private final BookingGateway bookingGateway;

  public UpdateBlockOutputDTO execute(UpdateBlockInputDTO input) {

    log.info("Starting update block operation. blockId={}, userId={}, startDate={}, endDate={}, status={}",
        input.getBlockId(),
        input.getUserId(),
        input.getStartDate(),
        input.getEndDate(),
        input.getStatus());

    if (!"OWNER".equalsIgnoreCase(input.getUserType())) {
      throw new UnauthorizedActionException("Only owners can update blocks");
    }

    Block block = blockGateway.findById(input.getBlockId())
        .orElseThrow(() -> new EntityNotFoundException("Block not found"));

    if (!block.getProperty().getOwner().getId().equals(input.getUserId())) {
      throw new UnauthorizedActionException("Owner does not own this property");
    }

    if (block.isExpired()) {
      throw new BusinessRuleViolationException("Expired blocks cannot be updated");
    }

    if (input.getStartDate() == null &&
        input.getEndDate() == null &&
        input.getReason() == null &&
        input.getStatus() == null) {

      throw new InvalidInputException("Nothing to update");
    }

    DateRange resultingRange = block.getDateRange();

    if (input.getStartDate() != null || input.getEndDate() != null) {

      LocalDate startDate = input.getStartDate() != null
          ? LocalDate.parse(input.getStartDate())
          : block.getDateRange().getStartDate();

      LocalDate endDate = input.getEndDate() != null
          ? LocalDate.parse(input.getEndDate())
          : block.getDateRange().getEndDate();

      try {
        resultingRange = DateRange.create(startDate, endDate);
      } catch (IllegalArgumentException e) {
        throw new BusinessRuleViolationException(e.getMessage());
      }

      if (resultingRange.getStartDate().isBefore(LocalDate.now())) {
        throw new BusinessRuleViolationException("Block cannot start in the past");
      }

      if (blockGateway.existsOverlappingBlockExcludingId(
          block.getProperty().getId(),
          block.getId(),
          resultingRange)) {

        throw new BusinessRuleViolationException("Block overlaps with another block");
      }

      if (bookingGateway.existsOverlappingBooking(
          block.getProperty().getId(),
          resultingRange)) {

        throw new BusinessRuleViolationException("Block overlaps with an existing booking");
      }

      block.updateDates(resultingRange);
    }

    if (input.getReason() != null) {
      block.updateReason(input.getReason());
    }

    if (input.getStatus() != null) {

      BlockStatus newStatus = BlockStatus.valueOf(input.getStatus());

      if (newStatus == BlockStatus.INACTIVE && block.isActive()) {
        block.deactivate();
      }

      if (newStatus == BlockStatus.ACTIVE && block.isInactive()) {

        if (blockGateway.existsOverlappingBlockExcludingId(
            block.getProperty().getId(),
            block.getId(),
            resultingRange)) {

          throw new BusinessRuleViolationException("Block overlaps with another block");
        }

        if (bookingGateway.existsOverlappingBooking(
            block.getProperty().getId(),
            resultingRange)) {

          throw new BusinessRuleViolationException("Block overlaps with an existing booking");
        }

        block.activate();
      }
    }

    Block saved = blockGateway.save(block);

    log.info("Finished update block operation. blockId={}, propertyId={}, status={}",
        saved.getId(),
        saved.getProperty().getId(),
        saved.getStatus());

    return UpdateBlockOutputDTO.builder()
        .blockId(saved.getId())
        .propertyId(saved.getProperty().getId())
        .startDate(saved.getDateRange().getStartDate().toString())
        .endDate(saved.getDateRange().getEndDate().toString())
        .reason(saved.getReason())
        .status(saved.getStatus().name())
        .build();
  }
}