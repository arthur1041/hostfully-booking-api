package com.arthur.hostfully.infrastructure.persistence.entity;

import com.arthur.hostfully.domain.guest.GuestGender;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "guests")
public class GuestEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "first_name", nullable = false, length = 50)
  private String firstName;

  @Column(name = "last_name", nullable = false, length = 50)
  private String lastName;

  @Enumerated(EnumType.STRING)
  @Column(name = "gender")
  private GuestGender gender;

  @Column(name = "phone", length = 20)
  private String phone;

  @Column(name = "email", nullable = false, length = 100, unique = true)
  private String email;

  @Embedded
  private AddressEmbeddable address;

}
