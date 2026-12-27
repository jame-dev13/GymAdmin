package com.jame.dev.gymApp.features.user.application.usecases.query;

import com.jame.dev.gymApp.features.user.domain.model.User;

import java.util.UUID;

public interface GetByIdUserUC {
   User getById(final UUID id);
}
