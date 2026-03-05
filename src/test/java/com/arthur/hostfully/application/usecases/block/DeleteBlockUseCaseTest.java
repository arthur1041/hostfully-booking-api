package com.arthur.hostfully.application.usecases.block;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.arthur.hostfully.application.dto.block.DeleteBlockInputDTO;
import com.arthur.hostfully.application.dto.block.DeleteBlockOutputDTO;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.owner.Owner;
import com.arthur.hostfully.domain.property.Property;

class DeleteBlockUseCaseTest {

  @Mock
  private BlockGateway blockGateway;

  private DeleteBlockUseCase useCase;

  @BeforeEach
  void setup() {
    MockitoAnnotations.openMocks(this);
    useCase = new DeleteBlockUseCase(blockGateway);
  }

  private DeleteBlockInputDTO validInput() {
    return DeleteBlockInputDTO.builder().blockId(1L).userId(10L).userType("OWNER").build();
  }

  @Test
  void shouldThrowWhenUserIsNotOwner() {

    DeleteBlockInputDTO input = validInput();
    input.setUserType("GUEST");

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));

    verify(blockGateway, never()).findById(any());
  }

  @Test
  void shouldThrowWhenBlockNotFound() {

    DeleteBlockInputDTO input = validInput();

    when(blockGateway.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> useCase.execute(input));

    verify(blockGateway).findById(1L);
    verify(blockGateway, never()).deleteById(any());
  }

  @Test
  void shouldThrowWhenOwnerDoesNotOwnProperty() {

    DeleteBlockInputDTO input = validInput();

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(999L);

    Property property = mock(Property.class);
    when(property.getOwner()).thenReturn(owner);

    Block block = mock(Block.class);
    when(block.getProperty()).thenReturn(property);

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    assertThrows(UnauthorizedActionException.class, () -> useCase.execute(input));

    verify(blockGateway).findById(1L);
    verify(blockGateway, never()).deleteById(any());
  }

  @Test
  void shouldDeleteBlockSuccessfully() {

    DeleteBlockInputDTO input = validInput();

    Owner owner = mock(Owner.class);
    when(owner.getId()).thenReturn(10L);

    Property property = mock(Property.class);
    when(property.getOwner()).thenReturn(owner);

    Block block = mock(Block.class);
    when(block.getId()).thenReturn(1L);
    when(block.getProperty()).thenReturn(property);

    when(blockGateway.findById(1L)).thenReturn(Optional.of(block));

    DeleteBlockOutputDTO result = useCase.execute(input);

    assertNotNull(result);
    assertEquals(1L, result.getBlockId());

    verify(blockGateway).findById(1L);
    verify(blockGateway).deleteById(1L);
  }
}
