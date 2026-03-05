package com.arthur.hostfully.infrastructure.persistence.adapter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.booking.BookingStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.infrastructure.persistence.mapper.BookingMapper;
import com.arthur.hostfully.infrastructure.persistence.repository.BookingJpaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BookingRepositoryAdapter implements BookingGateway {

  private final BookingJpaRepository bookingJpaRepository;
  private final BookingMapper bookingMapper;

  @Override
  public Booking save(Booking booking) {
    if (booking == null) {
      throw new IllegalArgumentException("Booking cannot be null");
    }

    var entity = bookingMapper.toEntity(booking);

    var saved = bookingJpaRepository.save(entity);

    return bookingMapper.toDomain(saved);
  }

  @Override
  public Optional<Booking> findById(Long id) {
    if (id == null) {
      throw new IllegalArgumentException("Id cannot be null");
    }

    return bookingJpaRepository
        .findById(id)
        .map(bookingMapper::toDomain);
  }

  @Override
  public List<Booking> findBookingsByProperty(Long propertyId) {

    if (propertyId == null) {
      throw new IllegalArgumentException("Id cannot be null");
    }

    return bookingJpaRepository
        .findByPropertyId(propertyId)
        .stream()
        .map(bookingMapper::toDomain)
        .toList();
  }

  @Override
  public List<Booking> findOverlappingBookings(Long propertyId, DateRange dateRange) {

    if (dateRange == null) {
      throw new IllegalArgumentException("DateRange cannot be null");
    }

    if (propertyId == null) {
      throw new IllegalArgumentException("Id cannot be null");
    }

    return bookingJpaRepository
        .findByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
            propertyId,
            BookingStatus.CONFIRMED,
            dateRange.getEndDate(),
            dateRange.getStartDate())
        .stream()
        .map(bookingMapper::toDomain)
        .toList();
  }

  @Override
  public boolean existsOverlappingBooking(Long propertyId, DateRange dateRange) {

    if (dateRange == null) {
      throw new IllegalArgumentException("DateRange cannot be null");
    }

    if (propertyId == null) {
      throw new IllegalArgumentException("Id cannot be null");
    }

    return bookingJpaRepository
        .existsByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
            propertyId,
            BookingStatus.CONFIRMED,
            dateRange.getEndDate(),
            dateRange.getStartDate());
  }

  @Override
  public void deleteById(Long id) {
    if (id == null) {
      throw new IllegalArgumentException("Id cannot be null");
    }
    bookingJpaRepository.deleteById(id);
  }

  @Override
  public List<Booking> findByGuestId(Long guestId) {

    if (guestId == null) {
      throw new IllegalArgumentException("GuestId cannot be null");
    }

    return bookingJpaRepository
        .findByGuestId(guestId)
        .stream()
        .map(bookingMapper::toDomain)
        .toList();
  }

  @Override
  public List<Booking> findByOwnerId(Long ownerId) {

    if (ownerId == null) {
      throw new IllegalArgumentException("OwnerId cannot be null");
    }

    return bookingJpaRepository
        .findByPropertyOwnerId(ownerId)
        .stream()
        .map(bookingMapper::toDomain)
        .toList();
  }

  @Override
  public boolean existsOverlappingBookingExcludingId(
      Long propertyId,
      Long bookingId,
      DateRange dateRange) {

    if (propertyId == null) {
      throw new IllegalArgumentException("PropertyId cannot be null");
    }

    if (dateRange == null) {
      throw new IllegalArgumentException("DateRange cannot be null");
    }

    return bookingJpaRepository
        .existsOverlappingBookingExcludingId(
            propertyId,
            BookingStatus.CONFIRMED,
            bookingId,
            dateRange.getEndDate(),
            dateRange.getStartDate());
  }
}