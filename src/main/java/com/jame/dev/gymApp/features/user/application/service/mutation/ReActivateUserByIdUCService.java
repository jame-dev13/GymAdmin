package com.jame.dev.gymApp.features.user.application.service.mutation;

import com.jame.dev.gymApp.features.audit.domain.model.AuditLogAction;
import com.jame.dev.gymApp.features.audit.domain.model.AuditLogEntityType;
import com.jame.dev.gymApp.features.audit.infrastructure.annotation.AuditLog;
import com.jame.dev.gymApp.features.user.application.usecases.mutation.ReActivateUserByIdUC;
import com.jame.dev.gymApp.features.user.domain.repository.UserMutationRepository;
import com.jame.dev.gymApp.features.user.infrastructure.annotations.EvictUsersOnUpdate;
import com.jame.dev.gymApp.features.user.infrastructure.annotations.PublishUserRecovered;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@CheckLockProcess
public class ReActivateUserByIdUCService implements ReActivateUserByIdUC {
   private final UserMutationRepository userMutationRepository;

   @Override
   @Transactional
   @EvictUsersOnUpdate
   @PublishUserRecovered
   @AuditLog(
      action = AuditLogAction.RECOVER,
      entityType = AuditLogEntityType.USER,
      entityId = "#id"
   )
   public void reActivateById(UUID id) {
      userMutationRepository.recoverById(id);
   }
}
