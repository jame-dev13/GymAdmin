package com.jame.dev.gymApp.features.user.application.command;

import com.jame.dev.gymApp.features.user.domain.model.Role;
import lombok.Builder;

import java.util.Set;
import java.util.UUID;

@Builder
public record UserUpdateCommand(
   UUID userId,
   String name,
   String email,
   Set<Role> roles
) {
}
