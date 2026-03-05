package com.arthur.hostfully.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.arthur.hostfully.domain.booking.BookingStatus;
import com.arthur.hostfully.infrastructure.persistence.entity.BookingEntity;

public interface BookingJpaRepository extends JpaRepository<BookingEntity, Long> {
  List<BookingEntity> findByPropertyId(Long propertyId);

  List<BookingEntity> findByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
      Long propertyId,
      BookingStatus status,
      LocalDate endDate,
      LocalDate startDate);

  boolean existsByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
      Long propertyId,
      BookingStatus status,
      LocalDate endDate,
      LocalDate startDate);

  List<BookingEntity> findByGuestId(Long guestId);

  List<BookingEntity> findByPropertyOwnerId(Long ownerId);

  @Query("""
      SELECT COUNT(b) > 0
      FROM BookingEntity b
      WHERE b.property.id = :propertyId
      AND b.status = :status
      AND b.id <> :bookingId
      AND b.dateRange.startDate <= :endDate
      AND b.dateRange.endDate >= :startDate
      """)
  boolean existsOverlappingBookingExcludingId(
      Long propertyId,
      BookingStatus status,
      Long bookingId,
      LocalDate endDate,
      LocalDate startDate);
}
