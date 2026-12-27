package com.jame.dev.gymApp.features.user.application.service.query;

import com.jame.dev.gymApp.application.model.CacheValues;
import com.jame.dev.gymApp.features.user.application.usecases.query.GetByIdUserUC;
import com.jame.dev.gymApp.features.user.domain.exception.UserNotFoundException;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserQueryRepository;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import com.jame.dev.gymApp.infrastructure.security.lock.LockKeys;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@CheckLockProcess(keys = {LockKeys.PG_RESTORE})
public class GetUserByIdUCService implements GetByIdUserUC {
   private final UserQueryRepository userQueryRepository;

   @Override
   @Cacheable(
      value = CacheValues.USER,
      key = "#id"
   )
   public User getById(UUID id) {
      return userQueryRepository.findById(id)
         .orElseThrow(() -> new UserNotFoundException("User with: '%s' not found.".formatted(id)));
   }
}
