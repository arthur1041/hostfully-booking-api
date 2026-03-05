package com.arthur.hostfully.domain.block;

import com.arthur.hostfully.domain.common.DateRange;
import com.arthur.hostfully.domain.property.Property;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Block {

  @EqualsAndHashCode.Include
  private final Long id;

  private final Property property;

  private String reason;

  private DateRange dateRange;

  private BlockStatus status;

  private Block(Long id, Property property, DateRange dateRange, String reason,
      BlockStatus status) {

    if (property == null) {
      throw new IllegalArgumentException("Property cannot be null");
    }

    if (dateRange == null) {
      throw new IllegalArgumentException("DateRange cannot be null");
    }

    if (reason != null && reason.length() > 255) {
      throw new IllegalArgumentException("Reason cannot be longer than 255 characters");
    }

    this.id = id;
    this.property = property;
    this.dateRange = dateRange;
    this.reason = reason;

    this.status = status != null ? status : BlockStatus.ACTIVE;
  }

  public static Block create(Property property, DateRange range, String reason) {
    return new Block(null, property, range, reason, BlockStatus.ACTIVE);
  }

  public static Block restore(Long id, Property property, DateRange range, String reason,
      BlockStatus status) {
    return new Block(id, property, range, reason, status);
  }

  public boolean isActive() {
    return this.status == BlockStatus.ACTIVE;
  }

  public boolean isInactive() {
    return this.status == BlockStatus.INACTIVE;
  }

  public boolean isExpired() {
    return this.status == BlockStatus.EXPIRED;
  }

  public void deactivate() {
    if (this.isExpired()) {
      throw new IllegalStateException("Expired blocks cannot be deactivated");
    }

    if (this.isInactive()) {
      throw new IllegalStateException("Block is already inactive");
    }

    this.status = BlockStatus.INACTIVE;
  }

  public void activate() {
    if (this.isExpired()) {
      throw new IllegalStateException("Expired blocks cannot be activated");
    }

    this.status = BlockStatus.ACTIVE;
  }

  public void updateDates(DateRange newDateRange) {
    if (newDateRange == null) {
      throw new IllegalArgumentException("New date range cannot be null");
    }

    if (this.isExpired()) {
      throw new IllegalStateException("Expired blocks cannot be updated");
    }

    this.dateRange = newDateRange;
  }

  public void updateReason(String reason) {
    if (reason != null && reason.length() > 255) {
      throw new IllegalArgumentException("Reason cannot be longer than 255 characters");
    }

    this.reason = reason;
  }

}
