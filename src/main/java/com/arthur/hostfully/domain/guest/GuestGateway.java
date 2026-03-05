package com.arthur.hostfully.domain.guest;

import java.util.Optional;

public interface GuestGateway {
  Optional<Guest> findById(Long id);
}
