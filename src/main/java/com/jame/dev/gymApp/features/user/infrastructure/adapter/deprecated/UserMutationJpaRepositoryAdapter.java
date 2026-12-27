package com.jame.dev.gymApp.features.user.infrastructure.adapter.deprecated;

import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import com.jame.dev.gymApp.features.user.domain.repository.deprecated.UserMutationRepository;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Deprecated
@Repository("deprecatedUserMutationJpaRepositoryAdapter")
@RequiredArgsConstructor
public class UserMutationJpaRepositoryAdapter implements UserMutationRepository {

   private final UserRepository userRepository;

   @Override
   public UserEntity save(UserEntity userEntity) {
      return userRepository.saveAndFlush(userEntity);
   }

   @Override
   public void deleteById(UUID id) {
      userRepository.deleteById(id);
   }

   @Override
   public void hardDeleteById(UUID id) {
      userRepository.hardDelete(id);
   }
}
