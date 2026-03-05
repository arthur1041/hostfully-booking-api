package com.arthur.hostfully.application.usecases.block;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.block.UpdateBlockInputDTO;
import com.arthur.hostfully.application.exception.BusinessRuleViolationException;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.block.BlockStatus;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;

class UpdateBlockUseCaseTest {

  @Mock
  private BlockGateway blockGateway;

  @Mock
  private BookingGateway bookingGateway;

  private UpdateBlockUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase = new UpdateBlockUseCase(blockGateway, bookingGateway);
  }

  private UpdateBlockInputDTO validInput() {

    LocalDate start = LocalDate.now();
    LocalDate end = start.plusDays(9);

    return UpdateBlockInputDTO.builder().blockId(1L).userId(10L).userType("OWNER")
        .startDate(start.toString()).endDate(end.toString()).reason("Maintenance").build();
  }

  private Block mockBlock() {
    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(10L);

    Property property = mock(Property.class);
    when(property.getOwner()).thenReturn(owner);
    when(property.getId()).thenReturn(100L);

    LocalDate start = LocalDate.now();
    LocalDate end = LocalDate.now().plusDays(9);

    DateRange range = DateRange.create(start, end);

    Block block = mock(Block.class);
    when(block.getId()).thenReturn(1L);
    when(block.getProperty()).thenReturn(property);
    when(block.getDateRange()).thenReturn(range);
    when(block.isExpired()).thenReturn(false);
    when(block.isActive()).thenReturn(true);
    when(block.isInactive()).thenReturn(false);

    return block;
  }

  @Test
  void shouldThrowWhenUserIsNotOwner() {

    UpdateBlockInputDTO input = validInput();
    input.setUserType("GUEST");

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBlockNotFound() {

    UpdateBlockInputDTO input = validInput();

    when(blockGateway.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenOwnerDoesNotOwnProperty() {

    UpdateBlockInputDTO input = validInput();

    Block block = mockBlock();
    Owner otherOwner = mock(Owner.class);
    when(otherOwner.getId()).thenReturn(999L);
    when(block.getProperty().getOwner()).thenReturn(otherOwner);

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBlockIsExpired() {

    UpdateBlockInputDTO input = validInput();

    Block block = mockBlock();
    when(block.isExpired()).thenReturn(true);

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenNothingToUpdate() {

    UpdateBlockInputDTO input =
        UpdateBlockInputDTO.builder().blockId(1L).userId(10L).userType("OWNER").build();

    Block block = mockBlock();

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    assertThrows(InvalidInputException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenDateInPast() {

    UpdateBlockInputDTO input = validInput();
    input.setStartDate(LocalDate.now().minusDays(1).toString());

    Block block = mockBlock();

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBlockOverlapExists() {

    UpdateBlockInputDTO input = validInput();

    Block block = mockBlock();

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    when(blockGateway.existsOverlappingBlockExcludingId(any(), any(), any())).thenReturn(true);

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenBookingOverlapExists() {

    UpdateBlockInputDTO input = validInput();

    Block block = mockBlock();

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    when(blockGateway.existsOverlappingBlockExcludingId(any(), any(), any())).thenReturn(false);

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(true);

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldDeactivateBlockSuccessfully() {

    UpdateBlockInputDTO input = validInput();
    input.setStatus("INACTIVE");

    Block block = mockBlock();

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    when(blockGateway.save(block)).thenReturn(block);

    when(block.getStatus()).thenReturn(BlockStatus.INACTIVE);

    useCase.execute(input);

    verify(block).deactivate();
    verify(blockGateway).save(block);
  }

  @Test
  void shouldActivateBlockSuccessfully() {

    UpdateBlockInputDTO input = validInput();
    input.setStatus("ACTIVE");

    Block block = mockBlock();
    when(block.isActive()).thenReturn(false);
    when(block.isInactive()).thenReturn(true);

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    when(blockGateway.existsOverlappingBlockExcludingId(any(), any(), any())).thenReturn(false);

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(false);

    when(blockGateway.save(block)).thenReturn(block);

    when(block.getStatus()).thenReturn(BlockStatus.ACTIVE);

    useCase.execute(input);

    verify(block).activate();
    verify(blockGateway).save(block);
  }

  @Test
  void shouldThrowWhenDateRangeInvalid() {

    LocalDate start = LocalDate.now().plusDays(10);
    LocalDate end = LocalDate.now().plusDays(1);

    UpdateBlockInputDTO input = UpdateBlockInputDTO.builder().blockId(1L).userId(10L)
        .userType("OWNER").startDate(start.toString()).endDate(end.toString()).build();

    Block block = mockBlock();

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenActivatingBlockAndBlockOverlapExists() {

    UpdateBlockInputDTO input = UpdateBlockInputDTO.builder().blockId(1L).userId(10L)
        .userType("OWNER").status("ACTIVE").build();

    Block block = mockBlock();

    when(block.isActive()).thenReturn(false);
    when(block.isInactive()).thenReturn(true);

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    when(blockGateway.existsOverlappingBlockExcludingId(any(), any(), any())).thenReturn(true);

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenActivatingBlockAndBookingOverlapExists() {

    UpdateBlockInputDTO input = UpdateBlockInputDTO.builder().blockId(1L).userId(10L)
        .userType("OWNER").status("ACTIVE").build();

    Block block = mockBlock();

    when(block.isActive()).thenReturn(false);
    when(block.isInactive()).thenReturn(true);

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    when(blockGateway.existsOverlappingBlockExcludingId(any(), any(), any())).thenReturn(false);

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(true);

    assertThrows(BusinessRuleViolationException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldUseExistingStartDateWhenStartDateIsNull() {

    UpdateBlockInputDTO input = validInput();
    input.setStartDate(null);

    Block block = mockBlock();

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    when(blockGateway.existsOverlappingBlockExcludingId(any(), any(), any())).thenReturn(false);

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(false);

    when(blockGateway.save(block)).thenReturn(block);

    when(block.getStatus()).thenReturn(BlockStatus.ACTIVE);

    useCase.execute(input);

    verify(block).updateDates(any());
  }

  @Test
  void shouldUseExistingEndDateWhenEndDateIsNull() {

    UpdateBlockInputDTO input = validInput();
    input.setEndDate(null);

    Block block = mockBlock();

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    when(blockGateway.existsOverlappingBlockExcludingId(any(), any(), any())).thenReturn(false);

    when(bookingGateway.existsOverlappingBooking(any(), any())).thenReturn(false);

    when(blockGateway.save(block)).thenReturn(block);

    when(block.getStatus()).thenReturn(BlockStatus.ACTIVE);

    useCase.execute(input);

    verify(block).updateDates(any());
  }
}
