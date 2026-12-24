package com.jame.dev.gymApp.features.user.application.usecases.mutation;

import java.util.UUID;

public interface HardDeleteUserByIdUseCase {
   void hardDeleteById(final UUID id);
}
