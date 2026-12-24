package com.jame.dev.gymApp.features.subscription.domain.repository;

import com.jame.dev.gymApp.features.customer.domain.model.CustomerEntity;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionStatus;

import java.util.Set;

import java.util.UUID;

public interface SubscriptionValidationRepository {

   boolean existsById(final UUID id);

   boolean existsByCustomerId(final UUID customerId);

   boolean existsByIdAndCustomerEmail(final UUID subscriptionId, final String email);

   boolean existsByCustomer(final CustomerEntity customerEntity);

   boolean existsByCustomerEmail(final String username);

   boolean existsByCustomerEmailAndStatus(final String username, SubscriptionStatus status);

   boolean existsByCustomerIdAndStatusIn(final UUID customerId, Set<SubscriptionStatus> statuses);
}
