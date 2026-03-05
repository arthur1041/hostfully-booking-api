package com.arthur.hostfully.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arthur.hostfully.infrastructure.persistence.entity.PropertyEntity;

public interface PropertyJpaRepository extends JpaRepository<PropertyEntity, Long> {

}
