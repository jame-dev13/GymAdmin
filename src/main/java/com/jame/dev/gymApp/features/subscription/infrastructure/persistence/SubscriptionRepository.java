package com.jame.dev.gymApp.features.subscription.infrastructure.persistence;

import com.jame.dev.gymApp.domain.repository.CustomJpaRepository;
import com.jame.dev.gymApp.features.customer.domain.model.CustomerEntity;
import com.jame.dev.gymApp.features.subscription.application.dto.SubscriptionActor;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEndingNotification;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEntity;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionStatus;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import java.util.UUID;

public interface SubscriptionRepository extends CustomJpaRepository<SubscriptionEntity, UUID> {
   @Query("""
      SELECT s FROM SubscriptionEntity s
      JOIN FETCH s.customer c
      JOIN FETCH c.user u
      WHERE u.email = :email AND s.active = true
      """)
   Optional<SubscriptionEntity> findByCustomerEmail(@Param("email") @NonNull final String email);

   Page<SubscriptionEntity> findAllByCustomer_User_Email(String email, Pageable pageable);

   boolean existsByIdAndCustomer_User_Email(UUID id, String email);

   boolean existsByCustomer(final CustomerEntity customer);

   boolean existsByCustomer_Id(final UUID customerId);

   @NativeQuery("""
      SELECT * FROM subscriptions s
      WHERE s.id = :id AND
      s.active = false
      """)
   Optional<SubscriptionEntity> findDeactivatedById(@Param("id") UUID id);

   void deleteByCustomer_User_Email(final String email);

   @Query("""
      SELECT s.id
      FROM SubscriptionEntity s
      WHERE s.customer.user.email = :email
      """)
   Optional<UUID> findIdByCustomerUserEmail(@Param("email") final String email);

   boolean existsByCustomer_User_Email(final String customerEmail);

   boolean existsByCustomer_User_EmailAndStatus(final String customerEmail, final SubscriptionStatus status);

   @Query("""
      SELECT
         new com.jame.dev.gymApp.features.subscription.application.dto.SubscriptionActor(
           u.id, u.email
         )
      FROM SubscriptionEntity s
      JOIN s.customer c
      JOIN c.user u
      WHERE s.id = :subscriptionId
      """)
   Optional<SubscriptionActor> findSubscriptionActorById(@Param("subscriptionId") final UUID subscriptionId);

   @Query("""
          SELECT new com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEndingNotification(
              u.email,
              p.startPeriod,
              p.endPeriod,
              p.period
          )
          FROM SubscriptionEntity s
          JOIN s.customer c
          JOIN c.user u
          JOIN s.subscriptionPeriods p
          WHERE NOT EXISTS (
              SELECT p2
              FROM s.subscriptionPeriods p2
              WHERE p2.endPeriod > p.endPeriod
          )
      """)
   List<SubscriptionEndingNotification> findSubscriptionEndings();

   boolean existsByCustomer_IdAndStatusIn(final UUID customerId, final Set<SubscriptionStatus> statuses);
}
