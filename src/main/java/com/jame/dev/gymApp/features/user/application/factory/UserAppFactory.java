package com.jame.dev.gymApp.features.user.application.factory;

import com.jame.dev.gymApp.features.user.application.command.UserCreateCommand;
import com.jame.dev.gymApp.features.user.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserAppFactory {
   private final PasswordEncoder encoder;

   public User createUserFromCmd(UserCreateCommand cmd) {
      return User.builder()
         .name(cmd.name())
         .email(cmd.email())
         .password(encoder.encode(cmd.password()))
         .provider(cmd.authProvider())
         .roles(cmd.roles())
         .build();
   }
}
