package com.jame.dev.gymApp.features.user.application.usecases.query;

import com.jame.dev.gymApp.features.user.api.response.UserResponse;

import java.util.UUID;

public interface GetByIdUserUseCase {
   UserResponse getById(final UUID id);
}
