package com.jame.dev.gymApp.features.customer.domain.repository;

import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;

import java.util.UUID;

public interface CustomerValidationRepository {

   boolean existsByUser(final UserEntity userEntity);

   boolean existByIdAndActiveFalse(final UUID id);

   boolean existsByIdAndUserEmail(final UUID id, final String email);

   boolean existsByUserEmail(final String userEmail);

   boolean existsById(final UUID id);
}
