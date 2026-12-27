package com.jame.dev.gymApp.features.user.application.usecases.query;

import com.jame.dev.gymApp.features.user.domain.model.User;

public interface GetByEmailUserUseCase {
   User getByEmail(String email);
}
