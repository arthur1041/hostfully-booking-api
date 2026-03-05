package com.arthur.hostfully.domain.property;

import com.arthur.hostfully.domain.common.Address;
import com.arthur.hostfully.domain.common.Area;
import com.arthur.hostfully.domain.owner.Owner;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Property {

  @EqualsAndHashCode.Include
  private final Long id;

  private Area area;
  private PropertyType propertyType;
  private String description;
  private Address address;
  private final Owner owner;

  private Property(
      Long id,
      Area area,
      PropertyType propertyType,
      String description,
      Address address,
      Owner owner) {

    if (area == null) {
      throw new IllegalArgumentException("Area cannot be null");
    }

    if (propertyType == null) {
      throw new IllegalArgumentException("Property type cannot be null");
    }

    if (address == null) {
      throw new IllegalArgumentException("Address cannot be null");
    }

    if (description != null && description.length() > 5000) {
      throw new IllegalArgumentException("Description cannot exceed 5000 characters");
    }

    if (owner == null) {
      throw new IllegalArgumentException("Owner cannot be null");
    }

    this.id = id;
    this.area = area;
    this.propertyType = propertyType;
    this.description = description;
    this.address = address;
    this.owner = owner;
  }

  public static Property create(
      Area area, PropertyType propertyType,
      String description, Address address, Owner owner) {

    return new Property(null, area, propertyType, description, address, owner);
  }

  public static Property restore(
      Long id, Area area, PropertyType propertyType,
      String description, Address address, Owner owner) {

    return new Property(id, area, propertyType, description, address, owner);
  }

}