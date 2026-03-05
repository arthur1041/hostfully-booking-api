package com.arthur.hostfully.domain.property;

import java.util.Optional;

public interface PropertyGateway {
  Optional<Property> findById(Long id);
}
