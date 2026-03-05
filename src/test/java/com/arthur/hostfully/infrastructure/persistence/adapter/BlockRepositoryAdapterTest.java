package com.arthur.hostfully.infrastructure.persistence.adapter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.block.Block;
import com.arthur.hostfully.domain.block.BlockStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.infrastructure.persistence.entity.BlockEntity;
import com.arthur.hostfully.infrastructure.persistence.mapper.BlockMapper;
import com.arthur.hostfully.infrastructure.persistence.repository.BlockJpaRepository;

class BlockRepositoryAdapterTest {

  private BlockJpaRepository jpaRepository;
  private BlockMapper mapper;

  private BlockRepositoryAdapter adapter;

  @BeforeEach
  void setup() {
    jpaRepository = mock(BlockJpaRepository.class);
    mapper = mock(BlockMapper.class);

    adapter = new BlockRepositoryAdapter(jpaRepository, mapper);
  }

  private DateRange range() {
    return DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(5));
  }

  @Test
  void shouldThrowWhenPropertyIdNullExistsOverlap() {

    assertThrows(IllegalArgumentException.class,
        () -> adapter.existsOverlappingBlock(null, range()));
  }

  @Test
  void shouldThrowWhenDateRangeNullExistsOverlap() {

    assertThrows(IllegalArgumentException.class, () -> adapter.existsOverlappingBlock(1L, null));
  }

  @Test
  void shouldReturnOverlapResult() {

    when(jpaRepository
        .existsByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
            anyLong(), eq(BlockStatus.ACTIVE), any(), any())).thenReturn(true);

    boolean result = adapter.existsOverlappingBlock(1L, range());

    assertTrue(result);
  }

  @Test
  void shouldThrowWhenPropertyIdNullFindBlocks() {

    assertThrows(IllegalArgumentException.class, () -> adapter.findBlocksByProperty(null));
  }

  @Test
  void shouldMapEntitiesToDomain() {

    BlockEntity entity = mock(BlockEntity.class);
    Block domain = mock(Block.class);

    when(jpaRepository.findByPropertyId(1L)).thenReturn(List.of(entity));

    when(mapper.toDomain(entity)).thenReturn(domain);

    List<Block> result = adapter.findBlocksByProperty(1L);

    assertEquals(1, result.size());

    verify(mapper).toDomain(entity);
  }

  @Test
  void shouldThrowWhenBlockNullSave() {

    assertThrows(IllegalArgumentException.class, () -> adapter.save(null));
  }

  @Test
  void shouldSaveBlockSuccessfully() {

    Block block = mock(Block.class);

    BlockEntity entity = mock(BlockEntity.class);
    BlockEntity savedEntity = mock(BlockEntity.class);

    when(mapper.toEntity(block)).thenReturn(entity);

    when(jpaRepository.save(entity)).thenReturn(savedEntity);

    when(mapper.toDomain(savedEntity)).thenReturn(block);

    Block result = adapter.save(block);

    assertNotNull(result);

    verify(jpaRepository).save(entity);
  }

  @Test
  void shouldThrowWhenIdNullFindById() {

    assertThrows(IllegalArgumentException.class, () -> adapter.findById(null));
  }

  @Test
  void shouldReturnEmptyOptional() {

    when(jpaRepository.findById(1L)).thenReturn(Optional.empty());

    Optional<Block> result = adapter.findById(1L);

    assertTrue(result.isEmpty());
  }

  @Test
  void shouldReturnMappedBlock() {

    BlockEntity entity = mock(BlockEntity.class);
    Block domain = mock(Block.class);

    when(jpaRepository.findById(1L)).thenReturn(Optional.of(entity));

    when(mapper.toDomain(entity)).thenReturn(domain);

    Optional<Block> result = adapter.findById(1L);

    assertTrue(result.isPresent());

    verify(mapper).toDomain(entity);
  }

  @Test
  void shouldThrowWhenIdNullDelete() {

    assertThrows(IllegalArgumentException.class, () -> adapter.deleteById(null));
  }

  @Test
  void shouldCallDelete() {

    adapter.deleteById(1L);

    verify(jpaRepository).deleteById(1L);
  }

  @Test
  void shouldThrowWhenPropertyNullOverlapExcluding() {

    assertThrows(IllegalArgumentException.class,
        () -> adapter.existsOverlappingBlockExcludingId(null, 1L, range()));
  }

  @Test
  void shouldThrowWhenBlockIdNullOverlapExcluding() {

    assertThrows(IllegalArgumentException.class,
        () -> adapter.existsOverlappingBlockExcludingId(1L, null, range()));
  }

  @Test
  void shouldThrowWhenDateRangeNullOverlapExcluding() {

    assertThrows(IllegalArgumentException.class,
        () -> adapter.existsOverlappingBlockExcludingId(1L, 1L, null));
  }

  @Test
  void shouldReturnOverlapExcludingResult() {

    when(jpaRepository.existsOverlappingBlockExcludingId(anyLong(), eq(BlockStatus.ACTIVE),
        anyLong(), any(), any())).thenReturn(true);

    boolean result = adapter.existsOverlappingBlockExcludingId(1L, 2L, range());

    assertTrue(result);
  }
}
