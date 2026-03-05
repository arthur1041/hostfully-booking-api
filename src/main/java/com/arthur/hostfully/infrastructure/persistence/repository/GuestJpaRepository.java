package com.arthur.hostfully.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arthur.hostfully.infrastructure.persistence.entity.GuestEntity;

public interface GuestJpaRepository extends JpaRepository<GuestEntity, Long> {

}