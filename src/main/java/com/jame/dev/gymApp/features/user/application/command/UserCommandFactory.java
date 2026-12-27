package com.jame.dev.gymApp.features.user.application.command;

import com.jame.dev.gymApp.features.user.api.request.UserRequest;
import com.jame.dev.gymApp.features.user.api.request.UserUpdateRequest;
import lombok.NonNull;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserCommandFactory {

   public UserCreateCommand createFromRequest(@NonNull final UserRequest request) {
      return UserCreateCommand.builder()
         .name(request.name())
         .email(request.email())
         .password(request.password())
         .authProvider(request.authProvider())
         .roles(request.roles())
         .build();
   }

   public UserUpdateCommand createFromRequest(@NonNull UUID userId, @NonNull final UserUpdateRequest request) {
      return UserUpdateCommand.builder()
         .userId(userId)
         .name(request.name())
         .email(request.email())
         .roles(request.roles())
         .build();
   }
}
