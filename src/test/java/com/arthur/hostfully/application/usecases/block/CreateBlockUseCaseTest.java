package com.arthur.hostfully.application.usecases.block;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.block.CreateBlockInputDTO;
import com.arthur.hostfully.application.dto.block.CreateBlockOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.domain.block.BlockFactory;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.block.BlockStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.domain.property.PropertyGateway;

class CreateBlockUseCaseTest {

  @Mock
  private BlockGateway blockGateway;

  @Mock
  private PropertyGateway propertyGateway;

  @Mock
  private BlockFactory blockFactory;

  private CreateBlockUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase = new CreateBlockUseCase(blockGateway, propertyGateway, blockFactory);
  }

  private CreateBlockInputDTO validInput() {
    LocalDate start = LocalDate.now();
    LocalDate end = LocalDate.now().plusDays(9);

    return CreateBlockInputDTO.builder().propertyId(1L).ownerId(10L).userType("OWNER")
        .startDate(start.toString()).endDate(end.toString()).reason("Maintenance").build();
  }

  @Test
  void shouldThrowWhenStartDateIsNull() {

    CreateBlockInputDTO input = validInput();
    input.setStartDate(null);

    assertThrows(InvalidInputException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenStartDateIsBlank() {

    CreateBlockInputDTO input = validInput();
    input.setStartDate("");

    assertThrows(InvalidInputException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenEndDateIsNull() {

    CreateBlockInputDTO input = validInput();
    input.setEndDate(null);

    assertThrows(InvalidInputException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenUserIsNotOwner() {

    CreateBlockInputDTO input = validInput();
    input.setUserType("GUEST");

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenPropertyNotFound() {

    CreateBlockInputDTO input = validInput();

    when(propertyGateway.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldThrowWhenOwnerDoesNotOwnProperty() {

    CreateBlockInputDTO input = validInput();

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(999L);

    Property property = mock(Property.class);
    when(property.getOwner()).thenReturn(owner);

    when(propertyGateway.findById(1L)).thenReturn(Optional.of(property));

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));
  }

  @Test
  void shouldCreateBlockSuccessfully() {

    CreateBlockInputDTO input = validInput();

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(10L);

    Property property = mock(Property.class);
    when(property.getOwner()).thenReturn(owner);
    when(property.getId()).thenReturn(1L);

    when(propertyGateway.findById(1L)).thenReturn(Optional.of(property));

    DateRange range = DateRange.create(LocalDate.parse(input.getStartDate()),
        LocalDate.parse(input.getEndDate()));

    Block block = mock(Block.class);

    when(blockFactory.create(property, range, "Maintenance")).thenReturn(block);

    when(blockGateway.save(block)).thenReturn(block);

    when(block.getId()).thenReturn(100L);
    when(block.getProperty()).thenReturn(property);
    when(block.getDateRange()).thenReturn(range);
    when(block.getStatus()).thenReturn(BlockStatus.ACTIVE);

    CreateBlockOutputDTO result = useCase.execute(input);

    assertNotNull(result);
    assertEquals(100L, result.getBlockId());
    assertEquals(1L, result.getPropertyId());
    assertEquals(LocalDate.now().toString(), result.getStartDate());
    assertEquals(LocalDate.now().plusDays(9).toString(), result.getEndDate());
    assertEquals("ACTIVE", result.getStatus());

    verify(propertyGateway).findById(1L);
    verify(blockFactory).create(property, range, "Maintenance");
    verify(blockGateway).save(block);
  }
}
