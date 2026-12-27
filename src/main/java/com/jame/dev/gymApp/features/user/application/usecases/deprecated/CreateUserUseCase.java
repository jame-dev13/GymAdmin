package com.jame.dev.gymApp.features.user.application.usecases.deprecated;

import com.jame.dev.gymApp.features.user.api.request.UserRequest;
import com.jame.dev.gymApp.features.user.api.response.UserResponse;

@Deprecated
public interface CreateUserUseCase {
   UserResponse create(final UserRequest request);
}
