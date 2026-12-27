package com.jame.dev.gymApp.features.user.infrastructure.adapter.deprecated;

import com.jame.dev.gymApp.features.user.api.response.UserMinimalInfoResponse;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import com.jame.dev.gymApp.features.user.domain.repository.deprecated.UserQueryRepository;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import java.util.UUID;

@Deprecated
@Repository("deprecatedUserQueryJpaRepositoryAdapter")
@RequiredArgsConstructor
public class UserQueryJpaRepositoryAdapter implements UserQueryRepository {
   private final UserRepository userRepository;

   @Override
   public Page<UserEntity> findAll(Pageable pageable, Specification<UserEntity> specification) {
      return userRepository.findAll(specification, pageable);
   }

   @Override
   public Page<UserMinimalInfoResponse> findAllDeactivated(Pageable pageable, String search) {
      return userRepository.findAllInactives(search, pageable);
   }

   @Override
   public Optional<UserEntity> findById(UUID id) {
      return userRepository.findById(id);
   }

   @Override
   public Optional<UserEntity> findByEmail(String email) {
      return userRepository.findByEmail(email);
   }

   @Override
   public Optional<UserEntity> findDeactivatedById(UUID id) {
      return userRepository.findDeactivatedById(id);
   }
}
