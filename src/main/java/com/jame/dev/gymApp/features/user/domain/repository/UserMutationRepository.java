package com.jame.dev.gymApp.features.user.domain.repository;

import com.jame.dev.gymApp.features.user.domain.model.User;

import java.util.UUID;

public interface UserMutationRepository {
   User save(final User user);

   void deleteById(final UUID id);

   void hardDeleteById(final UUID id);

   void recoverById(final UUID id);
}
