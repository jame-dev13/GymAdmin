package com.jame.dev.gymApp.features.user.application.usecases.mutation;

import com.jame.dev.gymApp.features.user.api.request.UserUpdateRequest;
import com.jame.dev.gymApp.features.user.api.response.UserResponse;

import java.util.UUID;

public interface UpdateUserUseCase {
   UserResponse update(final UUID id, final UserUpdateRequest request);
}
