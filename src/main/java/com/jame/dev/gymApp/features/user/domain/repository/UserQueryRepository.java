package com.jame.dev.gymApp.features.user.domain.repository;


import com.jame.dev.gymApp.features.user.api.response.UserMinimalInfoResponse;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;
import java.util.UUID;

public interface UserQueryRepository {

   Page<User> findAll(
      Pageable pageable,
      Specification<UserEntity> specification
   );

   Page<UserMinimalInfoResponse> findAllDeactivated(
      Pageable pageable,
      String search
   );

   Optional<User> findById(UUID id);

   Optional<User> findByEmail(String email);

   Optional<User> findDeactivatedById(UUID id);
}
