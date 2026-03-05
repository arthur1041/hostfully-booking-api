package com.arthur.hostfully.infrastructure.persistence.adapter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.arthur.hostfully.domain.booking.Booking;
import com.arthur.hostfully.domain.booking.BookingStatus;
import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.infrastructure.persistence.entity.BookingEntity;
import com.arthur.hostfully.infrastructure.persistence.mapper.BookingMapper;
import com.arthur.hostfully.infrastructure.persistence.repository.BookingJpaRepository;

class BookingRepositoryAdapterTest {

  private BookingJpaRepository jpaRepository;
  private BookingMapper mapper;

  private BookingRepositoryAdapter adapter;

  @BeforeEach
  void setup() {
    jpaRepository = mock(BookingJpaRepository.class);
    mapper = mock(BookingMapper.class);

    adapter = new BookingRepositoryAdapter(jpaRepository, mapper);
  }

  private DateRange range() {
    return DateRange.create(LocalDate.now().plusDays(1), LocalDate.now().plusDays(5));
  }

  @Test
  void shouldThrowWhenBookingNullSave() {
    assertThrows(IllegalArgumentException.class, () -> adapter.save(null));
  }

  @Test
  void shouldSaveBookingSuccessfully() {

    Booking booking = mock(Booking.class);

    BookingEntity entity = mock(BookingEntity.class);
    BookingEntity savedEntity = mock(BookingEntity.class);

    when(mapper.toEntity(booking)).thenReturn(entity);
    when(jpaRepository.save(entity)).thenReturn(savedEntity);
    when(mapper.toDomain(savedEntity)).thenReturn(booking);

    Booking result = adapter.save(booking);

    assertNotNull(result);
    verify(jpaRepository).save(entity);
  }

  @Test
  void shouldThrowWhenIdNullFindById() {
    assertThrows(IllegalArgumentException.class, () -> adapter.findById(null));
  }

  @Test
  void shouldReturnEmptyOptionalFindById() {

    when(jpaRepository.findById(1L)).thenReturn(Optional.empty());

    Optional<Booking> result = adapter.findById(1L);

    assertTrue(result.isEmpty());
  }

  @Test
  void shouldReturnMappedBookingFindById() {

    BookingEntity entity = mock(BookingEntity.class);
    Booking domain = mock(Booking.class);

    when(jpaRepository.findById(1L)).thenReturn(Optional.of(entity));
    when(mapper.toDomain(entity)).thenReturn(domain);

    Optional<Booking> result = adapter.findById(1L);

    assertTrue(result.isPresent());
  }

  @Test
  void shouldThrowWhenPropertyNullFindBookingsByProperty() {
    assertThrows(IllegalArgumentException.class, () -> adapter.findBookingsByProperty(null));
  }

  @Test
  void shouldMapBookingsByProperty() {

    BookingEntity entity = mock(BookingEntity.class);
    Booking domain = mock(Booking.class);

    when(jpaRepository.findByPropertyId(1L)).thenReturn(List.of(entity));
    when(mapper.toDomain(entity)).thenReturn(domain);

    List<Booking> result = adapter.findBookingsByProperty(1L);

    assertEquals(1, result.size());
    verify(mapper).toDomain(entity);
  }

  @Test
  void shouldThrowWhenDateRangeNullFindOverlapping() {
    assertThrows(IllegalArgumentException.class, () -> adapter.findOverlappingBookings(1L, null));
  }

  @Test
  void shouldThrowWhenPropertyNullFindOverlapping() {
    assertThrows(IllegalArgumentException.class,
        () -> adapter.findOverlappingBookings(null, range()));
  }

  @Test
  void shouldMapOverlappingBookings() {

    BookingEntity entity = mock(BookingEntity.class);
    Booking domain = mock(Booking.class);

    when(jpaRepository
        .findByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
            anyLong(), eq(BookingStatus.CONFIRMED), any(), any())).thenReturn(List.of(entity));

    when(mapper.toDomain(entity)).thenReturn(domain);

    List<Booking> result = adapter.findOverlappingBookings(1L, range());

    assertEquals(1, result.size());
  }

  @Test
  void shouldThrowWhenDateRangeNullExistsOverlap() {
    assertThrows(IllegalArgumentException.class, () -> adapter.existsOverlappingBooking(1L, null));
  }

  @Test
  void shouldThrowWhenPropertyNullExistsOverlap() {
    assertThrows(IllegalArgumentException.class,
        () -> adapter.existsOverlappingBooking(null, range()));
  }

  @Test
  void shouldReturnOverlapResult() {

    when(jpaRepository
        .existsByPropertyIdAndStatusAndDateRangeStartDateLessThanEqualAndDateRangeEndDateGreaterThanEqual(
            anyLong(), eq(BookingStatus.CONFIRMED), any(), any())).thenReturn(true);

    boolean result = adapter.existsOverlappingBooking(1L, range());

    assertTrue(result);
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
  void shouldThrowWhenGuestIdNull() {
    assertThrows(IllegalArgumentException.class, () -> adapter.findByGuestId(null));
  }

  @Test
  void shouldMapBookingsByGuest() {

    BookingEntity entity = mock(BookingEntity.class);
    Booking domain = mock(Booking.class);

    when(jpaRepository.findByGuestId(1L)).thenReturn(List.of(entity));
    when(mapper.toDomain(entity)).thenReturn(domain);

    List<Booking> result = adapter.findByGuestId(1L);

    assertEquals(1, result.size());
  }

  @Test
  void shouldThrowWhenOwnerIdNull() {
    assertThrows(IllegalArgumentException.class, () -> adapter.findByOwnerId(null));
  }

  @Test
  void shouldMapBookingsByOwner() {

    BookingEntity entity = mock(BookingEntity.class);
    Booking domain = mock(Booking.class);

    when(jpaRepository.findByPropertyOwnerId(1L)).thenReturn(List.of(entity));
    when(mapper.toDomain(entity)).thenReturn(domain);

    List<Booking> result = adapter.findByOwnerId(1L);

    assertEquals(1, result.size());
  }

  @Test
  void shouldThrowWhenPropertyNullOverlapExcluding() {
    assertThrows(IllegalArgumentException.class,
        () -> adapter.existsOverlappingBookingExcludingId(null, 1L, range()));
  }

  @Test
  void shouldThrowWhenDateRangeNullOverlapExcluding() {
    assertThrows(IllegalArgumentException.class,
        () -> adapter.existsOverlappingBookingExcludingId(1L, 1L, null));
  }

  @Test
  void shouldReturnOverlapExcludingResult() {

    when(jpaRepository.existsOverlappingBookingExcludingId(anyLong(), eq(BookingStatus.CONFIRMED),
        anyLong(), any(), any())).thenReturn(true);

    boolean result = adapter.existsOverlappingBookingExcludingId(1L, 2L, range());

    assertTrue(result);
  }
}
