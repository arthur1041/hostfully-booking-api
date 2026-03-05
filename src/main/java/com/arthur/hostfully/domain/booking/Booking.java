package com.arthur.hostfully.domain.booking;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.guest.Guest;
import com.arthur.hostfully.domain.property.Property;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Booking {

  @EqualsAndHashCode.Include
  private Long id;

  private Property property;

  private DateRange dateRange;

  private Guest guest;

  private BookingStatus status;

  private Booking(Long id, Property property, DateRange dateRange, Guest guest, BookingStatus status) {
    if (property == null) {
      throw new IllegalArgumentException("Property cannot be null");
    }

    if (dateRange == null) {
      throw new IllegalArgumentException("Date range cannot be null");
    }

    if (guest == null) {
      throw new IllegalArgumentException("Guest cannot be null");
    }

    this.id = id;
    this.property = property;
    this.dateRange = dateRange;
    this.guest = guest;
    this.status = status != null ? status : BookingStatus.CONFIRMED;
  }

  public static Booking create(Property property, DateRange dateRange, Guest guest) {
    return new Booking(null, property, dateRange, guest, BookingStatus.CONFIRMED);
  }

  public static Booking restore(Long id, Property property, DateRange dateRange, Guest guest, BookingStatus status) {
    return new Booking(id, property, dateRange, guest, status);
  }

  public void cancel() {
    if (this.status == BookingStatus.CANCELLED) {
      throw new IllegalStateException("Booking is already cancelled");
    }
    if (this.status == BookingStatus.COMPLETED) {
      throw new IllegalStateException("Completed bookings cannot be cancelled");
    }
    this.status = BookingStatus.CANCELLED;
  }

  public boolean isCancelled() {
    return this.status == BookingStatus.CANCELLED;
  }

  public boolean isCompleted() {
    return this.status == BookingStatus.COMPLETED;
  }

  public void updateDates(DateRange newDateRange) {
    if (newDateRange == null) {
      throw new IllegalArgumentException("New date range cannot be null");
    }
    if (this.isCancelled()) {
      throw new IllegalStateException("Cancelled bookings cannot be updated");
    }
    if (this.isCompleted()) {
      throw new IllegalStateException("Completed bookings cannot be updated");
    }

    this.dateRange = newDateRange;
  }

  public void rebook(DateRange newDateRange) {
    if (newDateRange == null) {
      throw new IllegalArgumentException("New date range cannot be null");
    }
    if (!this.isCancelled()) {
      throw new IllegalStateException("Only cancelled bookings can be rebooked");
    }

    this.dateRange = newDateRange;

    this.status = BookingStatus.CONFIRMED;
  }

  public void updateGuest(Guest newGuest) {
    if (newGuest == null) {
      throw new IllegalArgumentException("New guest cannot be null");
    }
    if (this.isCancelled()) {
      throw new IllegalStateException("Cancelled bookings cannot be updated");
    }
    if (this.isCompleted()) {
      throw new IllegalStateException("Completed bookings cannot be updated");
    }

    this.guest = newGuest;
  }

}
