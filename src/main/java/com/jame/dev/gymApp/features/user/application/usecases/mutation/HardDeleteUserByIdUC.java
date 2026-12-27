package com.jame.dev.gymApp.features.user.application.usecases.mutation;

import java.util.UUID;

public interface HardDeleteUserByIdUC {
   void hardDeleteById(final UUID id);
}
