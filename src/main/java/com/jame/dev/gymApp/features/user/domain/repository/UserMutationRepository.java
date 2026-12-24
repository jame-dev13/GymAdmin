package com.jame.dev.gymApp.features.user.domain.repository;

import com.jame.dev.gymApp.features.user.domain.model.UserEntity;

import java.util.UUID;

public interface UserMutationRepository {
   UserEntity save(final UserEntity userEntity);
   void deleteById(final UUID id);
   void hardDeleteById(final UUID id);
}
