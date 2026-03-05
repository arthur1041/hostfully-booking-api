package com.arthur.hostfully.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.arthur.hostfully.domain.block.BlockStatus;
import com.arthur.hostfully.infrastructure.persistence.entity.BlockEntity;

public interface BlockJpaRepository extends JpaRepository<BlockEntity, Long> {

  List<BlockEntity> findByPropertyId(Long propertyId);

  List<BlockEntity> findByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
      Long propertyId,
      BlockStatus status,
      LocalDate endDate,
      LocalDate startDate);

  boolean existsByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
      Long propertyId,
      BlockStatus status,
      LocalDate endDate,
      LocalDate startDate);

  @Query("""
      SELECT COUNT(b) > 0
      FROM BlockEntity b
      WHERE b.property.id = :propertyId
      AND b.status = :status
      AND b.id <> :blockId
      AND b.dateRange.startDate <= :endDate
      AND b.dateRange.endDate >= :startDate
      """)
  boolean existsOverlappingBlockExcludingId(
      Long propertyId,
      BlockStatus status,
      Long blockId,
      LocalDate endDate,
      LocalDate startDate);

}