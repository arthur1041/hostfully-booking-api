package com.arthur.hostfully.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Embeddable
public class AddressEmbeddable {

  @Column(name = "house_number", length = 20)
  private String houseNumber;

  @Column(name = "additional_info", length = 100)
  private String additionalInfo;

  @Column(name = "street", length = 100)
  private String street;

  @Column(name = "city", length = 100)
  private String city;

  @Column(name = "state", length = 100)
  private String state;

  @Column(name = "postal_code", nullable = false, length = 20)
  private String postalCode;

  @Column(name = "country", nullable = false, length = 100)
  private String country;
}
