package com.jame.dev.gymApp.features.user.domain.repository.deprecated;

import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;

import java.util.UUID;

@Deprecated
public interface UserMutationRepository {
   UserEntity save(final UserEntity userEntity);
   void deleteById(final UUID id);
   void hardDeleteById(final UUID id);
}
