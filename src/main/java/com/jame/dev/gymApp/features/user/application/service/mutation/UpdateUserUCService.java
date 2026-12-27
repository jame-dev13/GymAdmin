package com.jame.dev.gymApp.features.user.application.service.mutation;

import com.jame.dev.gymApp.domain.exception.UnrelatedDataAccessException;
import com.jame.dev.gymApp.features.audit.domain.model.AuditLogAction;
import com.jame.dev.gymApp.features.audit.domain.model.AuditLogEntityType;
import com.jame.dev.gymApp.features.audit.infrastructure.annotation.AuditLog;
import com.jame.dev.gymApp.features.user.application.command.UserUpdateCommand;
import com.jame.dev.gymApp.features.user.application.usecases.mutation.UpdateUserUc;
import com.jame.dev.gymApp.features.user.domain.exception.UserNotFoundException;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserMutationRepository;
import com.jame.dev.gymApp.features.user.domain.repository.UserQueryRepository;
import com.jame.dev.gymApp.features.user.domain.repository.UserValidationRepository;
import com.jame.dev.gymApp.features.user.infrastructure.annotations.EvictUsersOnUpdate;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@CheckLockProcess
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class UpdateUserUCService implements UpdateUserUc {
   UserQueryRepository userQueryRepository;
   UserMutationRepository userMutationRepository;
   UserValidationRepository userValidationRepository;

   @Override
   @Transactional
   @EvictUsersOnUpdate
   @AuditLog(
      action = AuditLogAction.UPDATE,
      entityType = AuditLogEntityType.USER,
      input = "#cmd",
      entityId = "#cmd.userId",
      result = "#result"
   )
   public User update(UserUpdateCommand cmd) {
      if (!userValidationRepository.existsByIdAndEmail(cmd.userId(), cmd.email()))
         throw new UnrelatedDataAccessException("Trying to edit unrelated user data for: " + cmd.email());

      final User user = userQueryRepository.findById(cmd.userId())
         .orElseThrow(() -> new UserNotFoundException("User Not found for id: " + cmd.userId()));

      user.apply(cmd.name(), cmd.email(), cmd.roles());

      return userMutationRepository.save(user);
   }
}
