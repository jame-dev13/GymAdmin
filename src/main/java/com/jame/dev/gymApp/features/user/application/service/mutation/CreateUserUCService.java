package com.jame.dev.gymApp.features.user.application.service.mutation;

import com.jame.dev.gymApp.domain.exception.NoActiveException;
import com.jame.dev.gymApp.features.audit.domain.model.AuditLogAction;
import com.jame.dev.gymApp.features.audit.domain.model.AuditLogEntityType;
import com.jame.dev.gymApp.features.audit.infrastructure.annotation.AuditLog;
import com.jame.dev.gymApp.features.auth.domain.exception.AlreadyExistsException;
import com.jame.dev.gymApp.features.user.application.command.UserCreateCommand;
import com.jame.dev.gymApp.features.user.application.factory.UserAppFactory;
import com.jame.dev.gymApp.features.user.application.usecases.mutation.CreateUserUC;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserMutationRepository;
import com.jame.dev.gymApp.features.user.domain.repository.UserValidationRepository;
import com.jame.dev.gymApp.features.user.infrastructure.annotations.EvictUsersOnSave;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@CheckLockProcess
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class CreateUserUCService implements CreateUserUC {
   UserMutationRepository userMutationRepository;
   UserValidationRepository userValidationRepository;
   UserAppFactory userAppFactory;

   @Override
   @Transactional
   @EvictUsersOnSave
   @AuditLog(
      action = AuditLogAction.INSERT,
      entityType = AuditLogEntityType.USER,
      input = "#cmd",
      entityId = "#result.id",
      result = "#result"
   )
   public UUID create(UserCreateCommand cmd) {
      final String email = cmd.email();

      if (userValidationRepository.existsAndIsDeactivatedByEmail(email)) {
         throw new NoActiveException("Account linked with '%s' is unactive.".formatted(email));
      }

      if (userValidationRepository.existsByEmail(email)) {
         throw new AlreadyExistsException("There's an existing account linked to '%s'.".formatted(email));
      }

      final User user = userAppFactory.createUserFromCmd(cmd);

      return userMutationRepository.save(user).getId();
   }
}
