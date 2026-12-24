package com.jame.dev.gymApp.features.auth.domain.repository;

import com.jame.dev.gymApp.features.auth.domain.model.OneTimeTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.Optional;
import java.util.UUID;

public interface OneTimeTokenRepository extends JpaRepository<OneTimeTokenEntity, UUID> {
   @Modifying
   void deleteByUserId(final UUID userId);

   boolean existsByUserId(final UUID userId);

   Optional<OneTimeTokenEntity> findByUserId(final UUID userId);
}
