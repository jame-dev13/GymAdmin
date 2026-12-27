package com.jame.dev.gymApp.features.user.application.usecases.mutation;

import com.jame.dev.gymApp.features.user.application.command.UserCreateCommand;

import java.util.UUID;

public interface CreateUserUC {
   UUID create(UserCreateCommand cmd);
}
