package com.jame.dev.gymApp.features.user.domain.repository.deprecated;


import com.jame.dev.gymApp.features.user.api.response.UserMinimalInfoResponse;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;

import java.util.UUID;

@Deprecated
public interface UserQueryRepository {
   Page<UserEntity> findAll(final Pageable pageable, final Specification<UserEntity> specification);
   Page<UserMinimalInfoResponse> findAllDeactivated(final Pageable pageable, final String search);
   Optional<UserEntity> findById(final UUID id);
   Optional<UserEntity> findByEmail(final String email);
   Optional<UserEntity> findDeactivatedById(final UUID id);
}
