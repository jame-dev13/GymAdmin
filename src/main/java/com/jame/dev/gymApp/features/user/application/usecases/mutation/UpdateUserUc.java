package com.jame.dev.gymApp.features.user.application.usecases.mutation;

import com.jame.dev.gymApp.features.user.application.command.UserUpdateCommand;
import com.jame.dev.gymApp.features.user.domain.model.User;

public interface UpdateUserUc {
   User update(UserUpdateCommand cmd);
}
