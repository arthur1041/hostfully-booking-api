package com.arthur.hostfully.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.infrastructure.persistence.entity.BookingEntity;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BookingMapper {

  private final PropertyMapper propertyMapper;
  private final GuestMapper guestMapper;
  private final DateRangeMapper dateRangeMapper;

  public BookingEntity toEntity(Booking booking) {

    if (booking == null) {
      return null;
    }

    return BookingEntity.builder()
        .id(booking.getId())
        .property(propertyMapper.toEntity(booking.getProperty()))
        .dateRange(dateRangeMapper.toEmbeddable(booking.getDateRange()))
        .guest(guestMapper.toEntity(booking.getGuest()))
        .status(booking.getStatus())
        .build();
  }

  public Booking toDomain(BookingEntity entity) {

    if (entity == null) {
      return null;
    }

    return Booking.restore(
        entity.getId(),
        propertyMapper.toDomain(entity.getProperty()),
        dateRangeMapper.toDomain(entity.getDateRange()),
        guestMapper.toDomain(entity.getGuest()),
        entity.getStatus());
  }
}