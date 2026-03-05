package com.arthur.hostfully.infrastructure.persistence.mapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.property.Property;
import com.arthur.hostfully.infrastructure.persistence.entity.BookingEntity;
import com.arthur.hostfully.infrastructure.persistence.entity.GuestEntity;
import com.arthur.hostfully.infrastructure.persistence.entity.PropertyEntity;
import com.arthur.hostfully.infrastructure.persistence.entity.DateRangeEmbeddable;

class BookingMapperTest {

  private PropertyMapper propertyMapper;
  private GuestMapper guestMapper;
  private DateRangeMapper dateRangeMapper;

  private BookingMapper mapper;

  @BeforeEach
  void setup() {

    propertyMapper = mock(PropertyMapper.class);
    guestMapper = mock(GuestMapper.class);
    dateRangeMapper = mock(DateRangeMapper.class);

    mapper = new BookingMapper(propertyMapper, guestMapper, dateRangeMapper);
  }

  @Test
  void shouldReturnNullWhenBookingNull() {

    BookingEntity result = mapper.toEntity(null);

    assertNull(result);
  }

  @Test
  void shouldMapBookingToEntity() {

    Booking booking = mock(Booking.class);

    Property property = mock(Property.class);
    Guest guest = mock(Guest.class);
    DateRange range = mock(DateRange.class);

    PropertyEntity propertyEntity = mock(PropertyEntity.class);
    GuestEntity guestEntity = mock(GuestEntity.class);
    DateRangeEmbeddable rangeEmbeddable = mock(DateRangeEmbeddable.class);

    when(booking.getId()).thenReturn(1L);
    when(booking.getProperty()).thenReturn(property);
    when(booking.getGuest()).thenReturn(guest);
    when(booking.getDateRange()).thenReturn(range);
    when(booking.getStatus()).thenReturn(BookingStatus.CONFIRMED);

    when(propertyMapper.toEntity(property)).thenReturn(propertyEntity);
    when(guestMapper.toEntity(guest)).thenReturn(guestEntity);
    when(dateRangeMapper.toEmbeddable(range)).thenReturn(rangeEmbeddable);

    BookingEntity result = mapper.toEntity(booking);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals(BookingStatus.CONFIRMED, result.getStatus());

    verify(propertyMapper).toEntity(property);
    verify(guestMapper).toEntity(guest);
    verify(dateRangeMapper).toEmbeddable(range);
  }

  @Test
  void shouldReturnNullWhenEntityNull() {

    Booking result = mapper.toDomain(null);

    assertNull(result);
  }

  @Test
  void shouldMapEntityToDomain() {

    BookingEntity entity = mock(BookingEntity.class);

    PropertyEntity propertyEntity = mock(PropertyEntity.class);
    GuestEntity guestEntity = mock(GuestEntity.class);
    DateRangeEmbeddable rangeEmbeddable = mock(DateRangeEmbeddable.class);

    Property property = mock(Property.class);
    Guest guest = mock(Guest.class);
    DateRange range = mock(DateRange.class);

    when(entity.getId()).thenReturn(1L);
    when(entity.getProperty()).thenReturn(propertyEntity);
    when(entity.getGuest()).thenReturn(guestEntity);
    when(entity.getDateRange()).thenReturn(rangeEmbeddable);
    when(entity.getStatus()).thenReturn(BookingStatus.CONFIRMED);

    when(propertyMapper.toDomain(propertyEntity)).thenReturn(property);
    when(guestMapper.toDomain(guestEntity)).thenReturn(guest);
    when(dateRangeMapper.toDomain(rangeEmbeddable)).thenReturn(range);

    Booking result = mapper.toDomain(entity);

    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals(BookingStatus.CONFIRMED, result.getStatus());

    verify(propertyMapper).toDomain(propertyEntity);
    verify(guestMapper).toDomain(guestEntity);
    verify(dateRangeMapper).toDomain(rangeEmbeddable);
  }
}
