package com.jame.dev.gymApp.features.user.application.usecases.mutation;

import java.util.UUID;

public interface SoftDeleteUserByIdUseCase {
   void softDeleteById(final UUID id);
}
