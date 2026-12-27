package com.jame.dev.gymApp.features.user.infrastructure.adapter;

import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserMutationRepository;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserPersistenceFactory;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UserMutationJpaRepositoryAdapter implements UserMutationRepository {

   private final UserRepository userRepository;
   private final UserPersistenceFactory userPersistenceFactory;

   @Override
   public User save(final User user) {
      final UserEntity entity = userPersistenceFactory.createEntityFrom(user);
      final UserEntity saved = userRepository.saveAndFlush(entity);
      return userPersistenceFactory.createDomainFrom(saved);
   }

   @Override
   public void deleteById(final UUID id) {
      userRepository.deleteById(id);
   }

   @Override
   public void hardDeleteById(final UUID id) {
      userRepository.hardDelete(id);
   }

   @Override
   public void recoverById(final UUID id) {
      userRepository.recoverById(id);
   }
}
