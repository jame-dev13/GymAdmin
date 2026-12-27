package com.jame.dev.gymApp.features.user.application.command;

import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.user.domain.model.Role;
import lombok.Builder;

import java.util.Set;

@Builder
public record UserCreateCommand(
   String name,
   String email,
   String password,
   AuthProvider authProvider,
   Set<Role> roles
) {
}
