package com.jame.dev.gymApp.features.auth.domain.repository;

import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface AuthenticationChecksQueriesRepository extends JpaRepository<UserEntity, UUID> {

   @Query(value = """
      SELECT EXISTS(
        SELECT 1 FROM users u
        WHERE u.email = :email
        AND u.auth_provider = 'LOCAL'
        )
      """, nativeQuery = true)
   boolean isLocalProvider(@Param("email") final String email);

   @Query(nativeQuery = true,
           value = """
                   SELECT EXISTS(
                      SELECT 1 FROM users u
                      WHERE u.email = :email AND u.active = false
                   )
                   """)
   boolean existsDeactivatedByEmail(@Param("email") final String email);

   @Query(nativeQuery = true,
   value = """
           SELECT EXISTS(
              SELECT 1 FROM tokens t
              INNER JOIN users u
              ON u.id = t.user_id
              WHERE t.verified = false AND (u.email = :email AND u.active = true)
             )
           """)
   boolean existsButNotVerified(@Param("email") final String email);
}
