package com.jame.dev.gymApp.features.user.domain.repository.deprecated;

import java.util.UUID;

@Deprecated

public interface UserValidationRepository {
   boolean existsByEmail(final String email);

   boolean existsAndIsDeactivatedByEmail(final String email);

   boolean existsByIdAndEmail(final UUID id, final String email);

   boolean existsByIdAndNotActive(final UUID id);
}
