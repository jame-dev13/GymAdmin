package com.jame.dev.gymApp.features.user.infrastructure.adapter;

import com.jame.dev.gymApp.features.user.api.response.UserMinimalInfoResponse;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserQueryRepository;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserPersistenceMapper;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UserQueryJpaRepositoryAdapter implements UserQueryRepository {

   private final UserRepository userRepository;
   private final UserPersistenceMapper userMapper;

   @Override
   public Page<User> findAll(
      final Pageable pageable,
      final Specification<UserEntity> specification
   ) {
      return userRepository.findAll(specification, pageable)
         .map(userMapper::toDomain);
   }

   @Override
   public Page<UserMinimalInfoResponse> findAllDeactivated(Pageable pageable, String search) {
      return userRepository.findAllInactives(search, pageable);
   }

   @Override
   public Optional<User> findById(final UUID id) {
      return userRepository.findById(id)
         .map(userMapper::toDomain);
   }

   @Override
   public Optional<User> findByEmail(final String email) {
      return userRepository.findByEmail(email)
         .map(userMapper::toDomain);
   }

   @Override
   public Optional<User> findDeactivatedById(final UUID id) {
      return userRepository.findDeactivatedById(id)
         .map(userMapper::toDomain);
   }
}
